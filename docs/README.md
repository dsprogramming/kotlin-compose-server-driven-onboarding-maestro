# Documentation

RouteReady for Android is built from the iOS `v0.0.2` specification in numbered, testable blocks.
These documents record decisions before implementation and keep claims tied to real evidence.

| Document | Answers |
|---|---|
| [../README.md](../README.md) | What this project is, current status, stack, commands, and known gaps. |
| [PLAN.md](PLAN.md) | Decisions, contradiction resolutions, version sources, work blocks, deferrals, and assumptions. |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Module ownership, dependency direction, navigation, and engineering constitution. |
| [CONFIGURATION.md](CONFIGURATION.md) | Shared configuration contract, loading, fallback, and debug override. |
| [TYPE-GRAPH.md](TYPE-GRAPH.md) | Type ownership by module and deliberately absent abstractions. |
| [TESTING.md](TESTING.md) | Test layers, B1 to B19, Android-only rows, shared-suite contract, fixtures, and commands. |
| [DEFINITION-OF-DONE.md](DEFINITION-OF-DONE.md) | Global criteria and the Block 0a checklist. |
| [AI-WORKFLOW.md](AI-WORKFLOW.md) | Instructions, skills, agents, commands, hooks, permissions, sandbox, and scripts. |
| [DELIVERY.md](DELIVERY.md) | Fast CI gate, later emulator and release work, and local operation. |

The specification is RouteReady iOS at tag `v0.0.2`.
The planned `routeready-spec` 1.0.0 will replace that reference when it exists.
The web port and platform roadmap are references and never modified from this repository.

The prototype is outside the Gradle build and is deleted in Block 0b.
No product behavior is claimed complete in Block 0a.
