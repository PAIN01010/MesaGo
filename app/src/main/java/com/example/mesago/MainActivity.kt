package com.example.mesago

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.data.repository.PreferencesRepository
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.navigation.AppNavigation
import com.example.mesago.ui.theme.MesaGoTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = null
            )
            val sessionReady by produceState(false) {
                userRepository.restoreSession()
                value = true
            }

            preferences?.let { settings ->
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !settings.modoOscuro
                        isAppearanceLightNavigationBars = !settings.modoOscuro
                    }
                }
                MesaGoTheme(darkTheme = settings.modoOscuro) {
                    if (sessionReady) AppNavigation(userRepository)
                }
            }
        }
    }
}