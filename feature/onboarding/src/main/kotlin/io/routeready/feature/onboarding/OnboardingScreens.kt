package io.routeready.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.component.FeatureRow
import io.routeready.designsystem.component.FormField
import io.routeready.designsystem.component.HighlightCard
import io.routeready.designsystem.component.IconTile
import io.routeready.designsystem.component.InfoCard
import io.routeready.designsystem.component.NoteText
import io.routeready.designsystem.component.PrimaryButton
import io.routeready.designsystem.component.SceneSubject
import io.routeready.designsystem.component.SecondaryButton
import io.routeready.designsystem.component.SelectionCard
import io.routeready.designsystem.component.SummaryRow
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize
import io.routeready.domain.CapacityInput
import io.routeready.domain.DeliveryCapacity
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.feature.onboarding.scaffold.ColumnPicture
import io.routeready.feature.onboarding.scaffold.OnboardingScaffold
import io.routeready.feature.onboarding.scaffold.Placement
import io.routeready.feature.onboarding.scaffold.ScreenDensity
import io.routeready.feature.onboarding.scaffold.ScreenPicture
import io.routeready.testtags.OnboardingTestTags

@Composable
internal fun WelcomeScreen(onContinue: () -> Unit) =
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_WELCOME,
        title = "Plan your delivery week",
        subtitle = "Choose how and where you want to work. You can adjust the plan before finishing.",
        picture =
            ScreenPicture(
                scene = SceneSubject.MovingParcel,
                inColumn = ColumnPicture.Drawn(Illustration.WELCOME, Placement.UNDER_STATUS_BAR),
            ),
        density = ScreenDensity.COMPACT,
        buttons = { PrimaryAction("Build my plan", onContinue) },
    ) {
        InfoCard {
            FeatureRow("A setup driven by a versioned configuration", Icon.SLIDERS)
            FeatureRow("No account or personal details required", Icon.PRIVACY)
            FeatureRow("A practical weekly capacity estimate", Icon.MAP)
        }
    }

@Composable
internal fun TransportModeScreen(
    viewModel: ChoiceViewModel<TransportMode>,
    onBack: (() -> Unit)? = null,
) = ChoiceScreen(
    screenTag = OnboardingTestTags.SCREEN_TRANSPORT_MODE,
    title = "Choose your transport",
    subtitle = "Select the option you expect to use for most deliveries.",
    picture =
        ScreenPicture(
            scene = viewModel.selected?.scene ?: SceneSubject.Parcel(emptyList()),
            inColumn = ColumnPicture.SceneBehindTitle,
        ),
    viewModel = viewModel,
    label = { it.title },
    icon = { it.icon },
    onBack = onBack,
)

@Composable
internal fun ServiceAreaScreen(
    viewModel: ChoiceViewModel<ServiceArea>,
    onBack: (() -> Unit)? = null,
) = ChoiceScreen(
    screenTag = OnboardingTestTags.SCREEN_SERVICE_AREA,
    title = "Choose a service area",
    subtitle = "Pick the environment where you would prefer to receive delivery offers.",
    picture =
        ScreenPicture(
            scene = SceneSubject.Town,
            inColumn = ColumnPicture.Drawn(Illustration.SERVICE_AREA, Placement.ABOVE_BUTTONS),
        ),
    viewModel = viewModel,
    label = { it.title },
    icon = { it.icon },
    onBack = onBack,
)

@Composable
private fun <T> ChoiceScreen(
    screenTag: String,
    title: String,
    subtitle: String,
    picture: ScreenPicture,
    viewModel: ChoiceViewModel<T>,
    label: (T) -> String,
    icon: (T) -> Icon,
    onBack: (() -> Unit)?,
) = OnboardingScaffold(
    screenTag = screenTag,
    title = title,
    subtitle = subtitle,
    picture = picture,
    onBack = onBack,
    buttons = { PrimaryAction("Continue", viewModel::continueTapped, enabled = viewModel.selected != null) },
) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards)) {
        viewModel.options.forEachIndexed { index, option ->
            SelectionCard(
                title = label(option),
                icon = icon(option),
                selected = viewModel.selected == option,
                onClick = { viewModel.select(option) },
                modifier = Modifier.testTag(OnboardingTestTags.option(index)),
            )
        }
    }
}

@Composable
internal fun EquipmentReadinessScreen(
    viewModel: EquipmentReadinessViewModel,
    onBack: (() -> Unit)? = null,
    onChangeTransport: () -> Unit,
) = OnboardingScaffold(
    screenTag = OnboardingTestTags.SCREEN_EQUIPMENT_READINESS,
    title = "Check your equipment",
    subtitle = "Confirm the essentials for your ${viewModel.transportMode.title.lowercase()} setup.",
    picture =
        ScreenPicture(
            scene = SceneSubject.Parcel(viewModel.requiredItems.map { it.icon }),
            inColumn = ColumnPicture.SceneBehindTitle,
        ),
    onBack = onBack,
    buttons = {
        PrimaryAction("Continue", viewModel::continueTapped, enabled = viewModel.isComplete)
        SecondaryAction("Change transport", onChangeTransport)
    },
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards)) {
        viewModel.requiredItems.forEachIndexed { index, item ->
            SelectionCard(
                title = item.title,
                icon = item.icon,
                checked = viewModel.isConfirmed(item),
                onCheckedChange = { viewModel.toggle(item) },
                modifier = Modifier.testTag(OnboardingTestTags.option(index)),
            )
        }
    }
}

