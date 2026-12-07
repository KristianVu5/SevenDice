package bg.tu_varna.sit.si.abtmu.projectzar.sensors

private val restingRange = 8f..12f
private const val SHAKE_THRESHOLD = 17f
private const val QUIET_PERIOD_NS = 500_000_000L

class ShakeDetector {
    private var shakeInProgress = false
    private var lastMovementNs = 0L

    fun recordSample(acceleration: Float, timestampNs: Long): Boolean {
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