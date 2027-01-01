package com.afkanerd.smswithoutborders_libsmsmms.extensions.context

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ContactSoundIdTest {
    @Test
    fun twoNumbersForOneContactShareAnOverride() {
        val first = contactSoundId("same-contact", "+12025550101")
        assertEquals(first, contactSoundId("same-contact", "+12025550102"))
        assertNotEquals(first, contactSoundId("other-contact", "+12025550101"))
        assertFalse(first.contains("same-contact"))
    }

    @Test
    fun unknownSendersAreSeparateFromEachOtherAndFromContactKeys() {
        val first = contactSoundId(null, "+12025550101")
        assertEquals(first, contactSoundId("", "+12025550101"))
        assertNotEquals(first, contactSoundId(null, "+12025550102"))
        assertNotEquals(first, contactSoundId("+12025550101", "+12025550102"))
        assertFalse(first.contains("+12025550101"))
    }
}
