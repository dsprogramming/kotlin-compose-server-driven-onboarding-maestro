package io.routeready.composition

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class OnboardingHostViewModel(
    application: Application,
    extras: Map<String, String>,
) : AndroidViewModel(application) {
    val runtime = OnboardingRuntime(application, extras, viewModelScope)

    override fun onCleared() {
        runtime.stop()
    }

    companion object {
        fun factory(
            application: Application,
            extras: Map<String, String>,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    OnboardingHostViewModel(application, extras)
                }
            }
    }
}
