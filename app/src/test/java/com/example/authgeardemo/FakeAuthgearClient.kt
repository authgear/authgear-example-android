package com.example.authgeardemo

import com.oursky.authgear.SessionState

class FakeAuthgearClient(
    override var sessionState: SessionState = SessionState.NO_SESSION,
    private val email: String? = "user@example.com",
) : AuthgearClient {

    var configureCalled = false
    var loginCalled = false
    var logoutCalled = false
    var settingsOpened = false

    /** When set, the next suspend operation throws this. */
    var failWith: Throwable? = null

    override suspend fun configure() {
        failWith?.let { throw it }
        configureCalled = true
    }

    override suspend fun login(): String? {
        failWith?.let { throw it }
        loginCalled = true
        sessionState = SessionState.AUTHENTICATED
        return email
    }

    override suspend fun fetchEmail(): String? {
        failWith?.let { throw it }
        return email
    }

    override suspend fun logout() {
        failWith?.let { throw it }
        logoutCalled = true
        sessionState = SessionState.NO_SESSION
    }

    override fun openSettings() {
        failWith?.let { throw it }
        settingsOpened = true
    }
}
