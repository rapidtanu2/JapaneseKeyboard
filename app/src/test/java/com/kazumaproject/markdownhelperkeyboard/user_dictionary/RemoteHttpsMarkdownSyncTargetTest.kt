package com.kazumaproject.markdownhelperkeyboard.user_dictionary

import android.util.Base64
import com.sun.net.httpserver.HttpServer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RemoteHttpsMarkdownSyncTargetTest {

    @Test
    fun plainMarkdownEndpointReadsAndWritesWithBearerToken() {
        val stored = AtomicReference("# IME\n- たぬき | TANUKI | 名詞\n")
        val seenAuth = AtomicReference<String?>(null)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/user_dictionary.md") { ex ->
            seenAuth.set(ex.requestHeaders.getFirst("Authorization"))
            when (ex.requestMethod) {
                "GET" -> {
                    val bytes = stored.get().toByteArray(Charsets.UTF_8)
                    ex.sendResponseHeaders(200, bytes.size.toLong())
                    ex.responseBody.use { it.write(bytes) }
                }
                "PUT" -> {
                    val body = ex.requestBody.bufferedReader(Charsets.UTF_8).readText()
                    stored.set(body)
                    ex.sendResponseHeaders(200, 0)
                    ex.responseBody.close()
                }
                else -> ex.sendResponseHeaders(405, -1)
            }
        }
        server.start()
        try {
            val url = "http://127.0.0.1:${server.address.port}/user_dictionary.md"
            val target = RemoteHttpsMarkdownSyncTarget(RemoteEndpointConfig(url, "secret-token"))
            val text = target.readText()
            assertTrue(text!!.contains("たぬき | TANUKI"))
            assertEquals("Bearer secret-token", seenAuth.get())

            val updated = "# IME\n- たぬき | TANUKI | 名詞\n- くーろん | cron | 名詞\n"
            target.writeText(updated)
            assertEquals(updated, stored.get())
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun gitHubContentsApiJsonDecodesBase64AndSendsShaOnPut() {
        val initialMd = "- たぬき | TANUKI | 名詞\n"
        val putJsonRef = AtomicReference<JSONObject?>(null)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/repos/u/r/contents/ime/dictionary.md") { ex ->
            when (ex.requestMethod) {
                "GET" -> {
                    val resp = JSONObject().apply {
                        put("sha", "abc123sha")
                        put("content", Base64.encodeToString(initialMd.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
                    }.toString().toByteArray(Charsets.UTF_8)
                    ex.sendResponseHeaders(200, resp.size.toLong())
                    ex.responseBody.use { it.write(resp) }
                }
                "PUT" -> {
                    val reqBody = ex.requestBody.bufferedReader(Charsets.UTF_8).readText()
                    putJsonRef.set(JSONObject(reqBody))
                    val resp = JSONObject().apply {
                        put("content", JSONObject().put("sha", "def456sha"))
                    }.toString().toByteArray(Charsets.UTF_8)
                    ex.sendResponseHeaders(200, resp.size.toLong())
                    ex.responseBody.use { it.write(resp) }
                }
                else -> ex.sendResponseHeaders(405, -1)
            }
        }
        server.start()
        try {
            val url = "http://127.0.0.1:${server.address.port}/repos/u/r/contents/ime/dictionary.md"
            val target = RemoteHttpsMarkdownSyncTarget(RemoteEndpointConfig(url, "ghp_test"))
            assertEquals(initialMd, target.readText())

            val nextMd = "- たぬき | TANUKI | 名詞\n- どっかー | Docker | 名詞\n"
            target.writeText(nextMd)
            val sent = putJsonRef.get()!!
            assertEquals("abc123sha", sent.getString("sha"))
            val decoded = String(Base64.decode(sent.getString("content"), Base64.DEFAULT), Charsets.UTF_8)
            assertEquals(nextMd, decoded)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun notFoundReturnsNull() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/missing") { ex ->
            ex.sendResponseHeaders(404, -1)
            ex.close()
        }
        server.start()
        try {
            val url = "http://127.0.0.1:${server.address.port}/missing"
            val target = RemoteHttpsMarkdownSyncTarget(RemoteEndpointConfig(url, null))
            assertNull(target.readText())
        } finally {
            server.stop(0)
        }
    }
}
