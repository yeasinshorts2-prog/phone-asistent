package com.example.voiceassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.net.URLEncoder
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // ===== আপনার কন্টাক্ট (নাম = নম্বর, দেশের কোডসহ, + ছাড়া) =====
    private val contacts = mapOf(
        "রাহুল" to "8801XXXXXXXXX",
        "আম্মু" to "8801XXXXXXXXX"
    )

    // ===== অ্যাপের নাম = প্যাকেজ =====
    private val apps = mapOf(
        "হোয়াটসঅ্যাপ" to "com.whatsapp",
        "ফেসবুক" to "com.facebook.katana",
        "মেসেঞ্জার" to "com.facebook.orca",
        "ইউটিউব" to "com.google.android.youtube",
        "ক্রোম" to "com.android.chrome"
    )

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        status = TextView(this).apply {
            text = "প্রথমে Accessibility চালু করুন, তারপর কথা বলুন"
            textSize = 18f
        }
        val btnAcc = Button(this).apply {
            text = "Accessibility সেটিং খুলুন"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val btnSpeak = Button(this).apply {
            text = "🎤 কথা বলুন"
            setOnClickListener { listen() }
        }
        layout.addView(status)
        layout.addView(btnAcc)
        layout.addView(btnSpeak)
        setContentView(layout)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CALL_PHONE),
            1
        )
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (text != null) {
                status.text = "শুনেছি: $text"
                handle(text)
            }
        }
    }

    private fun handle(cmd: String) {
        // ১) অ্যাপ খোলা: "হোয়াটসঅ্যাপ খোলো"
        for ((name, pkg) in apps) {
            if (cmd.contains(name) && (cmd.contains("খোলো") || cmd.contains("ওপেন"))) {
                packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
                return
            }
        }
        // ২) মেসেজ: "রাহুলকে হোয়াটসঅ্যাপে লেখো আমি আসছি"
        for ((name, number) in contacts) {
            if (cmd.contains(name) && cmd.contains("লেখো")) {
                val msg = cmd.substringAfter("লেখো").trim()
                sendWhatsApp(number, msg)
                return
            }
        }
        // ৩) কল: "রাহুলকে কল করো"
        for ((name, number) in contacts) {
            if (cmd.contains(name) && cmd.contains("কল")) {
                val i = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                startActivity(i)
                return
            }
        }
        status.text = "বুঝতে পারিনি: $cmd"
    }

    private fun sendWhatsApp(number: String, msg: String) {
        val url = "https://wa.me/$number?text=" + URLEncoder.encode(msg, "UTF-8")
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

        // ৪ সেকেন্ড পরে অটো Send ট্যাপ
        Handler(Looper.getMainLooper()).postDelayed({
            val svc = MyAccessibilityService.instance
            if (svc == null) {
                status.text = "Accessibility চালু নেই"
            } else if (!svc.clickByDescription("Send")) {
                svc.clickByDescription("পাঠান")
            }
        }, 4000)
    }
}
