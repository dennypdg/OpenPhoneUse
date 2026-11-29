package com.phoneuse.security

import org.junit.Assert.*
import org.junit.Test

class MobilePolicyTest {
    @Test fun unknownAndFinancialPackagesAreDenied() {
        listOf(null, "", "com.bca", "id.dana", "com.whatsapp", "com.android.settings", "com.google.android.apps.authenticator2", "com.x8bit.bitwarden", "com.google.android.calculator.evil").forEach {
            assertFalse("denied: $it", MobilePolicy.eligible(it))
        }
    }
    @Test fun sessionsStartDeniedAndCannotBeReused() {
        val a = MobileSession()
        val pkg = "com.google.android.calculator"
        assertFalse(a.authorized(pkg))
        assertFalse(a.allow("id.dana"))
        assertTrue(a.allow(pkg))
        assertTrue(a.authorized(pkg))
        assertFalse(MobileSession().authorized(pkg))
        a.stop()
        assertFalse(a.authorized(pkg))
        assertFalse(a.allow(pkg))
    }
    @Test fun unknownLanguageCannotBypassStructuralApproval() {
        listOf("tap", "long_press", "type_text", "unrecognized_tool").forEach {
            assertTrue(MobilePolicy.needsApproval(it, ""))
        }
        assertTrue(MobilePolicy.needsApproval("scroll", "", checkable = true))
        assertTrue(MobilePolicy.needsApproval("scroll", "", password = true))
        assertTrue(MobilePolicy.needsApproval("scroll", "", editable = true))
    }
    @Test fun indonesianAndUnicodeSensitiveActionsTightenNavigation() {
        listOf("KIRIMKAN", "Hapus data", "Bayar sekarang", "Kode verifikasi", "Kata sandi", "ＴＲＡＮＳＦＥＲ").forEach {
            assertTrue(it, MobilePolicy.sensitiveIndonesian(it))
            assertTrue(it, MobilePolicy.needsApproval("scroll", it))
        }
        assertFalse(MobilePolicy.needsApproval("scroll", "peta jalan"))
    }
    @Test fun credentialLabelsAreBlockedWithoutAndroidPasswordFlag() {
        listOf("Kata sandi", "OTP", "Kode verifikasi", "PIN", "Password").forEach {
            assertTrue(it, MobilePolicy.credentialField(it))
        }
        assertFalse(MobilePolicy.credentialField("Tujuan perjalanan"))
    }

}
