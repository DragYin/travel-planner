package com.example.travelplanner

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.example.travelplanner.data.account.AccountIdentity
import java.io.File
import java.io.FileNotFoundException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Keep the bearer credential out of generated toString(), saved state and the Room database.
internal class LocalSession(val identity: AccountIdentity, val token: String)

internal class SessionVault(private val context: Context) {
    private val file by lazy { AtomicFile(File(context.noBackupFilesDir, "orbit-session.v1")) }

    fun read(): LocalSession? {
        return try {
            decrypt()
        } catch (_: FileNotFoundException) {
            null
        } catch (_: Exception) {
            // A missing key or damaged record must never select an account by ID alone.
            clear()
            null
        }
    }

    /** For background work. Never clears the record, because the app may be saving a new session. */
    fun signedInAccount(): AccountIdentity? = try {
        decrypt().identity
    } catch (_: Exception) {
        null
    }

    private fun decrypt(): LocalSession {
        val stored = file.readFully()
        require(stored.size > IvSize + 16)
        val key = keyStore().getKey(Alias, null) as SecretKey
        val cipher = Cipher.getInstance(Algorithm)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, stored, 0, IvSize))
        val plain = cipher.doFinal(stored, IvSize, stored.size - IvSize)
        try {
            val fields = plain.decodeToString().split('\n')
            require(fields.size == 3 && fields[0].matches(Regex("[a-f0-9]{32}")) &&
                fields[1].matches(Regex("[a-z0-9_]{3,30}")) && fields[2].matches(Regex("[a-f0-9]{64}")))
            return LocalSession(AccountIdentity(fields[0], fields[1]), fields[2])
        } finally {
            plain.fill(0)
        }
    }

    fun save(session: LocalSession) {
        val plain = "${session.identity.accountId}\n${session.identity.username}\n${session.token}".encodeToByteArray()
        try {
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, Provider)
            generator.init(
                KeyGenParameterSpec.Builder(Alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(256)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build(),
            )
            val cipher = Cipher.getInstance(Algorithm)
            cipher.init(Cipher.ENCRYPT_MODE, generator.generateKey())
            val iv = cipher.iv
            require(iv.size == IvSize)
            val encrypted = cipher.doFinal(plain)
            val output = file.startWrite()
            try {
                output.write(iv)
                output.write(encrypted)
                file.finishWrite(output)
            } catch (failure: Exception) {
                file.failWrite(output)
                throw failure
            }
        } catch (_: Exception) {
            // Allow the current session in memory. Never fall back to plaintext storage.
            clear()
        } finally {
            plain.fill(0)
        }
    }

    fun clear() {
        file.delete()
        try {
            keyStore().deleteEntry(Alias)
        } catch (_: Exception) {
            // The local record has already been removed.
        }
    }

    private fun keyStore() = KeyStore.getInstance(Provider).apply { load(null) }

    private companion object {
        const val Provider = "AndroidKeyStore"
        const val Alias = "orbit.session.v1"
        const val Algorithm = "AES/GCM/NoPadding"
        const val IvSize = 12
    }
}
