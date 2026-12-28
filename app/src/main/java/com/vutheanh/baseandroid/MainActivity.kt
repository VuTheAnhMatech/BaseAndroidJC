package com.vutheanh.baseandroid

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vutheanh.baseandroid.core.network.SessionEvent
import com.vutheanh.baseandroid.core.network.SessionEvents
import com.vutheanh.baseandroid.presentation.home.HomeScreen
import com.vutheanh.baseandroid.presentation.home.HomeViewModel
import com.vutheanh.baseandroid.presentation.theme.BaseTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var sessionEvents: SessionEvents

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        observeSession()
        setContent {
            BaseTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(viewModel = hiltViewModel<HomeViewModel>())
                        }
                    }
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
