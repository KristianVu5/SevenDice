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
}