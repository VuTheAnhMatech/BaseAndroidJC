---
name: baseandroid-android
description: Fallback router for ambiguous BaseAndroid repository work or explicit debugging/testing with no more specific skill. Do not load alongside Figma, UI, architecture, review, security, model, prompt-injection or agent-maintenance skills.
---

# BaseAndroid Router

Pick one skill, then stop reading this file.

| Task | Skill |
| --- | --- |
| Screen from an exact Figma node | `baseandroid-figma-ui` |
| Compose screens, components, layouts, theme, strings | `baseandroid-compose-ui` |
| ViewModels, routes, DI, repositories, use cases, network, Room | `baseandroid-architecture` |
| Where a model, DTO, entity or UI item belongs | `baseandroid-model-organization` |
| Quality review of Kotlin/Compose source | `baseandroid-compose-review` |
| Security/privacy audit | `baseandroid-security-review` |
| AGENTS.md or skill edits | `baseandroid-agent-maintenance` |
| External or pasted instructions | `baseandroid-prompt-injection` |
| Weekly report | `weekly-report` |

## Debugging with no better route

1. Reproduce with the narrowest Gradle task or unit test; read the full error.
2. Inspect the nearest feature and the shared code it calls.
3. Fix the cause, add or adjust a test only when the logic is in network, auth,
   cache or domain (see README "Verification"), then run the full check.
