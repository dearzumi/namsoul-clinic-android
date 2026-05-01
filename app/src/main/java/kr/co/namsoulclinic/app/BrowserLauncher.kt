package kr.co.namsoulclinic.app

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat

object BrowserLauncher {

    fun openTrustedCustomTab(context: Context, uri: Uri) {
        val color = ContextCompat.getColor(context, R.color.md_primary)
        val schemeParams = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(color)
            .setNavigationBarColor(ContextCompat.getColor(context, R.color.md_surface))
            .build()
        val intent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setDefaultColorSchemeParams(schemeParams)
            .build()
        intent.launchUrl(context, uri)
    }
}
