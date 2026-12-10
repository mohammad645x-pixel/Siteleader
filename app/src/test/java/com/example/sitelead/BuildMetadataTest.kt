package com.example.sitelead

import org.junit.Assert.assertTrue
import org.junit.Test

class BuildMetadataTest {
    @Test fun buildNumberIsNotBlank() {
        assertTrue(BuildConfig.BUILD_NUMBER.isNotBlank())
    }
}
