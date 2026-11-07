package com.example.madai

import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.testing.repository.TestUserDataRepository
import com.example.madai.core.testing.repository.defaultUserData
import com.example.madai.core.testing.util.MainDispatcherRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule

class MainActivityViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val userDataRepository = TestUserDataRepository()
    private lateinit var viewModel: MainActivityViewModel

    // Created after MainDispatcherRule has swapped Dispatchers.Main (viewModelScope captures it).
    @Before
    fun setUp() {
        viewModel = MainActivityViewModel(userDataRepository)
    }

    @Test
    fun `state is Loading until subscribed`() {
        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)
        assertTrue(viewModel.uiState.value.shouldKeepSplashScreen())
    }

    @Test
    fun `explicit theme overrides the system setting`() = runTest {
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        assertEquals(MainActivityUiState.Success(defaultUserData), viewModel.uiState.value)
        assertTrue(viewModel.uiState.value.shouldUseDarkTheme(isSystemDarkTheme = true))

        userDataRepository.setThemeConfig(ThemeConfig.LIGHT)
        assertFalse(viewModel.uiState.value.shouldUseDarkTheme(isSystemDarkTheme = true))
        assertFalse(viewModel.uiState.value.shouldKeepSplashScreen())
    }
}
