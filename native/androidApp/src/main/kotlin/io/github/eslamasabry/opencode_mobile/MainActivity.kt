package io.github.eslamasabry.opencode_mobile

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import io.github.eslamasabry.opencode_mobile.graph.appGraph

/** HTML frontend (assets/rezz_frontend.html) bridged to real OpenCode/RezZ native logic. */
class MainActivity : ComponentActivity() {
    private var webView: WebView? = null
    private var bridge: RezzBridge? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (application as OcApplication).startProduct()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        val graph = appGraph
        graph.previewRuntime.restoreSavedConnection()

        val wv = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(Color.parseColor("#F6F8FC"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        setContentView(wv)
        webView = wv

        val b = RezzBridge(
            webView = wv,
            worlds = graph.chatWorlds,
            feed = graph.conversationsFeed,
            servers = graph.serverConnections,
        )
        bridge = b
        wv.addJavascriptInterface(b, "RezzBridge")
        b.attach()
        wv.loadUrl("file:///android_asset/rezz_frontend.html")
    }

    override fun onBackPressed() {
        val wv = webView
        if (wv != null && wv.canGoBack()) {
            wv.evaluateJavascript("window.__rezzBack && window.__rezzBack()", null)
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        bridge?.destroy()
        webView?.destroy()
        webView = null
        bridge = null
        super.onDestroy()
    }
}
