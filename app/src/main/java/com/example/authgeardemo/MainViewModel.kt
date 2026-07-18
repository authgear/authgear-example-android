package com.example.authgeardemo

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.oursky.authgear.SessionState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(
    private val client: AuthgearClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState(phase = Phase.Configuring))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        configure()
    }

    private fun configure() {
        _uiState.update { it.copy(phase = Phase.Configuring, isBusy = false, errorMessage = null) }
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) { client.configure() }
                resolveSession()
            } catch (t: Throwable) {
                Log.e(TAG, "configure failed", t)
                _uiState.update {
                    it.copy(phase = Phase.LoggedOut, errorMessage = t.message ?: "Configuration failed")
                }
            }
        }
    }

    private suspend fun resolveSession() {
        if (client.sessionState == SessionState.AUTHENTICATED) {
            val email = withContext(ioDispatcher) { client.fetchEmail() }
            _uiState.update { it.copy(phase = Phase.LoggedIn, email = email, isBusy = false) }
        } else {
            _uiState.update { it.copy(phase = Phase.LoggedOut, email = null, isBusy = false) }
        }
    }

    fun login() {
        _uiState.update { it.copy(isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val email = withContext(ioDispatcher) { client.login() }
                _uiState.update { it.copy(phase = Phase.LoggedIn, email = email, isBusy = false) }
            } catch (t: Throwable) {
                Log.e(TAG, "login failed", t)
                _uiState.update { it.copy(isBusy = false, errorMessage = t.message ?: "Login failed") }
            }
        }
    }

    fun logout() {
        _uiState.update { it.copy(isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) { client.logout() }
                _uiState.update {
                    it.copy(phase = Phase.LoggedOut, email = null, isBusy = false)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "logout failed", t)
                _uiState.update { it.copy(isBusy = false, errorMessage = t.message ?: "Logout failed") }
            }
        }
    }

    fun openSettings() {
        try {
            client.openSettings()
        } catch (t: Throwable) {
            Log.e(TAG, "openSettings failed", t)
            _uiState.update { it.copy(errorMessage = t.message ?: "Could not open settings") }
        }
    }

    fun errorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        private const val TAG = "AuthgearDemo"

        fun factory(app: DemoApplication) = viewModelFactory {
            initializer {
                MainViewModel(
                    RealAuthgearClient(app.authgear, Constants.AUTHGEAR_REDIRECT_URI)
                )
            }
        }
    }
}
