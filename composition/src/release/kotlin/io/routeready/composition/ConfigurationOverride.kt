package io.routeready.composition

import io.routeready.data.OnboardingResourceLoading

@Suppress("UNUSED_PARAMETER")
internal fun createPlatformResourceLoader(
    fallback: OnboardingResourceLoading,
    extras: Map<String, String>,
): OnboardingResourceLoading = fallback
