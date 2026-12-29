---
name: baseandroid-model-organization
description: Create, move or review BaseAndroid models - domain entities, DTOs, Room entities, UI state, UI items, enums, defaults and fake data. Use whenever model placement or ownership changes.
---

# BaseAndroid Model Organization

| Kind | Location | Rules |
| --- | --- | --- |
| Domain entity | `<app>/domain/model` | Plain Kotlin; no Android, Retrofit, Moshi or Room imports |
| Network DTO | `<app>/data/remote` | `@JsonClass(generateAdapter = true)`; map to domain in the repository |
| Room entity | `<app>/data/local` | `toDomain()` / `fromDomain()` beside the entity |
| Screen state, effect | Feature's `XViewModel.kt` | `XUiState` / `XEffect` sealed or data types next to the ViewModel |
| UI-only item | Feature package | Only when the screen needs a shape the domain does not have |
| Fake/preview data | Feature package or `@Preview` | Never in `domain` or `data` production paths |

- One model per concept; do not duplicate a domain entity as a UI item without a reason.
- `@StringRes`/`@DrawableRes` belong in presentation types, never in domain.
- After moving a model, fix imports and run the quick compile.
