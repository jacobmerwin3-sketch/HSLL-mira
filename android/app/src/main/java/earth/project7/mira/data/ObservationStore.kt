package earth.project7.mira.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import earth.project7.mira.domain.Observation
import earth.project7.mira.domain.SourceState
import org.json.JSONObject
import java.time.Instant

/**
 * Persistence is deliberately restricted to synthetic fixtures until encrypted
 * storage and key lifecycle controls have been implemented and reviewed.
 */
internal fun requireSyntheticObservation(observation: Observation) {
    require(observation.provenance.synthetic) {
        "Persisting real observations is disabled until encrypted storage is reviewed."
    }
}

/**
 * App-private development store. It persists only observation metadata and
 * explicitly synthetic/demo observations in this milestone. Do not enable
 * personal health persistence until encryption-at-rest and key lifecycle are
 * implemented and reviewed.
 */
class ObservationStore(context: Context) :
    SQLiteOpenHelper(context, "earth_mirror_dev.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE observations (
                id TEXT PRIMARY KEY NOT NULL,
                domain TEXT NOT NULL,
                metric TEXT NOT NULL,
                value TEXT,
                unit TEXT,
                source_id TEXT NOT NULL,
                source_type TEXT NOT NULL,
                observed_at TEXT NOT NULL,
                received_at TEXT NOT NULL,
                state TEXT NOT NULL,
                provenance_json TEXT NOT NULL
            )""".trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Schema migrations must be explicit. Never silently drop user records.
        throw IllegalStateException("Missing migration from $oldVersion to $newVersion")
    }

    @Synchronized
    fun save(observation: Observation) {
        requireSyntheticObservation(observation)
        val values = android.content.ContentValues().apply {
            put("id", observation.id)
            put("domain", observation.domain.name)
            put("metric", observation.metric)
            put("value", observation.value)
            put("unit", observation.unit)
            put("source_id", observation.source.id)
            put("source_type", observation.source.type)
            put("observed_at", observation.observedAt.toString())
            put("received_at", observation.receivedAt.toString())
            put("state", observation.state.name)
            put("provenance_json", JSONObject().apply {
                put("method", observation.provenance.method)
                put("synthetic", observation.provenance.synthetic)
                put("consentReference", observation.provenance.consentReference)
                put("quality", observation.provenance.quality)
            }.toString())
        }
        writableDatabase.insertWithOnConflict(
            "observations", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    @Synchronized
    fun latest(limit: Int = 100): List<ObservationSummary> {
        val rows = mutableListOf<ObservationSummary>()
        readableDatabase.rawQuery(
            "SELECT id, domain, metric, value, unit, source_id, state, observed_at, provenance_json " +
                "FROM observations ORDER BY received_at DESC LIMIT ?",
            arrayOf(limit.coerceIn(1, 500).toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val provenance = JSONObject(cursor.getString(8))
                rows += ObservationSummary(
                    id = cursor.getString(0),
                    domain = cursor.getString(1),
                    metric = cursor.getString(2),
                    value = cursor.getString(3),
                    unit = cursor.getString(4),
                    sourceId = cursor.getString(5),
                    state = SourceState.valueOf(cursor.getString(6)),
                    observedAt = Instant.parse(cursor.getString(7)).toString(),
                    synthetic = provenance.optBoolean("synthetic", false)
                )
            }
        }
        return rows
    }
}

data class ObservationSummary(
    val id: String,
    val domain: String,
    val metric: String,
    val value: String?,
    val unit: String?,
    val sourceId: String,
    val state: SourceState,
    val observedAt: String,
    val synthetic: Boolean
)
