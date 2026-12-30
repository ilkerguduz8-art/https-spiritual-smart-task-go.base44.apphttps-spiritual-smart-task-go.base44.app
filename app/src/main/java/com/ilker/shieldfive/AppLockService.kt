package com.ilker.shieldfive

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.content.Context
import android.content.SharedPreferences
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import java.security.MessageDigest

class AppLockService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: SharedPreferences
    private lateinit var windowManager: WindowManager
    private var activePackage: String? = null
    private var unlockedPackage: String? = null
    private var overlay: View? = null
    private var ticker: Runnable? = null

    override fun onServiceConnected() {
        prefs = getSharedPreferences("shieldfive", Context.MODE_PRIVATE)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val foregroundPackage = event?.packageName?.toString() ?: return
        if (foregroundPackage == packageName || overlay != null) return

        if (activePackage != foregroundPackage) {
            activePackage = foregroundPackage
            if (unlockedPackage != foregroundPackage) unlockedPackage = null
        }

        val selected = prefs.getStringSet("locked_packages", emptySet()).orEmpty()
        if (foregroundPackage in selected && unlockedPackage != foregroundPackage) {
            showLock(foregroundPackage)
        }
    }

    override fun onInterrupt() {
        dismissOverlay()
    }

    override fun onDestroy() {
        dismissOverlay()
        super.onDestroy()
    }

    private fun showLock(targetPackage: String) {
        if (overlay != null) return
        val appName = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(targetPackage, 0)).toString()
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            targetPackage
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.argb(245, 9, 14, 29))
            isFocusableInTouchMode = true
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            background = rounded(Color.rgb(21, 27, 46), 24)
        }
        val title = TextView(this).apply {
            text = "ShieldFive Kilidi"
            textSize = 23f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val description = TextView(this).apply {
            text = "$appName uygulamasını açmak için PIN'ini gir."
            textSize = 15f
            setTextColor(Color.rgb(174, 182, 202))
            gravity = Gravity.CENTER
        }
        val input = EditText(this).apply {
            hint = "5 haneli PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(5))
            isSingleLine = true
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(Color.rgb(32, 40, 61), 14)
        }
        val status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(255, 131, 131))
            gravity = Gravity.CENTER
        }
        val unlockButton = Button(this).apply {
            text = "Kilidi Aç"
            setTextColor(Color.rgb(11, 16, 32))
            background = rounded(Color.rgb(88, 231, 215), 14)
        }

        card.addView(title, params(-1, -2, 0, 0, 0, 10))
        card.addView(description, params(-1, -2, 0, 0, 0, 18))
        card.addView(input, params(-1, dp(54), 0, 0, 0, 8))
        card.addView(status, params(-1, -2, 0, 0, 0, 8))
        card.addView(unlockButton, params(-1, dp(52), 0, 0, 0, 0))
        root.addView(
            card,
            FrameLayout.LayoutParams(
                (resources.displayMetrics.widthPixels - dp(40)).coerceAtLeast(dp(280)),
                -2,
                Gravity.CENTER
            )
        )

        overlay = root
        windowManager.addView(
            root,
            WindowManager.LayoutParams(
                -1,
                -1,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            }
        )
        root.requestFocus()
        unlockButton.setOnClickListener {
            val lockoutUntil = prefs.getLong("lockout_until", 0L)
            if (System.currentTimeMillis() < lockoutUntil) {
                updateLockout(status, input, unlockButton)
                return@setOnClickListener
            }
            val pin = input.text.toString()
            if (pin.length != 5) {
                status.text = "5 rakamlı PIN'ini gir."
                return@setOnClickListener
            }
            val expected = prefs.getString("pin_hash", null)
            if (expected != null && pinHash(pin) == expected) {
                prefs.edit().remove("failed_attempts").remove("lockout_until").apply()
                unlockedPackage = targetPackage
                dismissOverlay()
            } else {
                input.text.clear()
                val attempts = prefs.getInt("failed_attempts", 0) + 1
                if (attempts >= 2) {
                    prefs.edit()
                        .putInt("failed_attempts", 0)
                        .putLong("lockout_until", System.currentTimeMillis() + 60_000L)
                        .apply()
                    updateLockout(status, input, unlockButton)
                } else {
                    prefs.edit().putInt("failed_attempts", attempts).apply()
                    status.text = "PIN yanlış. Bir deneme daha yapabilirsin."
                }
            }
        }
        updateLockout(status, input, unlockButton)
    }

    private fun updateLockout(status: TextView, input: EditText, button: Button) {
        ticker?.let(handler::removeCallbacks)
        val remaining = prefs.getLong("lockout_until", 0L) - System.currentTimeMillis()
        if (remaining <= 0L) {
            if (prefs.contains("lockout_until")) {
                prefs.edit().remove("lockout_until").putInt("failed_attempts", 0).apply()
            }
            input.isEnabled = true
            button.isEnabled = true
            status.text = ""
            return
        }
        input.isEnabled = false
        button.isEnabled = false
        status.text = "İki yanlış deneme. ${((remaining + 999) / 1000)} saniye bekle."
        ticker = Runnable { updateLockout(status, input, button) }
        handler.postDelayed(ticker!!, 1000L)
    }

    private fun dismissOverlay() {
        ticker?.let(handler::removeCallbacks)
        ticker = null
        val current = overlay ?: return
        overlay = null
        if (::windowManager.isInitialized) windowManager.removeView(current)
    }

    private fun pinHash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun rounded(color: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun params(width: Int, height: Int, left: Int, top: Int, right: Int, bottom: Int) =
        LinearLayout.LayoutParams(width, height).apply {
            setMargins(dp(left), dp(top), dp(right), dp(bottom))
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()
}
