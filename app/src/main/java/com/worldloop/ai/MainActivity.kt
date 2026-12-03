package com.worldloop.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.provider.Settings
import android.provider.AlarmClock
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var webView: WebView
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(AndroidBridge(), "Android")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("bn", "BD")
        }
    }

    private fun sendToPage(functionCall: String) {
        runOnUiThread { webView.evaluateJavascript(functionCall, null) }
    }

    private fun startSpeech() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 41)
            sendToPage("window.onVoiceStatus && window.onVoiceStatus('মাইক্রোফোন অনুমতি দিন')")
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            sendToPage("window.onVoiceStatus && window.onVoiceStatus('এই ফোনে Speech Recognition পাওয়া যায়নি')")
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                sendToPage("window.onVoiceStatus && window.onVoiceStatus('শুনছি...')")
            }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                val safe = JSONObject.quote(text)
                sendToPage("window.onNativeSpeech($safe)")
            }
            override fun onError(error: Int) {
                sendToPage("window.onVoiceStatus && window.onVoiceStatus('আবার চেষ্টা করো (voice error: $error)')")
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "WORLD LOOP AI-কে বলুন")
        }
        speechRecognizer?.startListening(intent)
    }

    private fun launchPackage(packageName: String, fallbackUrl: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
        else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
    }

    inner class AndroidBridge {
        @JavascriptInterface fun startListening() = runOnUiThread { startSpeech() }

        @JavascriptInterface fun speak(message: String) {
            runOnUiThread {
                tts?.speak(message.take(3000), TextToSpeech.QUEUE_FLUSH, null, "worldloop-tts")
            }
        }

        @JavascriptInterface fun openApp(app: String) {
            runOnUiThread {
                when (app.lowercase(Locale.ROOT)) {
                    "youtube" -> launchPackage("com.google.android.youtube", "https://www.youtube.com")
                    "camera" -> {
                        try { startActivity(Intent("android.media.action.IMAGE_CAPTURE")) }
                        catch (_: Exception) { sendToPage("window.addMessage('ক্যামেরা অ্যাপ খোলা যায়নি')") }
                    }
                    "settings" -> startActivity(Intent(Settings.ACTION_SETTINGS))
                    "chrome" -> launchPackage("com.android.chrome", "https://www.google.com")
                    "maps" -> launchPackage("com.google.android.apps.maps", "https://maps.google.com")
                    "browser" -> launchPackage("com.android.chrome", "https://www.google.com")
                    "alarm" -> {
                        val alarm = Intent(AlarmClock.ACTION_SET_ALARM)
                            .putExtra(AlarmClock.EXTRA_MESSAGE, "WORLD LOOP AI")
                        try { startActivity(alarm) } catch (_: Exception) {
                            sendToPage("window.addMessage('এই ফোনে Alarm app পাওয়া যায়নি')")
                        }
                    }
                    "calendar" -> {
                        try { startActivity(Intent(Intent.ACTION_INSERT).setData(android.provider.CalendarContract.Events.CONTENT_URI)) }
                        catch (_: Exception) { sendToPage("window.addMessage('Calendar খোলা যায়নি')") }
                    }
                    else -> sendToPage("window.addMessage('এই অ্যাপের কমান্ড এখনো যোগ করা হয়নি')")
                }
            }
        }

        @JavascriptInterface fun getBattery(): String {
            val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = battery?.getIntExtra("level", -1) ?: -1
            val scale = battery?.getIntExtra("scale", 100) ?: 100
            val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
            return "$percent%"
        }

        @JavascriptInterface fun openWebsite(url: String) {
            runOnUiThread {
                val safeUrl = if (url.startsWith("https://")) url else "https://www.google.com"
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
            }
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.shutdown()
        webView.destroy()
        super.onDestroy()
    }
}
