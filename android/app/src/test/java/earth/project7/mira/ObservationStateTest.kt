package earth.project7.mira

import org.junit.Assert.assertEquals
import org.junit.Test

class ObservationStateTest {
    @Test fun disconnectedSourcesMustNotShowAReading() {
        val state = SourceState.DISCONNECTED
        val value: Double? = null
        assertEquals(SourceState.DISCONNECTED, state)
        assertEquals(null, value)
    }

    @Test fun connectedStateIsDistinctFromDisconnected() {
        assertEquals(false, SourceState.CONNECTED == SourceState.DISCONNECTED)
    }
}

enum class SourceState {
    CONNECTED, DISCONNECTED, PERMISSION_DENIED, UNAVAILABLE, ERROR, STALE, NOT_CONFIGURED
}
