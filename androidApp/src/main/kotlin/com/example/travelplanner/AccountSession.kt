package com.example.travelplanner

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplanner.data.account.AccountAction
import com.example.travelplanner.data.account.AccountIdentity
import com.example.travelplanner.data.account.AccountResult
import com.example.travelplanner.data.account.OrbitAccountClient
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AccountSession(application: Application) : AndroidViewModel(application) {
    private val vault = SessionVault(application)
    private var active by mutableStateOf<LocalSession?>(null)
    private var awaitingAcknowledgment: LocalSession? = null
    private var signingOut = false

    val identity: AccountIdentity? get() = active?.identity
    val token: String? get() = active?.token
    var expired by mutableStateOf(false)
        private set
    var restoring by mutableStateOf(true)
        private set
    var pending by mutableStateOf<AccountResult.Success?>(null)
    var working by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            active = withContext(Dispatchers.IO) { vault.read() }
            restoring = false
        }
    }

    fun switchTo(account: AccountIdentity?) {
        if (account == null) {
            signOut(revoke = true)
            return
        }
        // Registration and password reset activate only after the recovery code dialog.
        val issued = awaitingAcknowledgment?.takeIf { it.identity == account } ?: return
        awaitingAcknowledgment = null
        pending = null
        working = true
        viewModelScope.launch {
            try {
                activate(issued)
            } finally {
                working = false
            }
        }
    }

    fun invalidate(token: String) {
        // A delayed 401 from a previous account cannot sign out a newer session.
        if (active?.token == token && !signingOut) {
            expired = true
            signOut(revoke = false)
        }
    }

    private fun signOut(revoke: Boolean) {
        val session = active ?: return
        if (signingOut) return
        signingOut = true
        viewModelScope.launch {
            withContext(Dispatchers.IO + NonCancellable) { vault.clear() }
            active = null
            pending = null
            awaitingAcknowledgment = null
            signingOut = false
            if (revoke) {
                try {
                    OrbitAccountClient.logout(session.token)
                } catch (_: IOException) {
                    // Sign-out is local even when the server cannot be reached.
                }
            }
        }
    }

    private suspend fun activate(session: LocalSession) {
        withContext(Dispatchers.IO) { vault.save(session) }
        expired = false
        active = session
    }

    suspend fun authenticate(
        action: AccountAction,
        username: String,
        password: String,
        recoveryCode: String?,
    ): AccountResult {
        if (working || restoring || signingOut || pending != null) return AccountResult.Failure.Unavailable
        val owner = active
        if ((action == AccountAction.Reissue) != (owner != null)) return AccountResult.Failure.Invalid
        working = true
        return viewModelScope.async {
            try {
                var issued: LocalSession? = null
                val result = OrbitAccountClient.authenticate(action, username, password, recoveryCode) { account, token ->
                    issued = LocalSession(account, token)
                }
                if (result is AccountResult.Success) {
                    if (signingOut || active !== owner || (owner != null && owner.identity != result.identity)) {
                        return@async AccountResult.Failure.Unavailable
                    }
                    if (action == AccountAction.Login) {
                        activate(issued ?: return@async AccountResult.Failure.Unavailable)
                    } else {
                        awaitingAcknowledgment = issued
                        pending = result
                    }
                }
                result
            } finally {
                working = false
            }
        }.await()
    }
}
