package io.routeready.composition

import io.routeready.data.OnboardingResource
import io.routeready.data.OnboardingResourceLoading
import java.util.Base64

internal const val FLOW_OVERRIDE_EXTRA = "routeready.flow"
internal const val CONFIG_OVERRIDE_EXTRA = "routeready.config"

internal fun createPlatformResourceLoader(
    fallback: OnboardingResourceLoading,
    extras: Map<String, String>,
): OnboardingResourceLoading = IntentExtrasResourceLoader(fallback, extras)

internal class IntentExtrasResourceLoader(
    private val fallback: OnboardingResourceLoading,
    private val extras: Map<String, String>,
) : OnboardingResourceLoading {
    override suspend fun load(resource: OnboardingResource): String {
        val key =
            when (resource) {
                OnboardingResource.FLOW -> FLOW_OVERRIDE_EXTRA
                OnboardingResource.CONFIG -> CONFIG_OVERRIDE_EXTRA
            }
        val encoded = extras[key] ?: return fallback.load(resource)
        return String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
    }
}
