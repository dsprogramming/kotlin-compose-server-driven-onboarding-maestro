# Documentation

These documents explain how RouteReady for Android works, why it is built this way, and what proves it.

**Where to start:**

- To run the app: the [quick start](../README.md#quick-start).
- To run or write a test: [TESTING.md](TESTING.md).
- To change code: [ARCHITECTURE.md](ARCHITECTURE.md), then the relevant decision in [PLAN.md](PLAN.md).
- When CI is red: [DELIVERY.md](DELIVERY.md#when-ci-fails).

| Document | Answers |
|---|---|
| [../README.md](../README.md) | What this project is, how to run it, results, and known gaps. |
| [PLAN.md](PLAN.md) | Decisions, contradiction resolutions, version sources, work blocks, deferrals, and assumptions. |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Module ownership, dependency direction, navigation, and engineering constitution. |
| [CONFIGURATION.md](CONFIGURATION.md) | Shared configuration contract, loading, fallback, and debug override. |
| [TYPE-GRAPH.md](TYPE-GRAPH.md) | Type ownership by module and deliberately absent abstractions. |
| [TESTING.md](TESTING.md) | Test layers, B1 to B19, Android-only rows, shared-suite contract, fixtures, and commands. |
| [DEFINITION-OF-DONE.md](DEFINITION-OF-DONE.md) | Global criteria and every block checklist. |
| [AI-WORKFLOW.md](AI-WORKFLOW.md) | Instructions, skills, agents, commands, hooks, permissions, sandbox, and scripts. |
| [DELIVERY.md](DELIVERY.md) | Fast CI gate, emulator, release, reports, and local operation. |
| [RELEASE-CHECK.md](RELEASE-CHECK.md) | Manual checks before the first version tag and GitHub release. |
| [THREAT-MODEL.md](THREAT-MODEL.md) | Assets, trust boundaries, mitigations, and residual risks. |
| [REVIEW-TODO.md](REVIEW-TODO.md) | Open review items before production use. |

The specification is RouteReady iOS at tag `v0.0.2`.
[`server-driven-app-contracts`](https://github.com/dsprogramming/server-driven-app-contracts) replaces that reference when this app moves to version 2 of the flow.
The web port and platform roadmap are references and never modified from this repository.

Claims about behavior are limited to the tests and CI results named in [TESTING.md](TESTING.md).
