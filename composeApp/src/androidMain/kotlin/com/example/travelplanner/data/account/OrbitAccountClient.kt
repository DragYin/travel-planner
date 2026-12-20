package com.example.travelplanner.data.account

import com.example.travelplanner.data.account.AccountResult.Failure
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

object OrbitAccountClient {
    private const val Service = "https://100.86.99.116:18443"
    private val usernamePattern = Regex("[a-z0-9_]{3,30}")
    private val accountIdPattern = Regex("[a-f0-9]{32}")
    private val codePattern = Regex("[A-F0-9]{8}(-[A-F0-9]{8}){3}")

    suspend fun authenticate(
        action: AccountAction,
        username: String,
        password: String,
        recoveryCode: String?,
    ): AccountResult = withContext(Dispatchers.IO) {
        val name = username.trim().lowercase()
        if (!usernamePattern.matches(name) || password.codePointCount(0, password.length) !in 10..128) {
            return@withContext Failure.Invalid
        }
        val endpoint = when (action) {
            AccountAction.Login -> "login"
            AccountAction.Register -> "register"
            AccountAction.Recover -> "recover"
            AccountAction.Reissue -> "reissue"
        }
        val payload = JSONObject().put("username", name).put("password", password)
        if (action == AccountAction.Recover) {
            if (recoveryCode.isNullOrBlank()) return@withContext Failure.Invalid
            payload.put("recoveryCode", recoveryCode)
        }
        val bytes = payload.toString().toByteArray(Charsets.UTF_8)
        try {
            val connection = URI.create("$Service/$endpoint").toURL().openConnection() as HttpsURLConnection
            try {
                connection.connectTimeout = 6_000
                connection.readTimeout = 10_000
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.setFixedLengthStreamingMode(bytes.size)
                ensureActive()
                connection.outputStream.use { it.write(bytes) }
                val status = connection.responseCode
                ensureActive()
                when (status) {
                    200 -> readIdentity(connection, name, action)
                    400 -> Failure.Invalid
                    401 -> Failure.Unauthorized
                    409 -> Failure.Taken
                    429 -> Failure.Throttled
                    else -> Failure.Unavailable
                }
            } finally {
                connection.disconnect()
            }
        } catch (_: SSLException) {
            Failure.Unavailable
        } catch (_: IOException) {
            Failure.Offline
        } catch (_: JSONException) {
            Failure.Unavailable
        } finally {
            bytes.fill(0)
        }
    }

    private fun readIdentity(connection: HttpsURLConnection, name: String, action: AccountAction): AccountResult {
        val body = ByteArray(1024)
        var size = 0
        connection.inputStream.use { input ->
            while (size < body.size) {
                val count = input.read(body, size, body.size - size)
                if (count < 0) break
                size += count
            }
        }
        if (size == body.size) return Failure.Unavailable
        val response = JSONObject(String(body, 0, size, Charsets.UTF_8))
        val id = response.opt("accountId") as? String ?: return Failure.Unavailable
        if (!accountIdPattern.matches(id) || response.opt("username") != name) return Failure.Unavailable
        val code = if (action == AccountAction.Login) null else {
            val value = response.opt("recoveryCode") as? String ?: return Failure.Unavailable
            if (!codePattern.matches(value)) return Failure.Unavailable
            value
        }
        return AccountResult.Success(AccountIdentity(id, name), code)
    }
}
