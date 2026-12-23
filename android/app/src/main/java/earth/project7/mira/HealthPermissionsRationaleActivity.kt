package earth.project7.mira

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** Explains the narrow Health Connect scope before users grant access. */
class HealthPermissionsRationaleActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            textSize = 16f
            setPadding(40, 48, 40, 40)
            text = "Heartcore Soulprint requests read-only access to heart-rate records " +
                "you choose to share through Health Connect. Readings stay in the foreground " +
                "session and are not uploaded or saved by this feature. You can deny or revoke " +
                "access at any time in Android Health Connect settings."
        })
    }
}
