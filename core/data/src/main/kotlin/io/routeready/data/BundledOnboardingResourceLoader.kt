package io.routeready.data

import android.content.Context
import java.io.IOException

class BundledOnboardingResourceLoader(
    context: Context,
) : OnboardingResourceLoading {
    private val assets = context.applicationContext.assets

    override suspend fun load(resource: OnboardingResource): String =
        try {
            assets.open(resource.assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: IOException) {
            throw BundledResourceError(resource)
        }
}
