package io.routeready.data

enum class OnboardingResource(
    val key: String,
) {
    FLOW("flow"),
    CONFIG("config"),
    ;

    val assetPath: String
        get() = "$key.json"
}

fun interface OnboardingResourceLoading {
    suspend fun load(resource: OnboardingResource): String
}

data class BundledResourceError(
    val resource: OnboardingResource,
) : Exception("Missing bundled onboarding resource: ${resource.assetPath}")
