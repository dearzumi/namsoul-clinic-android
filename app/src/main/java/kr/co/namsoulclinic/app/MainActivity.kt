package kr.co.namsoulclinic.app

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.res.ColorStateList
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.google.android.material.snackbar.Snackbar
import java.util.Locale
import kr.co.namsoulclinic.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    private var textZoomPercent: Int = DEFAULT_TEXT_ZOOM

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyInsets()
        textZoomPercent = prefs.getInt(PREF_TEXT_ZOOM, DEFAULT_TEXT_ZOOM)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)
        supportActionBar?.title = getString(R.string.app_name)

        binding.toolbar.inflateMenu(R.menu.main_menu)
        binding.toolbar.setOnMenuItemClickListener { onToolbarMenuItemSelected(it) }

        binding.barNavBack.setOnClickListener {
            if (binding.webView.canGoBack()) binding.webView.goBack()
            updateBottomNavState()
        }
        binding.barNavForward.setOnClickListener {
            if (binding.webView.canGoForward()) binding.webView.goForward()
            updateBottomNavState()
        }
        binding.barNavHome.setOnClickListener {
            resetErrorCopy()
            binding.errorPanel.isVisible = false
            binding.webView.loadUrl(BuildConfig.PORTAL_BASE_URL)
            updateBottomNavState()
        }
        binding.barNavMore.setOnClickListener { v ->
            PopupMenu(this, v).apply {
                menuInflater.inflate(R.menu.main_menu, menu)
                setOnMenuItemClickListener { onToolbarMenuItemSelected(it) }
                show()
            }
        }
        updateBottomNavState()

        binding.swipeRefresh.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.md_primary),
            ContextCompat.getColor(this, R.color.md_primary_container)
        )
        binding.swipeRefresh.setProgressBackgroundColorSchemeColor(
            ContextCompat.getColor(this, R.color.md_surface)
        )
        binding.swipeRefresh.setOnChildScrollUpCallback { _, _ ->
            binding.webView.scrollY > 0
        }
        binding.swipeRefresh.setOnRefreshListener {
            resetErrorCopy()
            binding.errorPanel.isVisible = false
            binding.webView.reload()
        }

        binding.retryButton.setOnClickListener {
            resetErrorCopy()
            binding.errorPanel.isVisible = false
            binding.webView.loadUrl(BuildConfig.PORTAL_BASE_URL)
        }

        configureWebView(binding.webView)

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress in 1..99) {
                    binding.progress.isVisible = true
                    binding.progress.progress = newProgress
                } else {
                    binding.progress.isVisible = false
                }
            }
        }

        binding.webView.webViewClient = createWebViewClient()
        binding.webView.setDownloadListener { url, _, _, _, _ ->
            runCatching {
                val uri = Uri.parse(url)
                Snackbar.make(
                    binding.root,
                    getString(R.string.download_continue_in_browser),
                    Snackbar.LENGTH_LONG
                ).show()
                BrowserLauncher.openTrustedCustomTab(this, uri)
            }
        }

        if (savedInstanceState != null) {
            binding.webView.restoreState(savedInstanceState)
        } else {
            binding.webView.loadUrl(BuildConfig.PORTAL_BASE_URL)
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (binding.webView.canGoBack()) {
                        binding.webView.goBack()
                        updateBottomNavState()
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.updatePadding(top = bars.top, left = bars.left, right = bars.right)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefresh) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(left = bars.left, right = bars.right)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavBar) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            view.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            insets
        }
    }

    private fun updateBottomNavState() {
        val teal = ContextCompat.getColor(this, R.color.bottom_nav_teal)
        val muted = ContextCompat.getColor(this, R.color.bottom_nav_muted)
        fun paint(icon: ImageView, label: TextView, active: Boolean) {
            val c = if (active) teal else muted
            icon.imageTintList = ColorStateList.valueOf(c)
            label.setTextColor(c)
        }
        paint(binding.barNavBackIcon, binding.barNavBackLabel, binding.webView.canGoBack())
        paint(binding.barNavForwardIcon, binding.barNavForwardLabel, binding.webView.canGoForward())
        paint(binding.barNavHomeIcon, binding.barNavHomeLabel, isAtPortalHome())
        paint(binding.barNavMoreIcon, binding.barNavMoreLabel, true)
        binding.barNavBack.isEnabled = binding.webView.canGoBack()
        binding.barNavForward.isEnabled = binding.webView.canGoForward()
    }

    /** True when showing the clinic portal entry (home), not a sub page. */
    private fun isAtPortalHome(): Boolean {
        val raw = binding.webView.url ?: return true
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return true
        if (!ClinicHosts.isPortalHttpUrl(uri)) return false
        val path = (uri.path ?: "").trim('/')
        if (path.isEmpty()) return true
        if (path.equals("index.asp", ignoreCase = true)) return true
        return path.lowercase(Locale.ROOT).endsWith("/index.asp")
    }

    /**
     * Clinic CMS pages often lack a proper viewport / wrap rules; long Hangul lines and tables
     * clip at the right edge and the document end sits flush against the chrome.
     */
    private fun injectMobileLayoutCss(webView: WebView?) {
        if (webView == null) return
        val script =
            """
            (function(){
              try {
                var id = 'namsoul_wv_layout';
                if (document.getElementById(id)) return;
                var meta = document.querySelector('meta[name="viewport"]');
                if (!meta) {
                  meta = document.createElement('meta');
                  meta.name = 'viewport';
                  meta.content = 'width=device-width, initial-scale=1, maximum-scale=5, user-scalable=yes';
                  document.head.insertBefore(meta, document.head.firstChild);
                }
                var st = document.createElement('style');
                st.id = id;
                st.type = 'text/css';
                st.appendChild(document.createTextNode(
                  'html{box-sizing:border-box;-webkit-text-size-adjust:100%;}' +
                  '*,*:before,*:after{box-sizing:inherit;}' +
                  'body{padding-bottom:32px;word-break:keep-all;overflow-wrap:anywhere;}' +
                  'img,video,iframe{max-width:100% !important;height:auto !important;}' +
                  'table{max-width:100% !important;}'
                ));
                document.head.appendChild(st);
              } catch (e) {}
            })();
            """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun openClinicInDefaultMapsApp() {
        val query = getString(R.string.map_geo_query)
        val geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query=" +
                                Uri.encode(query)
                        )
                    )
                )
            } catch (_: ActivityNotFoundException) {
            }
        }
    }

    private fun isClinicRoadInfoPage(uri: Uri): Boolean {
        if (!ClinicHosts.isPortalHttpUrl(uri)) return false
        val path = uri.path ?: return false
        return path.contains("RoadInfo", ignoreCase = true)
    }

    private fun resetErrorCopy() {
        binding.errorTitle.setText(R.string.error_title)
        binding.errorMessage.setText(R.string.error_message)
    }

    private fun createWebViewClient(): WebViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            if (!request.isForMainFrame) return false
            val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false

            return when {
                scheme == "tel" || scheme == "mailto" || scheme == "sms" -> {
                    launchExternalUri(uri)
                    true
                }
                scheme == "geo" || scheme == "google.navigation" -> {
                    launchExternalUri(uri)
                    true
                }
                scheme == "http" || scheme == "https" -> {
                    if (isClinicRoadInfoPage(uri)) {
                        openClinicInDefaultMapsApp()
                        true
                    } else if (ClinicHosts.isPortalHttpUrl(uri)) {
                        false
                    } else {
                        BrowserLauncher.openTrustedCustomTab(this@MainActivity, uri)
                        true
                    }
                }
                else -> false
            }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            resetErrorCopy()
            binding.errorPanel.isVisible = false
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            binding.swipeRefresh.isRefreshing = false
            binding.progress.isVisible = false
            val pageUrl = url ?: view?.url
            if (pageUrl != null) {
                val uri = runCatching { Uri.parse(pageUrl) }.getOrNull()
                if (uri != null && ClinicHosts.isPortalHttpUrl(uri)) {
                    injectMobileLayoutCss(view)
                }
            }
            updateBottomNavState()
        }

        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: WebResourceError
        ) {
            if (request.isForMainFrame) {
                binding.swipeRefresh.isRefreshing = false
                binding.progress.isVisible = false
                binding.errorPanel.isVisible = true
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onReceivedError(
            view: WebView,
            errorCode: Int,
            description: String?,
            failingUrl: String?
        ) {
            binding.swipeRefresh.isRefreshing = false
            binding.progress.isVisible = false
            binding.errorPanel.isVisible = true
        }

        /**
         * Single-tenant clinic WebView: if the failing URL is our official portal host only,
         * continue loading. Some devices/WebViews flag IDN or chain issues that Chrome still accepts.
         * Third-party hosts never proceed here.
         */
        @Deprecated("Deprecated in Java")
        @SuppressLint("WebViewClientOnReceivedSslError")
        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
            val candidateUrl = error?.url?.takeIf { it.isNotBlank() } ?: view?.url
            val uri = candidateUrl?.let { runCatching { Uri.parse(it) }.getOrNull() }
            if (uri != null && ClinicHosts.isPortalHttpUrl(uri)) {
                handler?.proceed()
                return
            }
            handler?.cancel()
            binding.swipeRefresh.isRefreshing = false
            binding.progress.isVisible = false
            binding.errorTitle.setText(R.string.error_title_ssl)
            binding.errorMessage.setText(R.string.ssl_error_message)
            binding.errorPanel.isVisible = true
        }
    }

    private fun launchExternalUri(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
        }
    }

    private fun onToolbarMenuItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_home -> {
                resetErrorCopy()
                binding.errorPanel.isVisible = false
                binding.webView.loadUrl(BuildConfig.PORTAL_BASE_URL)
                return true
            }
            R.id.action_refresh -> {
                resetErrorCopy()
                binding.errorPanel.isVisible = false
                binding.webView.reload()
                return true
            }
            R.id.action_text_plus -> {
                textZoomPercent = (textZoomPercent + TEXT_ZOOM_STEP).coerceAtMost(MAX_TEXT_ZOOM)
                applyTextZoom()
                return true
            }
            R.id.action_text_minus -> {
                textZoomPercent = (textZoomPercent - TEXT_ZOOM_STEP).coerceAtLeast(MIN_TEXT_ZOOM)
                applyTextZoom()
                return true
            }
            R.id.action_share -> {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        getString(R.string.share_body, BuildConfig.PORTAL_BASE_URL)
                    )
                }
                startActivity(Intent.createChooser(intent, getString(R.string.share_app)))
                return true
            }
            R.id.action_privacy -> {
                BrowserLauncher.openTrustedCustomTab(
                    this,
                    Uri.parse(BuildConfig.PRIVACY_POLICY_URL)
                )
                return true
            }
            R.id.action_about -> {
                showAboutDialog()
                return true
            }
        }
        return false
    }

    private fun showAboutDialog() {
        val versionName = packageVersionName()
        AlertDialog.Builder(this)
            .setTitle(R.string.about_app)
            .setMessage(getString(R.string.about_message_fmt, versionName))
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(R.string.about_open_portal) { _, _ ->
                BrowserLauncher.openTrustedCustomTab(
                    this,
                    Uri.parse(BuildConfig.PORTAL_BASE_URL)
                )
            }
            .show()
    }

    private fun packageVersionName(): String =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                ).versionName.orEmpty()
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
            }
        } catch (_: Exception) {
            ""
        }

    private fun applyTextZoom() {
        binding.webView.settings.textZoom = textZoomPercent
        prefs.edit().putInt(PREF_TEXT_ZOOM, textZoomPercent).apply()
        Snackbar.make(
            binding.root,
            getString(R.string.text_zoom_percent, textZoomPercent),
            Snackbar.LENGTH_SHORT
        ).show()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
            textZoom = textZoomPercent
            allowFileAccess = false
            allowContentAccess = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
        }
        val defaultUa = WebSettings.getDefaultUserAgent(this)
        webView.settings.userAgentString =
            "$defaultUa NamsoulClinic-Android/${BuildConfig.VERSION_NAME}"
        webView.isFocusableInTouchMode = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.webView.saveState(outState)
    }

    companion object {
        private const val PREFS_NAME = "namsoul_clinic_prefs"
        private const val PREF_TEXT_ZOOM = "text_zoom_percent"
        private const val DEFAULT_TEXT_ZOOM = 115
        private const val TEXT_ZOOM_STEP = 10
        private const val MIN_TEXT_ZOOM = 90
        private const val MAX_TEXT_ZOOM = 160
    }
}
