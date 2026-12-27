# Configuration

## Shared contract

The app loads two bundled JSON documents at contract version 1.
They are the iOS `flow.json` and `config.json` resources, copied byte for byte.
The version field inside each document is the schema version, separate from a product or specification version.
[`server-driven-app-contracts`](https://github.com/dsprogramming/server-driven-app-contracts) has version 2 of the flow, and it becomes the shared source with checksums when this app moves to that version.

## Flow resource

`flow.json` declares a version and an ordered list of steps.
The supported step types are `welcome`, `transport_mode`, `equipment_readiness`, `service_area`, `weekly_hours`, and `capacity_summary`.
Only transport mode and service area carry options.
Unknown transport and service-area identifiers are ignored and duplicates are removed.
A selection step left without a recognised option is dropped and reported as a warning.
A validated flow contains one instance of every kind, unique step IDs, Welcome first, summary last, equipment after transport, and all summary prerequisites.
The default order is welcome, transport, equipment, area, availability, plan.

## Product configuration

`config.json` declares weekly-hour bounds, transport-specific equipment requirements, and capacity coefficients.
All bounds and coefficients are positive decimals.
Every transport and service area must have an entry in the relevant coefficient map.
Every transport must have a non-empty list of unique equipment items.
An unknown equipment identifier is a mapping failure rather than an ignored option.
Two wire identifiers that collapse onto one domain key are rejected.

The estimate is weekly hours multiplied by base stops per hour, then by the transport and area multipliers, in `BigDecimal`, rounded down once.
The default coefficients produce 48 stops for 20 bicycle hours in the city center: `20 x 2.4 x 0.85 x 1.2 = 48.96`.
The value is an estimate, not a guarantee of demand or earnings.

## Loading and fallback

The coordinator shows a loading screen before the definition is ready.
Flow and product configuration pass through decoding, mapping, validation, and assembly into one `OnboardingDefinition`.
Any failure in either section replaces both sections with the compiled built-in definition.
A valid section is never paired with a failed section.

## Debug override for automation

Only a debug source-set reader in `:composition` accepts replacement JSON from launch intent extras.
The extras are `routeready.flow` and `routeready.config`, each carrying standard Base64-encoded UTF-8 document text.
The decoded text replaces only the bytes and goes through the same loading, validation, mapping, and fallback pipeline.
The release source-set reader always returns nothing.
A release-APK check proves the debug reader is absent.
The three shared fixtures are `flow-area-first.json`, `flow-unsupported-version.json`, and `config-narrow-hours.json`.
They are copied byte for byte from the iOS specification and will be vendored from `server-driven-app-contracts` with checksum verification after the move to version 2.

The external shared Appium suite passes these extras with its Android platform layer.
No content provider, pushed file, query parameter, or production test branch is part of the design.
