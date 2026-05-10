package com.quickcall

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.quickcall.data.Contact
import com.quickcall.data.ContactsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LockScreenActivity : ComponentActivity() {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val repository by lazy { ContactsRepository(applicationContext) }

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            finish()
        }
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }

        // Touches outside the card pass through to the lock screen
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)

        // Position the floating window at the bottom-center
        window.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        window.attributes = window.attributes.also { it.y = dpToPx(60) }

        registerReceiver(unlockReceiver, IntentFilter(Intent.ACTION_USER_PRESENT))

        scope.launch {
            val contacts = withContext(Dispatchers.IO) { repository.contacts.first() }
            buildUI(contacts)
        }
    }

    override fun onDestroy() {
        unregisterReceiver(unlockReceiver)
        scope.cancel()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        finish()
    }

    private fun buildUI(contacts: List<Contact>) {
        val dp = resources.displayMetrics.density

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(18), dpToPx(14), dpToPx(18), dpToPx(18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24 * dp
                setColor(Color.argb(235, 20, 20, 20))
            }
            elevation = 10 * dp
        }

        val header = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dpToPx(8) }
        }

        val title = TextView(this).apply {
            text = "Quick Call"
            setTextColor(Color.argb(180, 210, 210, 210))
            textSize = 12f
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val closeBtn = TextView(this).apply {
            text = "✕"
            setTextColor(Color.argb(180, 210, 210, 210))
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dpToPx(8), 0, 0, 0)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.END or Gravity.CENTER_VERTICAL
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { finish() }
        }

        header.addView(title)
        header.addView(closeBtn)
        card.addView(header)

        contacts.take(3).forEachIndexed { i, contact ->
            if (i > 0) {
                card.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(8)
                    )
                })
            }
            card.addView(buildCallButton(contact, dp))
        }

        setContentView(card)
    }

    private fun buildCallButton(contact: Contact, dp: Float): TextView {
        val label = contact.name.ifBlank { contact.number }
        return TextView(this).apply {
            text = "📞  $label"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dpToPx(28), dpToPx(18), dpToPx(28), dpToPx(18))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16 * dp
                setColor(Color.argb(255, 46, 125, 50))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { makeCall(contact.number) }
        }
    }

    private fun makeCall(number: String) {
        val action = if (checkSelfPermission(Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        ) Intent.ACTION_CALL else Intent.ACTION_DIAL

        startActivity(Intent(action, Uri.parse("tel:$number")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
        finish()
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}
