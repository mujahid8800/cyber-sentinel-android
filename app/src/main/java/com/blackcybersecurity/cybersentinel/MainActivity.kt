package com.blackcybersecurity.cybersentinel

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 13, 22)
        window.navigationBarColor = Color.rgb(7, 13, 22)
        buildScreen()
        refresh()
    }

    private fun buildScreen() {
        val bg = Color.rgb(7, 13, 22)
        val green = Color.rgb(47, 220, 143)
        val white = Color.WHITE
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(26, 34, 26, 24)
            setBackgroundColor(bg)
        }

        val brand = TextView(this).apply {
            text = "⬡"
            textSize = 58f
            setTextColor(green)
            gravity = Gravity.CENTER
        }
        page.addView(brand, matchWrap())

        val title = TextView(this).apply {
            text = "CYBER SENTINEL"
            textSize = 27f
            setTextColor(white)
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
        }
        page.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "YOUR DIGITAL WORLD. YOUR PROTECTION."
            textSize = 10f
            setTextColor(green)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 28)
        }
        page.addView(subtitle, matchWrap())

        status = TextView(this).apply {
            textSize = 18f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(18, 22, 18, 22)
            text = "Protection is OFF"
            setBackgroundColor(Color.rgb(17, 29, 42))
        }
        page.addView(status, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 20 })

        toggle = Button(this).apply {
            text = "START PROTECTION"
            textSize = 15f
            setTextColor(Color.rgb(4, 20, 14))
            setBackgroundColor(green)
            setOnClickListener { startProtection() }
        }
        page.addView(toggle, LinearLayout.LayoutParams(-1, 56).apply { bottomMargin = 22 })

        val features = TextView(this).apply {
            text = "✓  Ad & tracker filtering\n\n✓  Adult-content filtering\n\n✓  Safer DNS for known malicious domains\n\n✓  No account required · No browsing history stored"
            textSize = 15f
            setTextColor(Color.rgb(215, 226, 236))
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(13, 23, 35))
        }
        page.addView(features, LinearLayout.LayoutParams(-1, -2))

        val note = TextView(this).apply {
            text = "Uses a free family-safe DNS resolver. Protection depends on the resolver's blocklists; no filter can catch every ad or threat. Some apps may use their own encrypted DNS."
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(4, 18, 4, 8)
        }
        page.addView(note, matchWrap())

        val credit = TextView(this).apply {
            text = "BLACK CYBER SECURITY BANGLADESH TEAM"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 0)
        }
        page.addView(credit, matchWrap())
        setContentView(page)
    }

    private fun startProtection() {
        val consent = VpnService.prepare(this)
        if (consent != null) {
            @Suppress("DEPRECATION")
            startActivityForResult(consent, REQUEST_VPN)
        } else {
            launchService()
        }
    }

    private fun launchService() {
        val i = Intent(this, DnsVpnService::class.java).setAction(DnsVpnService.ACTION_START)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        status.text = "Starting protection…"
        toggle.text = "PROTECTION REQUESTED"
    }

    private fun refresh() {
        val running = DnsVpnService.isRunning
        status.text = if (running) "🛡 Protection is ACTIVE" else "Protection is OFF"
        toggle.text = if (running) "STOP PROTECTION" else "START PROTECTION"
        toggle.setOnClickListener {
            if (DnsVpnService.isRunning) {
                startService(Intent(this, DnsVpnService::class.java).setAction(DnsVpnService.ACTION_STOP))
                status.text = "Protection is OFF"
                toggle.text = "START PROTECTION"
                toggle.setOnClickListener { startProtection() }
            } else startProtection()
        }
    }

    @Deprecated("Deprecated by Android; VPN consent result remains compatible")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_VPN && resultCode == RESULT_OK) launchService()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refresh()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    companion object { private const val REQUEST_VPN = 4107 }
}
