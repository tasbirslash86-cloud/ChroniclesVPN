package com.v2ray.ang.ui.mobile.main

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
fun ComponentActivity.showChroniclesUi(isRunning: () -> Boolean, toggle: () -> Unit) {
    val web = WebView(this)
    web.settings.javaScriptEnabled = true
    web.fitsSystemWindows = true
    web.setBackgroundColor(0xFF1237A6.toInt())
    web.addJavascriptInterface(object {
        @JavascriptInterface
        fun toggle() = runOnUiThread { toggle.invoke() }

        @JavascriptInterface
        fun openServers() = runOnUiThread {
            web.visibility = View.GONE
            onBackPressedDispatcher.addCallback(this@showChroniclesUi, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    web.visibility = View.VISIBLE
                    remove()
                }
            })
        }
    }, "Android")
    web.loadUrl("file:///android_asset/chronicles.html")
    addContentView(web, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

    lifecycleScope.launch {
        while (true) {
            web.evaluateJavascript("window.setRunning && setRunning(${isRunning()})", null)
            delay(1000)
        }
    }
}
