package bg.tu_varna.sit.si.abtmu.projectzar.sensors

private val restingRange = 8f..12f
private const val SHAKE_THRESHOLD = 17f
private const val QUIET_PERIOD_NS = 500_000_000L

class ShakeDetector(waitForRest: Boolean = false) {
    private var shakeInProgress = waitForRest
    private var lastMovementNs = 0L
    private var firstSample = true

    fun recordSample(acceleration: Float, timestampNs: Long): Boolean {
        // A gesture can already be in progress when the background listener takes over.
        if (firstSample) {
            lastMovementNs = timestampNs
            firstSample = false
        }
        if (acceleration !in restingRange) {
            lastMovementNs = timestampNs

            if (!shakeInProgress && acceleration >= SHAKE_THRESHOLD) {
                shakeInProgress = true
                return true
            }
        } else if (timestampNs - lastMovementNs >= QUIET_PERIOD_NS) {
            shakeInProgress = false
        }

        return false
    }
}
