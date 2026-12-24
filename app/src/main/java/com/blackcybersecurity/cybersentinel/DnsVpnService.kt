package com.blackcybersecurity.cybersentinel

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean

class DnsVpnService : VpnService() {
    private var vpn: ParcelFileDescriptor? = null
    private val active = AtomicBoolean(false)
    private var worker: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopProtection()
            ACTION_START -> startProtection()
        }
        return START_STICKY
    }

    private fun startProtection() {
        if (active.get()) return
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        try {
            val builder = Builder()
                .setSession("CYBER SENTINEL DNS Protection")
                .addAddress(VPN_CLIENT, 32)
                .addDnsServer(VPN_DNS)
                .addRoute(VPN_DNS, 32)
                .setMtu(1500)
            vpn = builder.establish()
            if (vpn == null) {
                stopSelf()
                return
            }
            active.set(true)
            isRunning = true
            worker = Thread { runDnsLoop() }.also { it.name = "CyberSentinel-DNS"; it.start() }
        } catch (_: Exception) {
            stopProtection()
        }
    }

    private fun runDnsLoop() {
        val fd = vpn ?: return
        val input = FileInputStream(fd.fileDescriptor)
        val output = FileOutputStream(fd.fileDescriptor)
        val buffer = ByteArray(32767)
        while (active.get()) {
            try {
                val n = input.read(buffer)
                if (n <= 0) continue
                val packet = buffer.copyOf(n)
                val parsed = parseIpv4UdpDns(packet) ?: continue
                val response = forwardDns(parsed.payload) ?: continue
                val reply = buildIpv4UdpReply(packet, parsed.ipHeaderLength, parsed.udpSourcePort, parsed.udpDestPort, response)
                synchronized(output) { output.write(reply) }
            } catch (_: Exception) {
                if (!active.get()) break
            }
        }
    }

    private data class DnsPacket(
        val payload: ByteArray,
        val ipHeaderLength: Int,
        val udpSourcePort: Int,
        val udpDestPort: Int
    )

    private fun parseIpv4UdpDns(p: ByteArray): DnsPacket? {
        if (p.size < 28) return null
        val version = (p[0].toInt() ushr 4) and 0xF
        if (version != 4) return null
        val ihl = (p[0].toInt() and 0x0F) * 4
        if (ihl < 20 || p.size < ihl + 8) return null
        if ((p[9].toInt() and 0xFF) != 17) return null
        val srcPort = u16(p, ihl)
        val dstPort = u16(p, ihl + 2)
        if (dstPort != 53) return null
        val len = u16(p, ihl + 4)
        if (len < 8 || ihl + len > p.size) return null
        return DnsPacket(p.copyOfRange(ihl + 8, ihl + len), ihl, srcPort, dstPort)
    }

    private fun forwardDns(query: ByteArray): ByteArray? {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket()
            if (!protect(socket)) return null
            socket.soTimeout = 3500
            val server = InetAddress.getByName(ADGUARD_FAMILY_DNS)
            socket.send(DatagramPacket(query, query.size, server, 53))
            val buf = ByteArray(4096)
            val packet = DatagramPacket(buf, buf.size)
            socket.receive(packet)
            packet.data.copyOf(packet.length)
        } catch (_: Exception) {
            null
        } finally {
            socket?.close()
        }
    }

    private fun buildIpv4UdpReply(
        request: ByteArray, ipLen: Int, srcPort: Int, dstPort: Int, dns: ByteArray
    ): ByteArray {
        val total = 20 + 8 + dns.size
        val out = ByteArray(total)
        out[0] = 0x45
        out[1] = 0
        put16(out, 2, total)
        put16(out, 4, 0)
        put16(out, 6, 0x4000)
        out[8] = 64
        out[9] = 17
        System.arraycopy(VPN_DNS_BYTES, 0, out, 12, 4)
        System.arraycopy(request, 12, out, 16, 4)
        put16(out, 10, checksum(out, 0, 20))
        put16(out, 20, 53)
        put16(out, 22, srcPort)
        put16(out, 24, 8 + dns.size)
        System.arraycopy(dns, 0, out, 28, dns.size)
        return out
    }

    private fun checksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0L
        var i = offset
        while (i < offset + length - 1) {
            sum += (((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)).toLong()
            i += 2
        }
        if ((length and 1) == 1) sum += ((data[offset + length - 1].toInt() and 0xFF) shl 8).toLong()
        while ((sum shr 16) != 0L) sum = (sum and 0xFFFF) + (sum shr 16)
        return sum.inv().toInt() and 0xFFFF
    }

    private fun u16(b: ByteArray, i: Int) = ((b[i].toInt() and 0xFF) shl 8) or (b[i + 1].toInt() and 0xFF)
    private fun put16(b: ByteArray, i: Int, v: Int) {
        b[i] = (v ushr 8).toByte()
        b[i + 1] = v.toByte()
    }

    private fun stopProtection() {
        active.set(false)
        isRunning = false
        try { vpn?.close() } catch (_: Exception) {}
        vpn = null
        worker?.interrupt()
        worker = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "DNS Protection", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        return if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("CYBER SENTINEL is protecting DNS")
                .setContentText("Family-safe DNS filtering is active")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentIntent(open)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("CYBER SENTINEL")
                .setContentText("DNS protection is active")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setOngoing(true)
                .build()
        }
    }

    override fun onDestroy() {
        active.set(false)
        isRunning = false
        try { vpn?.close() } catch (_: Exception) {}
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.blackcybersecurity.cybersentinel.START"
        const val ACTION_STOP = "com.blackcybersecurity.cybersentinel.STOP"
        private const val CHANNEL_ID = "cyber_sentinel_dns"
        private const val NOTIFICATION_ID = 901
        private const val VPN_CLIENT = "10.111.222.2"
        private const val VPN_DNS = "10.111.222.1"
        private val VPN_DNS_BYTES = byteArrayOf(10.toByte(), 111.toByte(), 222.toByte(), 1.toByte())
        private const val ADGUARD_FAMILY_DNS = "94.140.14.15"
        @Volatile var isRunning: Boolean = false
    }
}
