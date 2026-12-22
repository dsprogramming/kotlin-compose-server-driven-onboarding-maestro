package io.routeready.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.FormField
import io.routeready.designsystem.PrimaryAction
import io.routeready.designsystem.RouteReadyTheme
import io.routeready.designsystem.SecondaryAction
import io.routeready.designsystem.SelectionMark
import io.routeready.designsystem.Spacing
import io.routeready.domain.CapacityInput
import io.routeready.domain.DeliveryCapacity
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.testtags.OnboardingTestTags

@Composable
internal fun WelcomeScreen(onContinue: () -> Unit) {
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_WELCOME,
        title = "Plan your delivery week",
        subtitle = "Choose how and where you want to work. You can adjust the plan before finishing.",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
            Text("• A setup driven by a versioned configuration")
            Text("• No account or personal details required")
            Text("• A practical weekly capacity estimate")
        }
        PrimaryAction(
            title = "Build my plan",
            onClick = onContinue,
            modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
        )
    }
}

@Composable
internal fun TransportModeScreen(viewModel: ChoiceViewModel<TransportMode>) {
    ChoiceScreen(
        screenTag = OnboardingTestTags.SCREEN_TRANSPORT_MODE,
        title = "Choose your transport",
        subtitle = "Select the option you expect to use for most deliveries.",
        viewModel = viewModel,
        label = { it.title },
    )
}

@Composable
internal fun ServiceAreaScreen(viewModel: ChoiceViewModel<ServiceArea>) {
    ChoiceScreen(
        screenTag = OnboardingTestTags.SCREEN_SERVICE_AREA,
        title = "Choose a service area",
        subtitle = "Pick the environment where you would prefer to receive delivery offers.",
        viewModel = viewModel,
        label = { it.title },
    )
}

@Composable
private fun <T> ChoiceScreen(
    screenTag: String,
    title: String,
    subtitle: String,
    viewModel: ChoiceViewModel<T>,
    label: (T) -> String,
) {
    OnboardingScaffold(screenTag, title, subtitle) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
            viewModel.options.forEachIndexed { index, option ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .selectable(
                                selected = viewModel.selected == option,
                                role = Role.RadioButton,
                                onClick = { viewModel.select(option) },
                            ).testTag(OnboardingTestTags.option(index))
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label(option),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    SelectionMark(isSelected = viewModel.selected == option)
                }
            }
        }
        PrimaryAction(
            title = "Continue",
            enabled = viewModel.selected != null,
            onClick = viewModel::continueTapped,
            modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
        )
    }
}

@Composable
internal fun EquipmentReadinessScreen(
    viewModel: EquipmentReadinessViewModel,
    onChangeTransport: () -> Unit,
) {
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_EQUIPMENT_READINESS,
        title = "Check your equipment",
        subtitle = "Confirm the essentials for your ${viewModel.transportMode.title.lowercase()} setup.",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
            viewModel.requiredItems.forEachIndexed { index, item ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .toggleable(
                                value = viewModel.isConfirmed(item),
                                role = Role.Checkbox,
                                onValueChange = { viewModel.toggle(item) },
                            ).testTag(OnboardingTestTags.option(index))
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    SelectionMark(isSelected = viewModel.isConfirmed(item))
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
            PrimaryAction(
                title = "Continue",
                enabled = viewModel.isComplete,
                onClick = viewModel::continueTapped,
                modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
            )
            SecondaryAction(
                title = "Change transport",
                onClick = onChangeTransport,
                modifier = Modifier.testTag(OnboardingTestTags.SECONDARY_ACTION),
            )
        }
    }
}

@Composable
internal fun WeeklyHoursScreen(viewModel: WeeklyHoursViewModel) {
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_WEEKLY_HOURS,
        title = "Set your weekly availability",
        subtitle = "Use the time you expect to be actively accepting and completing deliveries.",
    ) {
        FormField(
            title = "Hours per week",
            placeholder = "For example, 20",
            value = viewModel.input,
            onValueChange = viewModel::inputChanged,
            keyboardType = KeyboardType.Decimal,
            errorText = viewModel.error?.userMessage,
        )
        PrimaryAction(
            title = "Continue",
            onClick = viewModel::continueTapped,
            modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
        )
    }
}

@Composable
internal fun CapacitySummaryScreen(
    input: CapacityInput,
    equipmentReadiness: EquipmentReadiness,
    estimate: DeliveryCapacity,
    onFinish: () -> Unit,
    onStartOver: () -> Unit,
) {
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_CAPACITY_SUMMARY,
        title = "Your delivery plan",
        subtitle = "A simple operating estimate based on the choices in this setup.",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.tight)) {
                Text(
                    text = "Estimated weekly capacity",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                )
                Text(
                    text = estimate.estimatedStops.counted("stop", "stops"),
                    modifier = Modifier.testTag(OnboardingTestTags.CAPACITY_ESTIMATE),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            HorizontalDivider()
            SummaryRow("Transport", input.transportMode.title)
            SummaryRow("Equipment", "${equipmentReadiness.confirmedItems.size.counted("item", "items")} ready")
            SummaryRow("Area", input.serviceArea.title)
            SummaryRow("Availability", "${input.weeklyHours.value.plainText()} hours / week")
            Text(
                text =
                    "This planning estimate is not a guarantee. Actual capacity varies with demand, distance, " +
                        "traffic, and pickup times.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
            PrimaryAction(
                title = "Finish setup",
                onClick = onFinish,
                modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
            )
            SecondaryAction(
                title = "Start over",
                onClick = onStartOver,
                modifier = Modifier.testTag(OnboardingTestTags.SECONDARY_ACTION),
            )
        }
    }
}

@Composable
internal fun SetupCompleteScreen(
    input: CapacityInput,
    estimate: DeliveryCapacity,
    onPlanAgain: () -> Unit,
) {
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_SETUP_COMPLETE,
        title = "You're ready to deliver",
        subtitle = "Your setup is complete. Use this plan as a starting point for the week ahead.",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
            Text("✓", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.tight)) {
                Text(
                    text = "Your weekly target",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                )
                Text(
                    text = estimate.estimatedStops.counted("stop", "stops"),
                    modifier = Modifier.testTag(OnboardingTestTags.CAPACITY_ESTIMATE),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text =
                        "${input.transportMode.title} · ${input.serviceArea.title} · " +
                            "${input.weeklyHours.value.plainText()} hours / week",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = "Nothing is stored on this device. Planning another week starts again with empty answers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            )
        }
        PrimaryAction(
            title = "Plan another week",
            onClick = onPlanAgain,
            modifier = Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION),
        )
    }
}

@Composable
internal fun OnboardingLoadingScreen() {
    RouteReadyTheme {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.element),
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Preparing your setup…",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
        )
        Text(text = value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun OnboardingScaffold(
    screenTag: String,
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    RouteReadyTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenEdge, vertical = Spacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(Spacing.section),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.element)) {
                Text(
                    text = title,
                    modifier = Modifier.testTag(screenTag),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    )
                }
            }
            content()
        }
    }
}
