package bg.tu_varna.sit.si.abtmu.projectzar

import bg.tu_varna.sit.si.abtmu.projectzar.sensors.ShakeDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {

    @Test
    fun detectsOneShakeAndAcceptsAnotherAfterRest() {
        val detector = ShakeDetector()

        assertFalse(detector.recordSample(9.8f, 0L))
        assertTrue(detector.recordSample(18f, 100_000_000L))
        assertFalse(detector.recordSample(20f, 200_000_000L))

        assertFalse(detector.recordSample(9.8f, 700_000_000L))
        assertTrue(detector.recordSample(18f, 800_000_000L))
    }

    @Test
    fun detectsShakeAtThresholdButIgnoresWeakerMovement() {
        val detector = ShakeDetector()

        assertFalse(detector.recordSample(16.9f, 100_000_000L))
        assertTrue(detector.recordSample(17f, 200_000_000L))
    }

    @Test
    fun measuresRestFromTheLastMovement() {
        val detector = ShakeDetector()

        assertTrue(detector.recordSample(18f, 0L))
        assertFalse(detector.recordSample(14f, 400_000_000L))
        assertFalse(detector.recordSample(9.8f, 600_000_000L))
        assertFalse(detector.recordSample(18f, 700_000_000L))
    }
}