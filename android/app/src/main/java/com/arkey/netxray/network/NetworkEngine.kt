package com.arkey.netxray.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

data class PingProbeResult(
    val rttMs: Double?,
    val detail: String
)

object NetworkEngine {

    private val downloadUrls = listOf(
        "https://speed.cloudflare.com/__down?bytes=50000000",
        "https://proof.ovh.net/files/100Mb.dat",
        "https://mirror.yandex.ru/centos-stream/9-stream/BaseOS/x86_64/iso/CentOS-Stream-9-latest-x86_64-dvd1.iso"
    )
    private val uploadUrls = listOf(
        "https://speed.cloudflare.com/__up",
        "https://httpbin.org/post"
    )

    suspend fun measurePingDetailed(host: String, timeoutMs: Int = 2500): PingProbeResult =
        withContext(Dispatchers.IO) {
            val cleanHost = host.trim()
                .removePrefix("https://")
                .removePrefix("http://")
                .substringBefore("/")

            if (cleanHost.isBlank()) {
                return@withContext PingProbeResult(null, "пустой хост")
            }

            // 1. Проверяем DNS отдельно, чтобы сразу видеть, резолвится ли имя
            val resolvedIp = try {
                InetAddress.getAllByName(cleanHost).firstOrNull()?.hostAddress
            } catch (e: Exception) {
                return@withContext PingProbeResult(null, "DNS: ${e.javaClass.simpleName}")
            }

            // 2. Пробуем TCP-подключение по стандартным портам
            var lastSocketError = "timeout"
            for (port in intArrayOf(443, 80, 53)) {
                val start = System.nanoTime()
                try {
                    Socket().use { socket ->
                        socket.soTimeout = timeoutMs
                        val target = if (resolvedIp != null) {
                            InetSocketAddress(resolvedIp, port)
                        } else {
                            InetSocketAddress(cleanHost, port)
                        }
                        socket.connect(target, timeoutMs)
                        val rtt = ((System.nanoTime() - start) / 1_000_000.0).coerceAtLeast(0.1)
                        return@withContext PingProbeResult(rtt, "TCP:$port ($resolvedIp)")
                    }
                } catch (e: Exception) {
                    lastSocketError = "TCP:$port ${e.javaClass.simpleName}"
                }
            }

            // 3. Запасной вариант — корень хоста по HTTPS (без /generate_204)
            val start = System.nanoTime()
            var conn: HttpURLConnection? = null
            return@withContext try {
                conn = (URL("https://$cleanHost/").openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    instanceFollowRedirects = true
                    connectTimeout = timeoutMs
                    readTimeout = timeoutMs
                }
                conn.connect()
                val code = conn.responseCode
                val rtt = ((System.nanoTime() - start) / 1_000_000.0).coerceAtLeast(0.1)
                PingProbeResult(rtt, "HTTP:$code ($resolvedIp)")
            } catch (e: Exception) {
                PingProbeResult(null, "$lastSocketError / HTTP:${e.javaClass.simpleName}")
            } finally {
                conn?.disconnect()
            }
        }

    fun calcJitterMs(samples: List<Double>): Double {
        if (samples.size < 2) return 0.0
        var sum = 0.0
        for (i in 1 until samples.size) {
            sum += abs(samples[i] - samples[i - 1])
        }
        return sum / (samples.size - 1)
    }

