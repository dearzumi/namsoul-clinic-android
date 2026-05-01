package kr.co.namsoulclinic.app

import android.net.Uri
import java.net.IDN
import java.util.Locale

/**
 * First-party host allowlist derived from [BuildConfig.PORTAL_BASE_URL] (punycode or IDN).
 */
object ClinicHosts {

    private fun portalHostNormalized(): String {
        val raw = Uri.parse(BuildConfig.PORTAL_BASE_URL).host ?: return ""
        return normalizeHost(raw)
    }

    /** Strip common first-party labels so `www`, apex, and mobile (`m.`) match the same clinic site. */
    private fun registrableApex(asciiHost: String): String {
        var lower = asciiHost.lowercase(Locale.ROOT)
        when {
            lower.startsWith("www.") -> lower = lower.removePrefix("www.")
            lower.startsWith("m.") -> lower = lower.removePrefix("m.")
        }
        return lower
    }

    fun isPortalHttpUrl(uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host ?: return false
        return isPortalHost(host)
    }

    fun isPortalHost(host: String): Boolean {
        val portal = portalHostNormalized()
        if (portal.isEmpty()) return false
        val target = normalizeHost(host)
        return registrableApex(target) == registrableApex(portal)
    }

    private fun normalizeHost(host: String): String {
        val trimmed = host.trim().lowercase(Locale.ROOT)
        return runCatching { IDN.toASCII(trimmed, IDN.ALLOW_UNASSIGNED).lowercase(Locale.ROOT) }
            .getOrElse { trimmed }
    }
}
