package com.blackcybersecurity.cybersentinel

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: TextView
    private val featureRows = mutableListOf<Pair<TextView, String>>()
    private val handler = Handler(Looper.getMainLooper())
    private var scanSession = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(3, 8, 18)
        window.navigationBarColor = Color.rgb(3, 8, 18)
        showSplash()
        handler.postDelayed({ if (!isFinishing) { buildScreen(); refresh() } }, 1300)
    }

    private fun brandHeader(splash: Boolean = false): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        val mark = ImageView(this).apply {
            setImageResource(R.drawable.ic_sentinel_brand)
            contentDescription = "CYBER SENTINEL shield logo"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        box.addView(mark, LinearLayout.LayoutParams(if (splash) 150.dp() else 86.dp(), if (splash) 150.dp() else 86.dp()))
        val title = TextView(this).apply {
            text = "CYBER"
            textSize = if (splash) 34f else 27f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        box.addView(title, matchWrap())
        val sub = TextView(this).apply {
            text = "SENTINEL"
            textSize = if (splash) 35f else 29f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.rgb(0, 190, 255))
            gravity = Gravity.CENTER
            letterSpacing = 0.10f
        }
        box.addView(sub, matchWrap())
        val tagline = TextView(this).apply {
            text = "SCAN  •  PROTECT  •  SECURE"
            textSize = 11f
            setTextColor(Color.rgb(0, 190, 255))
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
            setPadding(0, 8, 0, 2)
        }
        box.addView(tagline, matchWrap())
        return box
    }

    private fun showSplash() {
        val page = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(3, 8, 18))
        }
        page.addView(brandHeader(true), LinearLayout.LayoutParams(-1, -2))
        setContentView(page)
    }

    private fun buildScreen() {
        val cyan = Color.rgb(0, 190, 255)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(16.dp(), 8.dp(), 16.dp(), 18.dp())
            setBackgroundColor(Color.rgb(7, 13, 22))
        }
        page.addView(brandHeader(), matchWrap())

        status = TextView(this).apply {
            textSize = 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(14, 16, 14, 16)
            background = rounded(Color.rgb(17, 29, 42), 12)
        }
        page.addView(status, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10.dp() })

        toggle = TextView(this).apply {
            textSize = 17f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(14, 16, 14, 16)
            isClickable = true
            isFocusable = true
            setTextColor(Color.rgb(4, 25, 17))
            background = rounded(cyan, 14)
            setOnClickListener { toggleProtection() }
        }
        page.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14.dp() })

        val featureBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 10.dp(), 16.dp(), 10.dp())
            background = rounded(Color.rgb(13, 23, 35), 12)
        }
        listOf("Ad & tracker filtering", "Adult-content filtering", "Safer DNS for known malicious domains", "No account required · No browsing history stored").forEach { label ->
            val row = TextView(this).apply {
                textSize = 15f
                setPadding(0, 8.dp(), 0, 8.dp())
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(Color.rgb(155, 169, 184))
            }
            featureRows.add(row to label)
            featureBox.addView(row, matchWrap())
        }
        page.addView(featureBox, matchWrap())

        val scannerBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14.dp(), 14.dp(), 14.dp(), 14.dp())
            background = rounded(Color.rgb(13, 23, 35), 12)
        }
        val scannerTitle = TextView(this).apply {
            text = "CYBER LINK SCANNER"
            textSize = 18f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(cyan)
        }
        scannerBox.addView(scannerTitle, matchWrap())
        val scannerHelp = TextView(this).apply {
            text = "Paste a website link below. CYBER SENTINEL checks suspicious patterns and compares the address with the free OpenPhish phishing feed. Your link is not uploaded."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6.dp(), 0, 10.dp())
        }
        scannerBox.addView(scannerHelp, matchWrap())
        val linkInput = EditText(this).apply {
            hint = "https://example.com"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            isSingleLine = true
            setPadding(12.dp(), 10.dp(), 12.dp(), 10.dp())
            background = rounded(Color.rgb(25, 39, 54), 9)
        }
        val linkRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        linkRow.addView(linkInput, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 8.dp() })
        val cancelButton = TextView(this).apply {
            text = "CANCEL"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(12.dp(), 13.dp(), 12.dp(), 13.dp())
            background = rounded(Color.rgb(180, 48, 58), 9)
            isClickable = true
            isFocusable = true
        }
        linkRow.addView(cancelButton, LinearLayout.LayoutParams(-2, -2))
        scannerBox.addView(linkRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9.dp() })
        val scanButton = TextView(this).apply {
            text = "SCAN LINK"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(4, 25, 17))
            setPadding(12.dp(), 12.dp(), 12.dp(), 12.dp())
            background = rounded(cyan, 10)
            isClickable = true
            isFocusable = true
        }
        scannerBox.addView(scanButton, matchWrap())
        val terminal = TextView(this).apply {
            text = "╔══ CYBER SENTINEL // LIVE CONSOLE ══╗\\nroot@sentinel:~# awaiting_target_\\n[SYS] Secure analysis engine online\\n[SYS] Threat intelligence module ready\\n╚═══════════════════════════════════╝"
            textSize = 11f
            typeface = Typeface.create("monospace", Typeface.BOLD)
            setTextColor(Color.rgb(65, 255, 135))
            setPadding(14.dp(), 14.dp(), 14.dp(), 14.dp())
            setLineSpacing(3.dp().toFloat(), 1.0f)
            letterSpacing = 0.025f
            minHeight = 142.dp()
            background = rounded(Color.rgb(1, 7, 5), 10)
            elevation = 5.dp().toFloat()
        }
        scannerBox.addView(terminal, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10.dp() })
        val scanResult = TextView(this).apply {
            text = "Scan result will appear here."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(2.dp(), 10.dp(), 2.dp(), 0)
        }
        scannerBox.addView(scanResult, matchWrap())
        cancelButton.setOnClickListener {
            // Invalidate any in-flight scan so its background result cannot overwrite cancellation.
            scanSession++
            linkInput.text.clear()
            scanButton.isEnabled = true
            scanButton.text = "SCAN LINK"
            scanResult.text = "Scan cancelled. Link cleared."
            scanResult.setTextColor(Color.LTGRAY)
            terminal.text = "╔══ CYBER SENTINEL // LIVE CONSOLE ══╗\nroot@sentinel:~# cancel --clear\n[SYS] Scan cancelled by user\n[SYS] URL input cleared\n[SYS] Ready for a new target"
            terminal.setTextColor(Color.rgb(255, 190, 70))
        }
        scanButton.setOnClickListener {
            val thisSession = ++scanSession
            val raw = linkInput.text.toString()
            val local = inspectLink(raw)

            // A new target always clears the previous report immediately.
            scanResult.text = ""
            scanResult.setTextColor(Color.LTGRAY)
            terminal.text = "╔══ CYBER SENTINEL // LIVE CONSOLE ══╗\\nroot@sentinel:~# new_scan --target\\n[SYS] Previous report cleared\\n[SYS] Initializing analysis session..."
            terminal.setTextColor(Color.rgb(65, 255, 135))

            if (local.first.startsWith("INVALID")) {
                terminal.append("\\n[ERR] URL validation failed\\n[STOP] Scan aborted — invalid target")
                terminal.setTextColor(Color.rgb(255, 95, 95))
                scanResult.text = local.first + "\\n" + local.second
                scanResult.setTextColor(Color.rgb(255, 120, 120))
                return@setOnClickListener
            }

            scanButton.isEnabled = false
            scanButton.text = "SCANNING..."
            scanResult.text = "Analyzing new target…"
            scanResult.setTextColor(Color.rgb(0, 190, 255))

            val targetHost = Uri.parse(if (raw.contains("://")) raw else "https://$raw").host ?: "unknown"
            val stages = listOf(
                "[+] target parsed: $targetHost",
                "[+] heuristic engine: inspecting URL patterns",
                "[+] threat-intel: connecting to OpenPhish feed",
                "[+] comparing hostname against community indicators"
            )
            stages.forEachIndexed { index, line ->
                handler.postDelayed({
                    if (!isFinishing && thisSession == scanSession) terminal.append("\\n" + line)
                }, (index * 420L) + 250L)
            }

            Thread {
                try { Thread.sleep(1750) } catch (_: InterruptedException) { }
                val threat = LinkThreatFeed(this).check(raw)
                runOnUiThread {
                    if (thisSession != scanSession || isFinishing) return@runOnUiThread
                    scanButton.isEnabled = true
                    scanButton.text = "SCAN LINK"
                    when (threat) {
                        LinkThreatFeed.Result.PHISHING -> {
                            terminal.append("\\n[!!] MATCH: KNOWN PHISHING INDICATOR\\n[+] Intelligence lookup complete\\n[!] SCAN COMPLETE // THREAT FOUND")
                            terminal.setTextColor(Color.rgb(255, 75, 75))
                            scanResult.text = "DANGEROUS — KNOWN PHISHING LINK\\nThis address matches a known phishing entry in the OpenPhish community feed. Do not open it or enter any information."
                            scanResult.setTextColor(Color.rgb(255, 90, 90))
                        }
                        LinkThreatFeed.Result.NOT_LISTED -> {
                            terminal.append("\\n[+] No matching entry in current feed\\n[✓] SCAN COMPLETE // CHECKS FINISHED\\n[!] NOT LISTED does not mean SAFE")
                            terminal.setTextColor(Color.rgb(65, 255, 135))
                            if (local.first.startsWith("SUSPICIOUS")) {
                                scanResult.text = local.first + "\\n" + local.second + "\\n\\nOpenPhish: no matching entry found. This does NOT mean the link is safe."
                                scanResult.setTextColor(Color.rgb(255, 120, 120))
                            } else {
                                scanResult.text = "NOT LISTED — NOT VERIFIED\\nNo match was found in the OpenPhish community feed and no obvious local warning pattern was found. This does NOT prove the website is safe. Never enter passwords, OTPs or payment details unless you independently trust the site."
                                scanResult.setTextColor(Color.rgb(255, 205, 90))
                            }
                        }
                        LinkThreatFeed.Result.UNAVAILABLE -> {
                            terminal.append("\\n[!!] Threat feed connection unavailable\\n[!] ONLINE CHECK INCOMPLETE — RESULT UNVERIFIED")
                            terminal.setTextColor(Color.rgb(255, 190, 70))
                            scanResult.text = local.first + "\\n" + local.second + "\\n\\nONLINE CHECK UNAVAILABLE — the threat feed could not be reached. The result is not verified; do not treat it as safe."
                            scanResult.setTextColor(Color.rgb(255, 205, 90))
                        }
                    }
                }
            }.start()
        }
        page.addView(scannerBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 14.dp() })

        val note = TextView(this).apply {
            text = "DNS filtering cannot block every ad or threat. Link scanning checks a community phishing feed and local warning patterns; it cannot detect every malicious site or guarantee safety. Payment apps such as bKash, Nagad and Rocket must be tested on your device. If any app has connection trouble, turn protection off."
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(3.dp(), 12.dp(), 3.dp(), 5.dp())
        }
        page.addView(note, matchWrap())
        val credit = TextView(this).apply {
            text = "BLACK CYBER SECURITY BANGLADESH TEAM"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8.dp(), 0, 0)
        }
        page.addView(credit, matchWrap())

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.rgb(7, 13, 22))
            addView(page, ViewGroup.LayoutParams(-1, -2))
        }
        setContentView(scroll)
    }

    private fun inspectLink(raw: String): Pair<String, String> {
        val input = raw.trim()
        if (input.isEmpty()) return Pair("INVALID LINK", "Please paste a website link first.")
        if (input.any { it.isWhitespace() }) return Pair("INVALID LINK", "The link contains spaces. Check the copied address.")
        val candidate = if (input.contains("://")) input else "https://$input"
        val uri = try { Uri.parse(candidate) } catch (_: Exception) { null }
        val host = uri?.host?.lowercase()
        if (uri == null || host.isNullOrBlank() || !host.contains(".")) {
            return Pair("INVALID LINK", "A valid website hostname could not be read.")
        }

        val reasons = mutableListOf<String>()
        if (uri.scheme?.lowercase() != "https") reasons.add("The link does not use HTTPS.")
        if (uri.userInfo != null || candidate.substringAfter("://", "").substringBefore("/").contains("@")) {
            reasons.add("The address uses an @ sign that can disguise the real destination.")
        }
        if (host.startsWith("xn--") || host.split(".").any { it.startsWith("xn--") }) reasons.add("The hostname contains punycode characters.")
        if (host.matches(Regex("^(\\d{1,3}\\.){3}\\d{1,3}$"))) reasons.add("The destination is a raw IP address, not a normal domain.")
        if (host.count { it == '-' } >= 3) reasons.add("The hostname contains several hyphens.")
        if (host.split(".").size >= 5) reasons.add("The hostname has many subdomains.")
        if (candidate.length > 180) reasons.add("The link is unusually long.")
        val suspiciousWords = listOf("login", "verify", "password", "otp", "wallet", "bank", "account", "secure", "update", "confirm")
        if (suspiciousWords.any { host.contains(it) }) reasons.add("The hostname contains words often used in fake sign-in links.")
        if (reasons.isNotEmpty()) return Pair("SUSPICIOUS — BE CAREFUL", reasons.joinToString("\n• ", prefix = "• "))
        return Pair("UNKNOWN — NOT VERIFIED", "No obvious warning pattern was found, but this does not prove the website is safe. Do not enter passwords, OTPs or payment details unless you trust the site.")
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
            } else launchService()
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
        if (requestCode == REQUEST_VPN && resultCode == RESULT_OK) launchService() else refresh()
    }
    override fun onResume() { super.onResume(); if (::status.isInitialized) refresh() }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius * resources.displayMetrics.density
    }
    private fun Int.dp() = (this * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    companion object { private const val REQUEST_VPN = 4107 }
}