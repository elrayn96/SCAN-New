package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Test

class ImportTypeTest {
    @Test fun normalizeProviderTypes() {
        assertTrue(acceptsDeclaredType(" Application/PDF ; version=1.7",true))
        assertTrue(acceptsDeclaredType("IMAGE/JPEG",false))
    }
    @Test fun unknownTypeStillNeedsContentValidation() {
        for (type in listOf(null,"","*/*","application/octet-stream")) {
            assertTrue(acceptsDeclaredType(type,true))
            assertTrue(acceptsDeclaredType(type,false))
        }
    }
    @Test fun refuseTypeConfusion() {
        assertFalse(acceptsDeclaredType("application/pdf",false))
        assertFalse(acceptsDeclaredType("image/png",true))
        assertFalse(acceptsDeclaredType("application/pdf.exe",true))
    }
    @Test fun refuseUnapprovedImageFormats() {
        for (type in listOf("image/svg+xml","image/gif","image/tiff","text/html","application/zip"))
            assertFalse(acceptsDeclaredType(type,false))
    }
    @Test fun allowPlatformImageCandidates() {
        for (type in listOf("jpeg","jpg","heif","heic","webp","png"))
            assertTrue(acceptsDeclaredType("image/$type",false))
    }
}
