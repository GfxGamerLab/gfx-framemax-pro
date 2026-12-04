package com.gfxgamerlab.framemaxpro.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateRepositoryTest {

    @Test
    fun testCompareVersions() {
        // 3.0 vs 3.1 (3.0 < 3.1)
        assertTrue(UpdateRepository.compareVersions("3.0", "3.1") < 0)

        // 3.9 vs 3.10 (3.9 < 3.10)
        assertTrue(UpdateRepository.compareVersions("3.9", "3.10") < 0)

        // 4.0 vs 3.99 (4.0 > 3.99)
        assertTrue(UpdateRepository.compareVersions("4.0", "3.99") > 0)

        // v / V prefix handling
        assertEquals(0, UpdateRepository.compareVersions("v3.1", "V3.1"))
        assertEquals(0, UpdateRepository.compareVersions("3.1", "v3.1"))

        // 3.1.0 vs 3.1 (equal)
        assertEquals(0, UpdateRepository.compareVersions("3.1.0", "3.1"))

        // 3.1-beta handling (stable 3.1 > 3.1-beta)
        assertTrue(UpdateRepository.compareVersions("3.1-beta", "3.1") < 0)
        assertTrue(UpdateRepository.compareVersions("3.1", "3.1-beta") > 0)
    }
}
