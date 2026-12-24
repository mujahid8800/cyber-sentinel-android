package com.blackcybersecurity.cybersentinel

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: TextView
    private val featureRows = mutableListOf<Pair<TextView, String>>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(3, 8, 18)
        window.navigationBarColor = Color.rgb(3, 8, 18)
        showSplash()
        handler.postDelayed({
            if (!isFinishing) {
                buildScreen()
                refresh()
            }
        }, 1800)
    }

    private fun showSplash() {
        val splash = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(3, 8, 18))
            setPadding(18, 18, 18, 18)
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.cyber_sentinel_logo)
            contentDescription = "CYBER SENTINEL"
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        splash.addView(logo, LinearLayout.LayoutParams(-1, -1))
        setContentView(splash)
    }

    private fun buildScreen() {
        val bg = Color.rgb(7, 13, 22)
        val cyan = Color.rgb(0, 190, 255)
        val white = Color.WHITE
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 18, 22, 22)
            setBackgroundColor(bg)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.cyber_sentinel_logo)
            contentDescription = "CYBER SENTINEL logo"
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        page.addView(logo, LinearLayout.LayoutParams(-1, 0, 2f).apply {
            bottomMargin = 8
        })

        val subtitle = TextView(this).apply {
            text = "SCAN  •  PROTECT  •  SECURE"
            textSize = 12f
            setTextColor(cyan)
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
            setPadding(0, 4, 0, 18)
        }
        page.addView(subtitle, matchWrap())

        status = TextView(this).apply {
            textSize = 19f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(16, 18, 16, 18)
            background = rounded(Color.rgb(17, 29, 42), 12)
        }
        page.addView(status, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 })

        toggle = TextView(this).apply {
            textSize = 17f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(16, 17, 16, 17)
            isClickable = true
            isFocusable = true
            setTextColor(Color.rgb(4, 25, 17))
            background = rounded(cyan, 14)
            contentDescription = "Protection on off switch"
            setOnClickListener { toggleProtection() }
        }
        page.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 20 })

        val featureBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            background = rounded(Color.rgb(13, 23, 35), 12)
        }
        val features = listOf(
            "Ad & tracker filtering",
            "Adult-content filtering",
            "Safer DNS for known malicious domains",
            "No account required · No browsing history stored"
        )
        features.forEach { label ->
            val row = TextView(this).apply {
                textSize = 16f
                setPadding(0, 10, 0, 10)
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(Color.rgb(155, 169, 184))
            }
            featureRows.add(row to label)
            featureBox.addView(row, matchWrap())
        }
        page.addView(featureBox, matchWrap())

        val note = TextView(this).apply {
            text = "Uses a free family-safe DNS resolver. No filter catches every ad or threat. Banking and payment apps should be tested on your phone before relying on protection. If Android reports “Private DNS server cannot be accessed”, set Settings > Network & internet > Private DNS to Automatic, then try again."
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(4, 16, 4, 8)
        }
        page.addView(note, matchWrap())

        val credit = TextView(this).apply {
            text = "BLACK CYBER SECURITY BANGLADESH TEAM"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }
        page.addView(credit, matchWrap())
        setContentView(page)
    }

    private fun toggleProtection() {
        if (DnsVpnService.isRunning) {
            startService(Intent(this, DnsVpnService::class.java).setAction(DnsVpnService.ACTION_STOP))
            handler.postDelayed({ refresh() }, 350)
        } else {
            val consent = VpnService.prepare(this)
            if (consent != null) {
                @Suppress("DEPRECATION")
                startActivityForResult(consent, REQUEST_VPN)
            } else {
                launchService()
            }
        }
    }

    private fun launchService() {
        val i = Intent(this, DnsVpnService::class.java).setAction(DnsVpnService.ACTION_START)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        status.text = "Starting protection…"
        toggle.text = "PLEASE WAIT"
        handler.postDelayed({ refresh() }, 900)
    }

    private fun refresh() {
        if (!::status.isInitialized) return
        val running = DnsVpnService.isRunning
        status.text = if (running) "🛡 Protection is ON" else "Protection is OFF"
        toggle.text = if (running) "●  TURN PROTECTION OFF" else "●  TURN PROTECTION ON"
        toggle.setTextColor(if (running) Color.WHITE else Color.rgb(4, 25, 17))
        toggle.background = rounded(if (running) Color.rgb(190, 61, 68) else Color.rgb(0, 190, 255), 14)
        featureRows.forEach { (view, label) ->
            view.text = (if (running) "✓  " else "○  ") + label
            view.setTextColor(if (running) Color.rgb(0, 190, 255) else Color.rgb(155, 169, 184))
        }
    }

    @Deprecated("Deprecated by Android; VPN consent result remains compatible")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_VPN && resultCode == RESULT_OK) launchService()
        else refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refresh()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius * resources.displayMetrics.density
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    companion object { private const val REQUEST_VPN = 4107 }
}