package com.example.authgeardemo

import com.oursky.authgear.SessionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(client: AuthgearClient) =
        MainViewModel(client, ioDispatcher = dispatcher)

    @Test
    fun `configure with no session ends LoggedOut`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(sessionState = SessionState.NO_SESSION)
        val vm = newViewModel(client)

        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(Phase.LoggedOut, state.phase)
        assertNull(state.email)
        assertFalse(state.isBusy)
        assertTrue(client.configureCalled)
    }

    @Test
    fun `configure with existing session ends LoggedIn with email`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(
            sessionState = SessionState.AUTHENTICATED,
            email = "alice@example.com",
        )
        val vm = newViewModel(client)

        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(Phase.LoggedIn, state.phase)
        assertEquals("alice@example.com", state.email)
    }

    @Test
    fun `login success moves to LoggedIn`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(sessionState = SessionState.NO_SESSION)
        val vm = newViewModel(client)
        advanceUntilIdle()

        vm.login()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(Phase.LoggedIn, state.phase)
        assertEquals("user@example.com", state.email)
        assertFalse(state.isBusy)
        assertTrue(client.loginCalled)
    }

    @Test
    fun `login failure surfaces error and stays LoggedOut`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(sessionState = SessionState.NO_SESSION)
        val vm = newViewModel(client)
        advanceUntilIdle()

        client.failWith = RuntimeException("boom")
        vm.login()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(Phase.LoggedOut, state.phase)
        assertNotNull(state.errorMessage)
        assertFalse(state.isBusy)
    }

    @Test
    fun `logout returns to LoggedOut`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(
            sessionState = SessionState.AUTHENTICATED,
            email = "alice@example.com",
        )
        val vm = newViewModel(client)
        advanceUntilIdle()

        vm.logout()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(Phase.LoggedOut, state.phase)
        assertNull(state.email)
        assertTrue(client.logoutCalled)
    }

    @Test
    fun `errorShown clears the error message`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(sessionState = SessionState.NO_SESSION)
        val vm = newViewModel(client)
        advanceUntilIdle()
        client.failWith = RuntimeException("boom")
        vm.login()
        advanceUntilIdle()

        vm.errorShown()

        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun `openSettings failure surfaces error`() = runTest(dispatcher) {
        val client = FakeAuthgearClient(sessionState = SessionState.AUTHENTICATED)
        val vm = newViewModel(client)
        advanceUntilIdle()

        client.failWith = RuntimeException("no browser")
        vm.openSettings()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.errorMessage)
    }
}
