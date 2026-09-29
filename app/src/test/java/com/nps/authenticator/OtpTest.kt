package com.nps.authenticator

import com.nps.authenticator.otp.Base32
import com.nps.authenticator.otp.Otp
import com.nps.authenticator.otp.OtpAlgo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Vecteurs de test officiels de la RFC 6238 (codes à 8 chiffres). */
class OtpTest {
    private val sha1 = "12345678901234567890".toByteArray()
    private val sha256 = "12345678901234567890123456789012".toByteArray()
    private val sha512 = "1234567890123456789012345678901234567890123456789012345678901234".toByteArray()

    @Test fun rfc6238_sha1() {
        assertEquals("94287082", Otp.totp(sha1, 59_000L, 30, 8, OtpAlgo.SHA1))
        assertEquals("07081804", Otp.totp(sha1, 1111111109_000L, 30, 8, OtpAlgo.SHA1))
        assertEquals("14050471", Otp.totp(sha1, 1111111111_000L, 30, 8, OtpAlgo.SHA1))
        assertEquals("89005924", Otp.totp(sha1, 1234567890_000L, 30, 8, OtpAlgo.SHA1))
    }

    @Test fun rfc6238_sha256() {
        assertEquals("46119246", Otp.totp(sha256, 59_000L, 30, 8, OtpAlgo.SHA256))
    }

    @Test fun rfc6238_sha512() {
        assertEquals("90693936", Otp.totp(sha512, 59_000L, 30, 8, OtpAlgo.SHA512))
    }

    @Test fun rfc4226_hotp_sha1_6digits() {
        val expected = listOf("755224", "287082", "359152", "969429", "338314")
        expected.forEachIndexed { i, code ->
            assertEquals(code, Otp.hotp(sha1, i.toLong(), 6, OtpAlgo.SHA1))
        }
    }

    @Test fun remainingMillis_isWithinPeriod() {
        assertEquals(30_000L, Otp.remainingMillis(60_000L, 30))
        assertEquals(1_000L, Otp.remainingMillis(89_000L, 30))
    }

    @Test fun base32_roundTrip() {
        assertEquals("MFRGGZDFMY", Base32.encode("abcdef".toByteArray()))
        assertEquals("abcdef", String(Base32.decode("mfrg gzdf-my======")))
    }

    @Test fun base32_rejectsInvalid() {
        assertThrows(IllegalArgumentException::class.java) { Base32.decode("ABC1") }
        assertThrows(IllegalArgumentException::class.java) { Base32.decode("   ") }
    }
}
