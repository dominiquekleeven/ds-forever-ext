package com.jrees.wowcompanion

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Interact i179, the app's half:
 *  - (the user 12-02: "The mailbox open all button stays gray" ... "I think it happens when I buy a ton off of the AH") the mailbox's
 *    tabs and Open All are reserved for the session on isell (tools/interact_tests/t_mailopenall.lua: right after a busy AH every iact
 *    column was taken or resting), so the app taps them there; the rest of the mailbox stays where it was.
 */
class MailAhI179Test {
    @Test fun theMailboxChromeIsTappedOnIsell() {
        assertEquals("isell", InteractRows.of("mailopenall"))
        assertEquals("isell", InteractRows.of("mailtab inbox"))
        assertEquals("isell", InteractRows.of("mailtab send"))
        // the rest of the mailbox where it was
        assertEquals("isell", InteractRows.of("mailall 3"))
        assertEquals("isell", InteractRows.of("mailtake 3 1"))
        assertEquals("ibuy", InteractRows.of("mail 3"))
        assertEquals("iact", InteractRows.of("mailback"))
        assertEquals("iact", InteractRows.of("mailsend"))
        assertEquals("iact", InteractRows.of("mailedit to"))
        assertEquals("iact", InteractRows.of("close"))
    }
}
