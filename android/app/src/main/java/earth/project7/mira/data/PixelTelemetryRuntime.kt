package earth.project7.mira.data

import android.content.Context

/**
 * Process-wide telemetry owner shared by the UI and foreground collection service.
 * The collector reads documented Android APIs only and keeps live values in memory.
 */
object PixelTelemetryRuntime {
    @Volatile private var instance: PixelTelemetryCollector? = null

    fun collector(context: Context): PixelTelemetryCollector =
        instance ?: synchronized(this) {
            instance ?: PixelTelemetryCollector(context.applicationContext).also { instance = it }
        }
}
