# Type graph and ownership

This map identifies the module that owns each important type.
The types are introduced by the blocks named in `docs/PLAN.md`; this document records ownership before implementation.

## `:core:domain`

| Group | Types and responsibility |
|---|---|
| Options | `TransportMode`, `ServiceArea`, and `EquipmentItem` are closed domain values. |
| Equipment | `EquipmentConfiguration` validates requirement coverage and uniqueness; `EquipmentReadiness` proves every configured item is confirmed. |
| Availability | `WeeklyHoursBounds`, `WeeklyHours`, `WeeklyHoursParser`, and `WeeklyHoursError` validate configured input. |
| Capacity | `CapacityConfiguration`, `CapacityInput`, `DeliveryCapacity`, and `CalculateDeliveryCapacityUseCase` calculate the exact weekly-stops estimate. |
| Flow contract | `OnboardingStepID`, `OnboardingStep`, `SessionKey`, `StepOutput`, `FlowWarning`, `FlowValidationError`, `ValidatedFlow`, and `OnboardingFlowValidator` define and validate the flow. |
| Runtime state | `OnboardingSession` and `OnboardingFlow` own answers and cursor; rewind keeps answers and restart discards them. |
| Loading port | `OnboardingDefinition`, `OnboardingDefinitionProviding`, and `LoadOnboardingUseCase` expose a definition without transport details. |

## `:core:data`

| Group | Types and responsibility |
|---|---|
| Resource loading | `OnboardingResource`, `OnboardingResourceLoading`, `BundledOnboardingResourceLoader`, and the debug override loader read resource bytes. |
| Decoding and mapping | DTOs and mappers decode the version 1 documents, preserve number tokens, and translate wire identifiers into domain values. |
| Repository | `OnboardingDefinitionRepository` loads both sections, validates them, and returns one definition or one complete fallback. |
| Fallback | `BuiltInDefinition` is compiled data, never itself read from a resource. |

## `:core:navigation`

| Type | Responsibility |
|---|---|
| `NavigationRouter` | Replace, push, pop-to-index, and top-screen-index reporting seam. |
| `NavigationScreen` | Opaque screen handle carried by the stack. |
| Navigation 3 adapter | Implements the seam over the app-owned back stack without leaking Navigation 3 types into the feature. |

## `:core:designsystem`

| Type | Responsibility |
|---|---|
| `theme.RouteReadyTheme` | Provides the design tokens of the current appearance and maps them to Material 3 roles. |
| `theme.ColorTokens`, `theme.TypographyTokens` | The 24 colors in light and dark and the 16 text styles of design 5.0, set in Nunito. |
| `theme.Spacing`, `theme.Radius`, `theme.Size`, `theme.Motion` | Distances, corner radii, control sizes, and durations of design 5.0. |
| `artwork.Icon` | The 17 interface icons, tinted by the component that shows them. |
| `artwork.Illustration`, `artwork.IllustrationImage` | The 11 illustrations with their design sizes, and the decorative image that shows one. |
| `theme.TextSize` | Whether the text size is above the default or an accessibility size. |
| `component.PrimaryButton`, `component.SecondaryButton`, `component.BackButton` | The actions of a screen. |
| `component.SelectionCard` | One option of a single choice, or one item to confirm. |
| `component.FormField` | A labelled input with a placeholder and a validation message. |
| `component.InfoCard`, `component.HighlightCard`, `component.NoteText` | Surfaces for information, and the small print under them. |
| `component.FeatureRow`, `component.SummaryRow`, `component.IconTile`, `component.IconCircle` | The content of an `InfoCard`. |
| `component.SceneView`, `component.SceneBehindTitle`, `component.SceneSubject` | A decorative picture that fills any area, its low version behind a title, and what stands on its road. |
| `layout.ScreenGeometry`, `layout.EdgeInsets` | The window, the insets of each edge, and the fold. |
| `layout.ScreenLayout`, `layout.ContentColumn`, `layout.Arrangement`, `layout.TitleSize`, `layout.SceneMetrics` | One of four arrangements for a window, with its sizes and margins. |
| `RouteReadyTheme`, `Spacing` in the root package | The earlier Material theme and spacing, which the screens use until they move to design 5.0. |
| Shared controls | `PrimaryAction`, `SecondaryAction`, choice and checklist primitives, and a labeled field. |

## `:core:testtags`

| Type | Responsibility |
|---|---|
| `OnboardingTestTags` | String constants equal to the iOS accessibility identifiers, including the seven screen identifiers, action IDs, estimate ID, and option prefix. |
| `option(index)` | Builds the positional option identifier. |

## `:feature:onboarding`

| Group | Types and responsibility |
|---|---|
| View models | `ChoiceViewModel`, `EquipmentReadinessViewModel`, and `WeeklyHoursViewModel` own screen state and completion callbacks. |
| Views | Welcome, transport, equipment, service area, weekly hours, summary, loading, and completion screens own presentation copy and tags. |
| Shared layout | One scaffold owns scrollable content, footer reachability, and the screen test tag. |
| Design 5.0 layout | `ScreenPicture`, `ScreenDensity`, and `ScreenHeights` go into `ScreenPlan`; `OnboardingScaffold` in the `scaffold` package measures and draws it. The screens still use the scaffold above. |
| Presentation | Title mappings for options and equipment, counted nouns, and weekly-hours error copy. |
| Coordination | `OnboardingCoordinator` owns flow state, screen identities, navigation requests, completion, and Plan another week. |

## `:composition`

| Type | Responsibility |
|---|---|
| `OnboardingComposition` | Creates the concrete resource loader and loading use case. |
| Fixture reader | The debug source-set implementation decodes `routeready.flow` and `routeready.config`; release has no such reader. |
| `OnboardingRuntime` | Creates the router, screen factory, and coordinator and starts the loaded flow. |
| `OnboardingHostViewModel` | Thin lifecycle owner of the runtime; it survives configuration change and stops the runtime on clear. |
| `RouteReadyRoot` | Sets the root semantics for resource IDs and renders the current navigation stack. |

## `:app`

`MainActivity` contains lifecycle integration only.
It receives the assembled entry point from `:composition` and contains no feature types.

## Deliberately absent

- Hilt, KSP, or a service locator.
- An HTTP stack, remote configuration client, or retry policy.
- Room, DataStore, persistence, or state restoration across process death.
- An analytics pipeline or event bus.
- A generic reducer or effect framework.
- An `:appium-tests` module.
- A native end-to-end journey layer or a shared test-support module.
- Roborazzi or a screenshot baseline stack.
- `spec.lock`, `docs/behavior-coverage.json`, and parity artifacts until `routeready-spec` 1.0.0 is tagged.
