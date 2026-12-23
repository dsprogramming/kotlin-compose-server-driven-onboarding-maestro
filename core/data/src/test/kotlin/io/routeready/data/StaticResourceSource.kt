package io.routeready.data

import java.io.File

internal class StaticResourceSource(
    private val flow: String? = null,
    private val config: String? = null,
    private val fallback: OnboardingResourceLoading = BundledTestSource(),
) : OnboardingResourceLoading {
    override suspend fun load(resource: OnboardingResource): String =
        when (resource) {
            OnboardingResource.FLOW -> flow ?: fallback.load(resource)
            OnboardingResource.CONFIG -> config ?: fallback.load(resource)
        }
}

internal class BundledTestSource : OnboardingResourceLoading {
    override suspend fun load(resource: OnboardingResource): String = File("src/main/assets/${resource.assetPath}").readText()
}

internal fun fixture(name: String): String = File("src/test/resources/fixtures/$name").readText()
