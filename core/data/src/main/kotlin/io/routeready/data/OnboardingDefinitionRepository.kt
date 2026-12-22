package io.routeready.data

import io.routeready.domain.OnboardingDefinition
import io.routeready.domain.OnboardingDefinitionProviding
import io.routeready.domain.OnboardingFlowValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class OnboardingDefinitionRepository(
    private val source: OnboardingResourceLoading,
) : OnboardingDefinitionProviding {
    override suspend fun definition(): OnboardingDefinition =
        try {
            coroutineScope {
                val flowText = async { source.load(OnboardingResource.FLOW) }
                val configText = async { source.load(OnboardingResource.CONFIG) }
                val flowDto = JsonDocuments.decodeFlow(flowText.await())
                val configDto = JsonDocuments.decodeConfig(configText.await())
                val mapped = FlowMapper().map(flowDto)
                val flow =
                    OnboardingFlowValidator()
                        .validate(mapped.steps)
                        .prependingWarnings(mapped.warnings)
                OnboardingDefinition(flow = flow, config = ConfigMapper().map(configDto))
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            BuiltInDefinition.value
        }
}
