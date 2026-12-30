package com.alto.launcher

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var root: FrameLayout
    private lateinit var clock: TextView
    private var standby = false
    private var welcomeShowing = true
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }

    private val clockTick = object : Runnable {
        override fun run() {
            if (::clock.isInitialized) {
                clock.text = SimpleDateFormat("hh:mm", Locale.getDefault()).format(Date()) +
                    "\n" + SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date()).uppercase()
            }
            handler.postDelayed(this, 1000)
        }
    }
    private val standbyTask = Runnable { if (!welcomeShowing) showStandby() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        root = FrameLayout(this)
        root.setBackgroundColor(Color.rgb(8,10,13))
        setContentView(root)
        showWelcome()
        handler.post(clockTick)
    }

    private fun showWelcome() {
        welcomeShowing = true
        root.removeAllViews()
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(30,20,30,20) }
        val brand = label("SUZUKI", 22, "#AAB0B8", true)
        val welcome = label("WELCOME BACK", 36, "#FFFFFF", true)
        val red = label("—", 44, "#E53935", true)
        panel.addView(brand); panel.addView(red); panel.addView(welcome)
        val car = ImageView(this).apply {
            setImageResource(R.drawable.alto_car)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.92f
        }
        panel.addView(car, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(panel, FrameLayout.LayoutParams(-1,-1))
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        handler.postDelayed({ tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 220) }, 350)
        handler.postDelayed({ tone.startTone(ToneGenerator.TONE_PROP_ACK, 250) }, 700)
        handler.postDelayed({ welcomeShowing = false; showHome(); resetStandby() }, 4000)
    }

    private fun showHome() {
        standby = false
        root.removeAllViews()
        val main = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(18,16,18,16) }
        val nav = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(8,8,14,8) }
        listOf("HOME", "MAPS", "MUSIC", "PHONE", "APPS").forEach { name ->
            val b = Button(this).apply { text = name; textSize = 11f; setTextColor(Color.WHITE); setBackgroundColor(Color.TRANSPARENT) }
            b.setOnClickListener { when(name) {
                "MAPS" -> launchPackage("com.google.android.apps.maps")
                "MUSIC" -> openMusic()
                "PHONE" -> launchDialer()
                "APPS" -> openApps()
                else -> { showHome(); resetStandby() }
            } }
            nav.addView(b, LinearLayout.LayoutParams(94,0,1f))
        }
        main.addView(nav, LinearLayout.LayoutParams(104,-1))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12,4,4,4) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label("SUZUKI ALTO", 18, "#E7EAF0", true), LinearLayout.LayoutParams(0,60,1f))
        top.addView(label(SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()), 15, "#AAB0B8", false))
        content.addView(top)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val image = ImageView(this).apply { setImageResource(R.drawable.alto_car); scaleType = ImageView.ScaleType.CENTER_CROP }
        row.addView(image, LinearLayout.LayoutParams(0,0,2f).apply { height = 0; weight = 2f })
        val side = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(18,8,8,8) }
        side.addView(label("WELCOME BACK", 14, "#E53935", true))
        side.addView(label("Your Alto is ready.", 19, "#FFFFFF", true))
        side.addView(label("Maps  •  Music  •  Apps", 13, "#9AA2AD", false))
        row.addView(side, LinearLayout.LayoutParams(0,-1,1f))
        content.addView(row, LinearLayout.LayoutParams(-1,0,1f))
        val tiles = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0,12,0,0) }
        listOf("NAVIGATION" to "MAPS", "MUSIC" to "MUSIC", "PHONE" to "PHONE", "APPLICATIONS" to "APPS").forEach { (title, action) ->
            val t = TextView(this).apply {
                text = title; gravity = Gravity.CENTER; textSize = 14f; setTextColor(Color.WHITE)
                setPadding(8,18,8,18); setBackgroundColor(Color.rgb(28,32,39))
                setOnClickListener { when(action) { "MAPS" -> launchPackage("com.google.android.apps.maps"); "MUSIC" -> openMusic(); "PHONE" -> launchDialer(); else -> openApps() } }
            }
            val lp = LinearLayout.LayoutParams(0,76,1f); lp.setMargins(5,0,5,0); tiles.addView(t,lp)
        }
        content.addView(tiles)
        main.addView(content, LinearLayout.LayoutParams(0,-1,1f))
        root.addView(main, FrameLayout.LayoutParams(-1,-1))
    }

    private fun showStandby() {
        standby = true
        root.removeAllViews()
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        clock = label("", 62, "#FFFFFF", true).apply { gravity = Gravity.CENTER; setLineSpacing(10f,1f) }
        box.addView(label("SUZUKI", 13, "#E53935", true))
        box.addView(clock)
        root.addView(box, FrameLayout.LayoutParams(-1,-1))
    }
    private fun resetStandby() {
        if (standby) showHome()
        handler.removeCallbacks(standbyTask)
        handler.postDelayed(standbyTask, 10000)
    }
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN && !welcomeShowing) resetStandby()
        return super.dispatchTouchEvent(ev)
    }
    private fun label(s:String, size:Int, color:String, bold:Boolean) = TextView(this).apply {
        text=s; textSize=size.toFloat(); setTextColor(Color.parseColor(color)); gravity=Gravity.CENTER_VERTICAL
        if (bold) setTypeface(null, Typeface.BOLD)
    }
    private fun launchPackage(pkg:String) {
        try { startActivity(packageManager.getLaunchIntentForPackage(pkg) ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MAPS)) }
        catch (_:Exception) { Toast.makeText(this,"App not available",Toast.LENGTH_SHORT).show() }
    }
    private fun openMusic() {
        val i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
        try { startActivity(i) } catch (_:Exception) { openApps() }
    }
    private fun launchDialer() { try { startActivity(Intent(Intent.ACTION_DIAL)) } catch (_:Exception) {} }
    private fun openApps() { try { startActivity(Intent(Intent.ACTION_ALL_APPS)) } catch (_:Exception) {
        Toast.makeText(this,"Use Android app drawer / Settings",Toast.LENGTH_SHORT).show()
    } }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); try { tone.release() } catch (_:Exception) {}; super.onDestroy() }
}
