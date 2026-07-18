package com.example.authgeardemo

import com.oursky.authgear.AuthenticateOptions
import com.oursky.authgear.Authgear
import com.oursky.authgear.Page
import com.oursky.authgear.SessionState
import com.oursky.authgear.authenticate
import com.oursky.authgear.configure
import com.oursky.authgear.fetchUserInfo
import com.oursky.authgear.logout

/**
 * Thin seam over the Authgear SDK so the ViewModel can be unit-tested with a fake.
 * Returns the user's email (String?) rather than the SDK UserInfo type to keep
 * tests free of Android/SDK object construction.
 */
interface AuthgearClient {
    val sessionState: SessionState
    suspend fun configure()
    suspend fun login(): String?
    suspend fun fetchEmail(): String?
    suspend fun logout()
    fun openSettings()
}

class RealAuthgearClient(
    private val authgear: Authgear,
    private val redirectUri: String,
) : AuthgearClient {

    override val sessionState: SessionState
        get() = authgear.sessionState

    override suspend fun configure() {
        authgear.configure()
    }

    override suspend fun login(): String? {
        val userInfo = authgear.authenticate(AuthenticateOptions(redirectUri))
        return userInfo.email
    }

    override suspend fun fetchEmail(): String? {
        return authgear.fetchUserInfo().email
    }

    override suspend fun logout() {
        authgear.logout()
    }

    override fun openSettings() {
        authgear.open(Page.SETTINGS)
    }
}
