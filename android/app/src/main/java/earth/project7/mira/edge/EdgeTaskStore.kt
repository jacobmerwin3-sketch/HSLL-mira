package earth.project7.mira.edge

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.SecureRandom

enum class EdgeTaskState { QUEUED, RUNNING, COMPLETE, CANCELLED, EXPIRED }

data class EdgeTask(
    val jobId: String,
    val payload: ByteArray,
    val expiresAtEpochMs: Long,
    val state: EdgeTaskState
)

/**
 * Durable, local-only work queue. Payloads are AES-256-GCM encrypted before
 * entering SQLite. Job IDs and nonces are unique; RUNNING work is recovered
 * to QUEUED after process recreation. This class does not execute remote tasks.
 */
class EdgeTaskStore(context: Context) {
    private val crypto = EdgeCrypto()
    private val helper = QueueDb(context.applicationContext)

    init {
        helper.setWriteAheadLoggingEnabled(true)
        helper.writableDatabase.execSQL(
            "UPDATE edge_tasks SET state='QUEUED' WHERE state='RUNNING'"
        )
    }

    @Synchronized
    fun enqueue(jobId: String, payload: ByteArray, expiresAtEpochMs: Long): Boolean {
        require(jobId.isNotBlank() && jobId.length <= 160)
        require(payload.isNotEmpty() && payload.size <= MAX_PAYLOAD_BYTES)
        require(expiresAtEpochMs > System.currentTimeMillis())
        val db = helper.writableDatabase
        val nonce = ByteArray(12).also(SecureRandom()::nextBytes)
        val aad = jobId.toByteArray(Charsets.UTF_8)
        val sealed = crypto.seal(payload, aad)
        val values = ContentValues().apply {
            put("job_id", jobId)
            put("nonce", nonce)
            put("ciphertext", sealed.ciphertext)
            put("expires_at", expiresAtEpochMs)
            put("state", EdgeTaskState.QUEUED.name)
            put("created_at", System.currentTimeMillis())
        }
        return db.insertWithOnConflict("edge_tasks", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }

    @Synchronized
    fun claimNext(): EdgeTask? {
        val db = helper.writableDatabase
        val now = System.currentTimeMillis()
        db.execSQL("UPDATE edge_tasks SET state='EXPIRED' WHERE expires_at <= ? AND state='QUEUED'", arrayOf(now))
        db.beginTransaction()
        try {
            val cursor = db.rawQuery(
                "SELECT job_id, nonce, ciphertext, expires_at FROM edge_tasks WHERE state='QUEUED' AND expires_at > ? ORDER BY created_at LIMIT 1",
                arrayOf(now.toString())
            )
            val row = cursor.use {
                if (!it.moveToFirst()) null else arrayOf(
                    it.getString(0), it.getBlob(1), it.getBlob(2), it.getLong(3)
                )
            } ?: return null
            val jobId = row[0] as String
            val changed = db.update(
                "edge_tasks",
                ContentValues().apply { put("state", EdgeTaskState.RUNNING.name) },
                "job_id=? AND state='QUEUED'",
                arrayOf(jobId)
            )
            if (changed != 1) return null
            db.setTransactionSuccessful()
            val payload = crypto.open(row[1] as ByteArray, row[2] as ByteArray, jobId.toByteArray(Charsets.UTF_8))
            return EdgeTask(jobId, payload, row[3] as Long, EdgeTaskState.RUNNING)
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun finish(jobId: String, state: EdgeTaskState): Boolean {
        require(state == EdgeTaskState.COMPLETE || state == EdgeTaskState.CANCELLED)
        return helper.writableDatabase.update(
            "edge_tasks",
            ContentValues().apply { put("state", state.name) },
            "job_id=? AND state='RUNNING'",
            arrayOf(jobId)
        ) == 1
    }

    fun counts(): Map<EdgeTaskState, Int> {
        val counts = EdgeTaskState.values().associateWith { 0 }.toMutableMap()
        helper.readableDatabase.rawQuery(
            "SELECT state, COUNT(*) FROM edge_tasks GROUP BY state", null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                runCatching { EdgeTaskState.valueOf(cursor.getString(0)) }
                    .getOrNull()?.let { counts[it] = cursor.getInt(1) }
            }
        }
        return counts
    }

    fun close() = helper.close()

    private class QueueDb(context: Context) : SQLiteOpenHelper(context, "hsll_edge_queue.db", null, 1) {
        override fun onConfigure(db: SQLiteDatabase) {
            super.onConfigure(db)
            db.setForeignKeyConstraintsEnabled(true)
        }

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """CREATE TABLE edge_tasks (
                    job_id TEXT PRIMARY KEY NOT NULL,
                    nonce BLOB NOT NULL UNIQUE,
                    ciphertext BLOB NOT NULL,
                    expires_at INTEGER NOT NULL,
                    state TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )"""
            )
            db.execSQL("CREATE INDEX edge_tasks_state_created ON edge_tasks(state, created_at)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            // No destructive automatic migrations. Add explicit versioned migrations here.
            throw IllegalStateException("Unsupported HSLL queue migration: $oldVersion -> $newVersion")
        }
    }

    companion object { private const val MAX_PAYLOAD_BYTES = 256 * 1024 }
}
