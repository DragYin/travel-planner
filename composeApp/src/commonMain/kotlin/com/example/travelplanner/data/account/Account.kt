package com.example.travelplanner.data.account

enum class AccountAction { Login, Register, Recover, Reissue }

data class AccountIdentity(val accountId: String, val username: String)

sealed interface AccountResult {
    data class Success(val identity: AccountIdentity, val recoveryCode: String?) : AccountResult

    enum class Failure : AccountResult { Invalid, Unauthorized, Taken, Throttled, Offline, Unavailable }
}
