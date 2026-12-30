package com.vutheanh.baseandroid

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.vutheanh.baseandroid.core.network.SessionEvent
import com.vutheanh.baseandroid.core.network.SessionEvents
import com.vutheanh.baseandroid.presentation.navigation.AppNavHost
import com.vutheanh.baseandroid.presentation.splash.SplashViewModel
import com.vutheanh.baseandroid.presentation.theme.BaseTheme
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

// AppCompatActivity applies the per-app language on Android 12 and lower.
class MainActivity : AppCompatActivity() {
    private val sessionEvents: SessionEvents by inject()
    private val splashViewModel: SplashViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate. The system splash stays until startup work is done.
        installSplashScreen().setKeepOnScreenCondition { !splashViewModel.uiState.value.isReady }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        observeSession()
        setContent {
            val splash by splashViewModel.uiState.collectAsStateWithLifecycle()
            ReportDrawnWhen { splash.isReady }
            BaseTheme {
                Surface(modifier = Modifier.fillMaxSize().semantics {
                    if (splash.isReady) {
                        testTagsAsResourceId = true
                        testTag = "startup_shell"
                    }
                }) {
                    AppNavHost()
                }
            }
        }
    }

    private fun observeSession() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionEvents.events.collect { event ->
                    when (event) {
                        // Navigate to the sign-in route here once the product has one.
                        SessionEvent.Expired ->
                            Toast.makeText(this@MainActivity, R.string.session_expired, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