@Composable
internal fun WeeklyHoursScreen(
    viewModel: WeeklyHoursViewModel,
    onBack: (() -> Unit)? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val isFieldFocused by interactions.collectIsFocusedAsState()
    OnboardingScaffold(
        screenTag = OnboardingTestTags.SCREEN_WEEKLY_HOURS,
        title = "Set your weekly availability",
        subtitle = "Use the time you expect to be actively accepting and completing deliveries.",
        picture =
            ScreenPicture(
                scene = SceneSubject.Clock,
                inColumn =
                    if (isFieldFocused) {
                        ColumnPicture.None
                    } else {
                        ColumnPicture.Drawn(Illustration.AVAILABILITY, Placement.IN_FREE_SPACE)
                    },
            ),
        onBack = onBack,
        keepsContentEndVisible = isFieldFocused,
        buttons = { PrimaryAction("Continue", viewModel::continueTapped) },
    ) {
        FormField(
            title = "Hours per week",
            icon = Icon.CLOCK,
            placeholder = "For example, 20",
            value = viewModel.input,
            onValueChange = viewModel::inputChanged,
            keyboardType = KeyboardType.Decimal,
            errorText = viewModel.error?.userMessage,
            interactionSource = interactions,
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
    onBack: (() -> Unit)? = null,
) = OnboardingScaffold(
    screenTag = OnboardingTestTags.SCREEN_CAPACITY_SUMMARY,
    title = "Your delivery plan",
    subtitle = "A simple operating estimate based on the choices in this setup.",
    picture = ScreenPicture(SceneSubject.Parcel(emptyList())),
    density = ScreenDensity.TIGHT,
    onBack = onBack,
    buttons = {
        PrimaryAction("Finish setup", onFinish)
        SecondaryAction("Start over", onStartOver)
    },
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.betweenSections)) {
        HighlightCard("Estimated weekly capacity", Illustration.PARCEL) { CapacityEstimate(estimate) }
        InfoCard {
            SummaryRow("Transport", input.transportMode.title, input.transportMode.icon)
            SummaryRow("Equipment", "${equipmentReadiness.confirmedItems.size.counted("item", "items")} ready", Icon.BAG)
            SummaryRow("Area", input.serviceArea.title, input.serviceArea.icon)
            SummaryRow("Availability", input.weeklyHours.summary, Icon.CLOCK, showsDivider = false)
        }
        NoteText(
            "This planning estimate is not a guarantee. Actual capacity varies with demand, distance, " +
                "traffic, and pickup times.",
        )
    }
}

/** The end of the setup. It replaces every step, so it has no Back control. */
@Composable
internal fun SetupCompleteScreen(
    input: CapacityInput,
    estimate: DeliveryCapacity,
    onPlanAgain: () -> Unit,
) = OnboardingScaffold(
    screenTag = OnboardingTestTags.SCREEN_SETUP_COMPLETE,
    title = "You're ready to deliver",
    subtitle = "Your setup is complete. Use this plan as a starting point for the week ahead.",
    picture =
        ScreenPicture(
            scene = SceneSubject.Ready,
            inColumn = ColumnPicture.Drawn(Illustration.READY, Placement.ABOVE_TITLE),
        ),
    density = ScreenDensity.COMPACT,
    buttons = { PrimaryAction("Plan another week", onPlanAgain) },
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.betweenSections)) {
        InfoCard(sidePadding = Spacing.noteInset) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.cardRowsVertical),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val typography = RouteReadyTheme.typography
                Text("Your weekly target", color = RouteReadyTheme.colors.textSecondary, style = typography.cardCaption)
                CapacityEstimate(estimate)
                AcceptedChoices(input, Modifier.padding(top = Spacing.cardRowsVertical))
            }
        }
        NoteText("Nothing is stored on this device. Planning another week starts again with empty answers.")
    }
}

/** Three tiles side by side, or one under another when the text is too large for a third of the card. */
@Composable
private fun AcceptedChoices(
    input: CapacityInput,
    modifier: Modifier = Modifier,
) {
    val tiles =
        listOf(
            input.transportMode.title to input.transportMode.icon,
            input.serviceArea.title to input.serviceArea.icon,
            input.weeklyHours.summary to Icon.CLOCK,
        )
    if (TextSize.current.isAccessibilitySize) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.betweenSections)) {
            tiles.forEach { (title, icon) -> IconTile(title, icon) }
        }
    } else {
        Row(modifier) {
            tiles.forEach { (title, icon) -> IconTile(title, icon, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun CapacityEstimate(estimate: DeliveryCapacity) =
    Text(
        text = estimate.estimatedStops.counted("stop", "stops"),
        modifier = Modifier.testTag(OnboardingTestTags.CAPACITY_ESTIMATE),
        style = RouteReadyTheme.typography.bigNumber,
    )

@Composable
private fun PrimaryAction(
    title: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) = PrimaryButton(title, onClick, Modifier.testTag(OnboardingTestTags.PRIMARY_ACTION), enabled)

@Composable
private fun SecondaryAction(
    title: String,
    onClick: () -> Unit,
) = SecondaryButton(title, onClick, Modifier.testTag(OnboardingTestTags.SECONDARY_ACTION))

@Composable
internal fun OnboardingLoadingScreen() =
    RouteReadyTheme {
        val colors = RouteReadyTheme.colors
        Column(
            modifier = Modifier.fillMaxSize().background(colors.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.betweenSections, Alignment.CenterVertically),
        ) {
            CircularProgressIndicator(color = colors.accent)
            Text("Preparing your setup…", color = colors.textSecondary, style = RouteReadyTheme.typography.description)
        }
    }
