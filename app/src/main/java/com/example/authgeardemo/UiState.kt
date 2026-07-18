package com.example.authgeardemo

enum class Phase { Configuring, LoggedOut, LoggedIn }

data class UiState(
    val phase: Phase = Phase.Configuring,
    val email: String? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
)
