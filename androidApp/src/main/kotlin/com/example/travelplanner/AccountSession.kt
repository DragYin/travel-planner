package com.example.travelplanner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplanner.data.account.AccountAction
import com.example.travelplanner.data.account.AccountIdentity
import com.example.travelplanner.data.account.AccountResult
import com.example.travelplanner.data.account.OrbitAccountClient
import kotlinx.coroutines.async

// Keep access and the one-time code in memory across rotations, never in saved state.
class AccountSession : ViewModel() {
    var identity by mutableStateOf<AccountIdentity?>(null)
        private set
    var pending by mutableStateOf<AccountResult.Success?>(null)
    var working by mutableStateOf(false)
        private set

    fun switchTo(account: AccountIdentity?) {
        pending = null
        identity = account
    }

    suspend fun authenticate(
        action: AccountAction,
        username: String,
        password: String,
        recoveryCode: String?,
    ): AccountResult {
        if (working || pending != null) return AccountResult.Failure.Unavailable
        working = true
        return viewModelScope.async {
            try {
                val result = OrbitAccountClient.authenticate(action, username, password, recoveryCode)
                if (result is AccountResult.Success && result.recoveryCode != null) pending = result
                result
            } finally {
                working = false
            }
        }.await()
    }
}
