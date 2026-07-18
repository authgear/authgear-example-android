package com.example.authgeardemo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.authgeardemo.MainViewModel
import com.example.authgeardemo.Phase
import com.example.authgeardemo.UiState
import com.example.authgeardemo.ui.theme.AuthgearDemoTheme

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MainScreenContent(
        state = state,
        onLogin = viewModel::login,
        onLogout = viewModel::logout,
        onOpenSettings = viewModel::openSettings,
        onErrorShown = viewModel::errorShown,
    )
}

@Composable
fun MainScreenContent(
    state: UiState,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onOpenSettings: () -> Unit,
    onErrorShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (state.phase) {
                Phase.Configuring -> {
                    CircularProgressIndicator()
                }

                Phase.LoggedOut -> {
                    Button(onClick = onLogin, enabled = !state.isBusy) {
                        Text("Login")
                    }
                }

                Phase.LoggedIn -> {
                    Text(
                        text = "Welcome, ${state.email ?: "user"}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedButton(
                        onClick = onOpenSettings,
                        enabled = !state.isBusy,
                        modifier = Modifier.padding(top = 24.dp),
                    ) {
                        Text("User Settings")
                    }
                    Button(
                        onClick = onLogout,
                        enabled = !state.isBusy,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text("Logout")
                    }
                }
            }

            if (state.isBusy) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLoggedOut() {
    AuthgearDemoTheme {
        MainScreenContent(UiState(phase = Phase.LoggedOut), {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLoggedIn() {
    AuthgearDemoTheme {
        MainScreenContent(
            UiState(phase = Phase.LoggedIn, email = "alice@example.com"),
            {}, {}, {}, {},
        )
    }
}
