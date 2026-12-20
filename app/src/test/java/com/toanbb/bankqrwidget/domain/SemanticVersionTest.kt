package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.update.SemanticVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemanticVersionTest {
    @Test
    fun `parse handles with and without v prefix`() {
        assertEquals(SemanticVersion(0, 1, 2), SemanticVersion.parse("v0.1.2"))
        assertEquals(SemanticVersion(1, 10, 3), SemanticVersion.parse("1.10.3"))
        assertEquals(SemanticVersion(2, 0, 0), SemanticVersion.parse(" V2.0.0 "))
        assertNull(SemanticVersion.parse("v1.2"))
        assertNull(SemanticVersion.parse("latest"))
    }

    @Test
    fun `compareTo and isNewerThan compare major minor patch numerically`() {
        val v012 = SemanticVersion(0, 1, 2)
        val v0110 = SemanticVersion(0, 1, 10)
        val v020 = SemanticVersion(0, 2, 0)
        val v100 = SemanticVersion(1, 0, 0)

        assertTrue(v0110.isNewerThan(v012))
        assertTrue(v020.isNewerThan(v0110))
        assertTrue(v100.isNewerThan(v020))
        assertFalse(v012.isNewerThan(v012))
        assertEquals("v0.1.2", v012.toString())
    }
}
