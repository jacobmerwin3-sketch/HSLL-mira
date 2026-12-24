package earth.project7.mira.edge

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.security.keystore.KeyInfo
import javax.crypto.SecretKeyFactory
import java.security.KeyStore

data class PixelCapabilitySnapshot(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val apiLevel: Int,
    val securityPatch: String,
    val strongBoxFeature: Boolean,
    val hardwareBackedKeystore: Boolean?,
    val totalRamBytes: Long,
    val availableStorageBytes: Long,
    val discoveredAtEpochMs: Long
) {
    companion object {
        fun discover(context: Context): PixelCapabilitySnapshot {
            val strongBox = context.packageManager.hasSystemFeature(
                PackageManager.FEATURE_STRONGBOX_KEYSTORE
            )
            val hardwareBacked = runCatching {
                val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                val secret = keyStore.getKey("hsll.edge.queue.aesgcm.v1", null)
                if (secret == null) null else {
                    val factory = SecretKeyFactory.getInstance(secret.algorithm, "AndroidKeyStore")
                    val info = factory.getKeySpec(secret, KeyInfo::class.java)
                    info.isInsideSecureHardware
                }
            }.getOrNull()
            val memoryInfo = ActivityManager.MemoryInfo().also {
                (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(it)
            }
            val memory = memoryInfo.totalMem
            val storage = StatFs(Environment.getDataDirectory().absolutePath).availableBytes
            return PixelCapabilitySnapshot(
                manufacturer = Build.MANUFACTURER,
                model = Build.MODEL,
                androidRelease = Build.VERSION.RELEASE,
                apiLevel = Build.VERSION.SDK_INT,
                securityPatch = Build.VERSION.SECURITY_PATCH,
                strongBoxFeature = strongBox,
                hardwareBackedKeystore = hardwareBacked,
                totalRamBytes = memory,
                availableStorageBytes = storage,
                discoveredAtEpochMs = System.currentTimeMillis()
            )
        }
    }
}
