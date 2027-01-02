package ai.nuphos.android

import ai.nuphos.android.data.Passkeys
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasskeysTest {
    private fun playServices(installed: Int): (Int) -> Boolean = { installed >= it }

    @Test
    fun anOldPlayServicesOffersNoPasskeyBeforeAndroid14() {
        assertFalse(Passkeys.available(33, playServices(221821044)))
        assertTrue(Passkeys.available(33, playServices(230815045)))
        assertTrue(Passkeys.available(34, playServices(0)))
    }
}
