package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.voice.VoiceInteractionManager
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var voiceManager: VoiceInteractionManager

    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private var pendingSpeechLocale: String = "en-US"

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val callback = fileUploadCallback
        fileUploadCallback = null
        if (uri != null) {
            callback?.onReceiveValue(arrayOf(uri))
        } else {
            callback?.onReceiveValue(null)
        }
    }

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            startNativeVoiceRecognition(pendingSpeechLocale)
        } else {
            val deniedMsg = getString(R.string.mic_permission_denied)
            evalJs("window.onNativeSpeechError && window.onNativeSpeechError(${JSONObject.quote(deniedMsg)})")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#111111")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#111111"))
        )
        super.onCreate(savedInstanceState)

        voiceManager = VoiceInteractionManager(this)

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#1F2937"))
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                builtInZoomControls = false
                displayZoomControls = false
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "file") return false
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileUploadCallback?.onReceiveValue(null)
                    fileUploadCallback = filePathCallback
                    val mimeTypes = fileChooserParams?.acceptTypes
                        ?.filter { it.contains("/") }
                        ?.toTypedArray()
                        ?.takeIf { it.isNotEmpty() }
                        ?: arrayOf("text/plain", "text/csv", "application/json", "application/pdf", "*/*")
                    return try {
                        fileChooserLauncher.launch(mimeTypes)
                        true
                    } catch (_: Exception) {
                        fileUploadCallback = null
                        false
                    }
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.deny()
                }
            }

            addJavascriptInterface(AndroidWebBridge(), "AndroidBridge")
        }

        ViewCompat.setOnApplyWindowInsetsListener(webView) { view, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        setContentView(webView)
        observeVoiceFlows()
        setupBackNavigation()

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("file:///android_asset/index.html")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onDestroy() {
        fileUploadCallback?.onReceiveValue(null)
        fileUploadCallback = null
        voiceManager.release()
        webView.removeJavascriptInterface("AndroidBridge")
        webView.destroy()
        super.onDestroy()
    }

    private fun observeVoiceFlows() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    voiceManager.partialTranscript.collect { partial ->
                        if (partial.isNotEmpty()) {
                            evalJs("window.onNativeSpeechPartial && window.onNativeSpeechPartial(${JSONObject.quote(partial)})")
                        }
                    }
                }
                launch {
                    voiceManager.isSpeaking.collect { speaking ->
                        evalJs("window.onNativeTtsState && window.onNativeTtsState($speaking)")
                    }
                }
                launch {
                    voiceManager.fallbackNotice.collect { notice ->
                        if (!notice.isNullOrEmpty()) {
                            evalJs("window.onNativeTtsNotice && window.onNativeTtsNotice(${JSONObject.quote(notice)})")
                            voiceManager.clearNotice()
                        }
                    }
                }
            }
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript(
                    "(window.handleAndroidBack && window.handleAndroidBack()) || false"
                ) { result ->
                    if (result != "true") {
                        if (webView.canGoBack()) {
                            webView.goBack()
                        } else {
                            isEnabled = false
                            onBackPressedDispatcher.onBackPressed()
                        }
                    }
                }
            }
        })
    }

    private fun startNativeVoiceRecognition(localeTag: String) {
        runOnUiThread {
            voiceManager.startListening(
                localeTag = localeTag,
                onFinalResult = { text ->
                    evalJs("window.onNativeSpeechResult && window.onNativeSpeechResult(${JSONObject.quote(text)})")
                },
                onSpeechEnded = {
                    evalJs("window.onNativeSpeechEnd && window.onNativeSpeechEnd()")
                }
            )
        }
    }

    private fun evalJs(script: String) {
        webView.post {
            webView.evaluateJavascript(script, null)
        }
    }

    private inner class AndroidWebBridge {
        @JavascriptInterface
        fun copyText(text: String) {
            runOnUiThread {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text))
            }
        }

        @JavascriptInterface
        fun shareText(filename: String, content: String) {
            runOnUiThread {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, filename)
                    putExtra(Intent.EXTRA_TEXT, content)
                }
                startActivity(Intent.createChooser(shareIntent, filename))
            }
        }

        @JavascriptInterface
        fun startVoiceInput(localeTag: String) {
            pendingSpeechLocale = localeTag
            runOnUiThread {
                val granted = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    startNativeVoiceRecognition(localeTag)
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }

        @JavascriptInterface
        fun stopVoiceInput() {
            runOnUiThread {
                voiceManager.stopListening()
            }
        }

        @JavascriptInterface
        fun speakText(text: String, localeTag: String) {
            runOnUiThread {
                voiceManager.speak(text, localeTag)
            }
        }

        @JavascriptInterface
        fun stopSpeaking() {
            runOnUiThread {
                voiceManager.stopSpeaking()
            }
        }
    }
}
