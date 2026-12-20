package com.example.travelplanner.data.account

import com.example.travelplanner.data.account.AccountResult.Failure
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

class SyncHttpException(val status: Int) : IOException("HTTP $status")

object OrbitAccountClient {
    private const val Service = "https://100.86.99.116:18443"
    private const val MaxRequestBytes = 2 * 1024 * 1024
    private const val MaxResponseBytes = 3 * 1024 * 1024
    private val usernamePattern = Regex("[a-z0-9_]{3,30}")
    private val accountIdPattern = Regex("[a-f0-9]{32}")
    private val codePattern = Regex("[A-F0-9]{8}(-[A-F0-9]{8}){3}")
    private val tokenPattern = Regex("[a-f0-9]{64}")

    suspend fun authenticate(
        action: AccountAction,
        username: String,
        password: String,
        recoveryCode: String?,
        onSession: (AccountIdentity, String) -> Unit = { _, _ -> },
    ): AccountResult {
        val name = username.trim().lowercase()
        if (!usernamePattern.matches(name) || password.codePointCount(0, password.length) !in 10..128) {
            return Failure.Invalid
        }
        val endpoint = when (action) {
            AccountAction.Login -> "login"
            AccountAction.Register -> "register"
            AccountAction.Recover -> "recover"
            AccountAction.Reissue -> "reissue"
        }
        val payload = JSONObject().put("username", name).put("password", password)
        if (action == AccountAction.Recover) {
            if (recoveryCode.isNullOrBlank()) return Failure.Invalid
            payload.put("recoveryCode", recoveryCode)
        }
        val response = try {
            JSONObject(post(endpoint, payload.toString(), token = null))
        } catch (error: SyncHttpException) {
            return when (error.status) {
                400 -> Failure.Invalid
                401 -> Failure.Unauthorized
                409 -> Failure.Taken
                429 -> Failure.Throttled
                else -> Failure.Unavailable
            }
        } catch (_: SSLException) {
            return Failure.Unavailable
        } catch (_: IOException) {
            return Failure.Offline
        } catch (_: JSONException) {
            return Failure.Unavailable
        }

        val id = response.opt("accountId") as? String ?: return Failure.Unavailable
        if (!accountIdPattern.matches(id) || response.opt("username") != name) return Failure.Unavailable
        val code = if (action == AccountAction.Login) null else {
            val value = response.opt("recoveryCode") as? String ?: return Failure.Unavailable
            if (!codePattern.matches(value)) return Failure.Unavailable
            value
        }
        val identity = AccountIdentity(id, name)
        if (action != AccountAction.Reissue) {
            val token = response.opt("token") as? String ?: return Failure.Unavailable
            if (!tokenPattern.matches(token)) return Failure.Unavailable
            onSession(identity, token)
        }
        return AccountResult.Success(identity, code)
    }

    suspend fun sync(token: String, body: String): String = post("sync", body, token)

    suspend fun logout(token: String) {
        post("logout", "{}", token)
    }

    private suspend fun post(endpoint: String, body: String, token: String?): String = withContext(Dispatchers.IO) {
        if (token != null && !tokenPattern.matches(token)) throw SyncHttpException(401)
        val bytes = body.toByteArray(Charsets.UTF_8)
        val connection = URI.create("$Service/$endpoint").toURL().openConnection() as HttpsURLConnection
        try {
            if (bytes.size > MaxRequestBytes) throw SyncHttpException(413)
            connection.connectTimeout = 6_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setFixedLengthStreamingMode(bytes.size)
            ensureActive()
            connection.outputStream.use {
                ensureActive()
                it.write(bytes)
            }
            ensureActive()
            val status = connection.responseCode
            ensureActive()
            if (status != 200) throw SyncHttpException(status)

            val limit = if (endpoint == "sync") MaxResponseBytes else 1024
            val response = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (response.size() + count > limit) throw SyncHttpException(413)
                    response.write(buffer, 0, count)
                }
            }
            response.toString("UTF-8")
        } finally {
            bytes.fill(0)
            connection.disconnect()
        }
    }
}
