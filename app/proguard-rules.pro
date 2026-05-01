# WebView / reflection
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# BuildConfig URLs (referenced reflectively by some tooling)
-keepclassmembers class kr.co.namsoulclinic.app.BuildConfig {
    public static <fields>;
}
