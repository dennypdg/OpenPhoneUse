package com.phoneuse.security

import java.text.Normalizer
import java.util.Locale

/** Closed package set: additions require code review, never a model-supplied package or URI. */
object MobilePolicy {
    val eligiblePackages = setOf(
        "com.google.android.calculator", "com.android.calculator2",
        "com.google.android.apps.maps", "com.google.android.calendar",
        "com.android.calendar",
    )
    private val forbidden = Regex("bank|bca|bri|bni|mandiri|livin|gopay|gojek|ovo|dana|wallet|payment|paypal|authenticator|authy|aegis|bitwarden|1password|lastpass|keepass|otp", RegexOption.IGNORE_CASE)
    fun eligible(pkg: String?): Boolean = pkg != null && pkg in eligiblePackages && !forbidden.containsMatchIn(pkg)

    // Structured operation semantics provide the baseline. Language detection can only tighten it.
    val navigation = setOf("scroll", "wait")
    val local = setOf("list_apps", "finish", "ask_user", "hand_to_user", "update_plan", "recall", "search_conversations", "show_card")
    val screen = setOf("get_screen", "screenshot", "tap", "long_press", "type_text") + navigation
    private val sensitive = Regex("\\b(kirim|kirimkan|hapus|hapuskan|bayar|pembayaran|transfer|beli|setuju|izinkan|sandi|kata\\s+sandi|pin|otp|kode\\s+verifikasi|masuk|login|send|delete|pay|purchase|confirm|allow)\\b")
    fun sensitiveIndonesian(text: String): Boolean = sensitive.containsMatchIn(
        Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase(Locale.ROOT),
    )
    fun credentialField(label: String): Boolean = Regex("\\b(sandi|password|passcode|pin|otp|kode\\s+verifikasi|verification\\s+code)\\b").containsMatchIn(
        Normalizer.normalize(label, Normalizer.Form.NFKC).lowercase(Locale.ROOT),
    )
    fun needsApproval(tool: String, label: String, password: Boolean = false, editable: Boolean = false, checkable: Boolean = false): Boolean =
        tool !in navigation || password || editable || checkable || sensitiveIndonesian(label)
}

/** One executor/run owns this object; no disk state or cross-run approval reuse. */
class MobileSession {
    private val packages = mutableSetOf<String>()
    @Volatile private var stopped = false
    @Synchronized fun authorized(pkg: String?): Boolean = !stopped && pkg in packages && MobilePolicy.eligible(pkg)
    @Synchronized fun allow(pkg: String): Boolean {
        if (stopped || !MobilePolicy.eligible(pkg)) return false
        packages.add(pkg)
        return true
    }
    @Synchronized fun stop() { stopped = true; packages.clear() }
}
