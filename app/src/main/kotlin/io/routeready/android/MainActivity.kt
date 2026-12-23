package io.routeready.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.routeready.composition.OnboardingHostViewModel
import io.routeready.composition.RouteReadyRoot

class MainActivity : ComponentActivity() {
    private val host: OnboardingHostViewModel by viewModels {
        OnboardingHostViewModel.factory(application, launchExtras())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RouteReadyRoot(host)
        }
    }

    private fun launchExtras(): Map<String, String> =
        intent.extras
            ?.keySet()
            ?.mapNotNull { key ->
                (intent.extras?.get(key) as? String)?.let { value -> key to value }
            }?.toMap()
            ?: emptyMap()
}
