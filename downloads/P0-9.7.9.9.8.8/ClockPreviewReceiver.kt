package com.naozho.clock.preview

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen, non-focusable, non-touchable clock preview.
 *
 * It is started only by the root wake observer after GUARD1 and cancelled as soon as the real
 * clock is focused (or on any refusal/timeout). The window is translucent so the underlying
 * application stays un-obscured for the remaining WRS window guards.
 */
class ClockPreviewReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_SHOW -> ClockPreviewOverlay.show(context)
            ACTION_CANCEL -> ClockPreviewOverlay.hide()
        }
    }

    companion object {
        const val ACTION_SHOW = "com.naozho.clock.action.WAKE_PREVIEW"
        const val ACTION_CANCEL = "com.naozho.clock.action.WAKE_PREVIEW_CANCEL"
        const val WINDOW_TITLE = "NaozhoClockPreview"
    }
}

private object ClockPreviewOverlay {
    private const val TIMEOUT_MS = 5_000L
    private val main = Handler(Looper.getMainLooper())
    private var view: View? = null
    private var manager: WindowManager? = null
    private var root: LinearLayout? = null
    private var timeView: TextView? = null
    private var detailView: TextView? = null
    private var statusView: TextView? = null
    private val timeout = Runnable { hide() }
    private val tick = object : Runnable {
        override fun run() {
            refresh()
            main.postDelayed(this, 1_000L)
        }
    }

    fun show(context: Context) {
        main.post {
            val app = context.applicationContext
            if (!Settings.canDrawOverlays(app)) return@post
            hideNow()
            val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val panel = LinearLayout(app).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundColor(Color.argb(0xE8, 0, 0, 0))
                isClickable = false
                isFocusable = false
            }
            val time = TextView(app).apply {
                setTextColor(Color.WHITE)
                setTypeface(Typeface.DEFAULT_BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 96f)
                gravity = Gravity.CENTER
            }
            val detail = TextView(app).apply {
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                gravity = Gravity.CENTER
            }
            val status = TextView(app).apply {
                setTextColor(Color.argb(0xDD, 255, 255, 255))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                gravity = Gravity.CENTER
                setPadding(0, 18, 0, 0)
            }
            panel.addView(time)
            panel.addView(detail)
            panel.addView(status)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.CENTER
                if (Build.VERSION.SDK_INT >= 29) setTitle(ClockPreviewReceiver.WINDOW_TITLE)
            }
            wm.addView(panel, params)
            view = panel
            manager = wm
            root = panel
            timeView = time
            detailView = detail
            statusView = status
            refresh()
            main.postDelayed(tick, 1_000L)
            main.removeCallbacks(timeout)
            main.postDelayed(timeout, TIMEOUT_MS)
        }
    }

    fun hide() {
        main.post { hideNow() }
    }

    /** Called only on the main looper; cleanup must finish before publishing a new view. */
    private fun hideNow() {
        main.removeCallbacks(timeout)
        main.removeCallbacks(tick)
        val panel = view
        val wm = manager
        view = null
        manager = null
        root = null
        timeView = null
        detailView = null
        statusView = null
        if (panel != null && wm != null) runCatching { wm.removeView(panel) }
    }

    private fun refresh() {
        val context = root?.context ?: return
        val now = Date()
        timeView?.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        detailView?.text = SimpleDateFormat("yyyy年M月d日 · EEEE", Locale.CHINA).format(now)
        val battery = (context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager)
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?: -1
        val weather = context.getSharedPreferences("clock_weather", Context.MODE_PRIVATE)
            .getString("last", null)
        val temperature = Regex("\"celsius\"\\s*:\\s*(-?\\d+)").find(weather.orEmpty())?.groupValues?.getOrNull(1)
        val weatherText = if (temperature != null) "天气 $temperature°C" else "天气 --"
        val alarm = (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.nextAlarmClock
        val alarmText = if (alarm != null) {
            "闹铃 " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(alarm.triggerTime))
        } else {
            "闹铃 已关闭"
        }
        statusView?.text = TextUtils.join("   ", listOf(
            weatherText,
            "电量 ${if (battery >= 0) "$battery%" else "--"}",
            alarmText,
        ))
    }
}