    suspend fun runDownloadTest(
        durationSec: Int,
        threads: Int = 4,
        onTick: suspend (mbps: Double, progress01: Float) -> Unit
    ): Double = withContext(Dispatchers.IO) {
        val totalBytes = AtomicLong(0L)
        val startNs = System.nanoTime()
        val durationNs = durationSec.coerceIn(5, 60) * 1_000_000_000L

        coroutineScope {
            val reporter = launch {
                while (isActive) {
                    val elapsedNs = System.nanoTime() - startNs
                    if (elapsedNs >= durationNs) break
                    val sec = (elapsedNs / 1_000_000_000.0).coerceAtLeast(0.25)
                    val mbps = (totalBytes.get() * 8.0) / (sec * 1_000_000.0)
                    val pct = (elapsedNs.toFloat() / durationNs.toFloat()).coerceIn(0f, 1f)
                    onTick(mbps, pct)
                    kotlinx.coroutines.delay(250)
                }
            }

            val workers = List(threads) { idx ->
                launch {
                    val buffer = ByteArray(64 * 1024)
                    val url = downloadUrls[idx % downloadUrls.size]
                    while (isActive && (System.nanoTime() - startNs) < durationNs) {
                        var conn: HttpURLConnection? = null
                        try {
                            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                                connectTimeout = 6000
                                readTimeout = 8000
                                instanceFollowRedirects = true
                                setRequestProperty("Cache-Control", "no-cache")
                                setRequestProperty("User-Agent", "NetXray-Android/0.7.2")
                            }
                            conn.connect()
                            if (conn.responseCode in 200..299) {
                                conn.inputStream.use { input: InputStream ->
                                    while (isActive && (System.nanoTime() - startNs) < durationNs) {
                                        val read = input.read(buffer)
                                        if (read <= 0) break
                                        totalBytes.addAndGet(read.toLong())
                                    }
                                }
                            }
                        } catch (_: Exception) {
                            kotlinx.coroutines.delay(300)
                        } finally {
                            conn?.disconnect()
                        }
                    }
                }
            }

            workers.forEach { it.join() }
            reporter.cancel()
        }

        val elapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.3)
        (totalBytes.get() * 8.0) / (elapsedSec * 1_000_000.0)
    }

    suspend fun runUploadTest(
        durationSec: Int,
        onTick: suspend (mbps: Double, progress01: Float) -> Unit
    ): Double = withContext(Dispatchers.IO) {
        val totalBytes = AtomicLong(0L)
        val payload = ByteArray(128 * 1024)
        val startNs = System.nanoTime()
        val durationNs = durationSec.coerceIn(5, 60) * 1_000_000_000L

        coroutineScope {
            val reporter = launch {
                while (isActive) {
                    val elapsedNs = System.nanoTime() - startNs
                    if (elapsedNs >= durationNs) break
                    val sec = (elapsedNs / 1_000_000_000.0).coerceAtLeast(0.25)
                    val mbps = (totalBytes.get() * 8.0) / (sec * 1_000_000.0)
                    val pct = (elapsedNs.toFloat() / durationNs.toFloat()).coerceIn(0f, 1f)
                    onTick(mbps, pct)
                    kotlinx.coroutines.delay(250)
                }
            }

            val workers = List(2) { idx ->
                launch {
                    val url = uploadUrls[idx % uploadUrls.size]
                    var errors = 0
                    while (isActive && (System.nanoTime() - startNs) < durationNs) {
                        var conn: HttpURLConnection? = null
                        try {
                            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                                requestMethod = "POST"
                                doOutput = true
                                instanceFollowRedirects = true
                                connectTimeout = 6000
                                readTimeout = 8000
                                setFixedLengthStreamingMode(payload.size)
                                setRequestProperty("Content-Type", "application/octet-stream")
                            }
                            conn.outputStream.use { out: OutputStream ->
                                out.write(payload)
                                out.flush()
                            }
                            val code = conn.responseCode
                            if (code in 200..399) {
                                errors = 0
                                totalBytes.addAndGet(payload.size.toLong())
                            } else {
                                errors++
                                if (errors >= 3) break
                            }
                        } catch (_: Exception) {
                            errors++
                            if (errors >= 3) break
                        } finally {
                            conn?.disconnect()
                        }
                    }
                }
            }

            workers.forEach { it.join() }
            reporter.cancel()
        }

        val elapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.3)
        (totalBytes.get() * 8.0) / (elapsedSec * 1_000_000.0)
    }
}
