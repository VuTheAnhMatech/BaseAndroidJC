---
name: baseandroid-figma-ui
description: Implement high-fidelity BaseAndroid Compose UI from an exact Figma node via Figma MCP, keeping the base theme, resources and screen structure. Default is one screen, one compile, no emulator.
---

# BaseAndroid Figma UI

## Read the design

1. Fetch only the given node (design context + screenshot) from Figma MCP.
2. Note sizes, spacing, colors, type, corner radii and states. Map Figma px to `dp`/`sp` 1:1.

## Implement

- Follow the screen split and rules in `.codex/skills/baseandroid-compose-ui/SKILL.md`
  (stateful screen + stateless content + `@Preview`); read it, do not load other skills.
- Colors and fonts that recur become tokens in `Theme.kt`; one-off values may stay local.
- Icons: export SVG, convert to VectorDrawable (`res/drawable/ic_*.xml`), tint in code.
  Photos/illustrations: export PNG/WebP at 3x into `drawable-xxhdpi`.
- Fonts: add `.ttf`/`.otf` to `res/font` and declare a `FontFamily` in `Theme.kt`.
- Text from the design becomes string resources in every locale.
- Use data already in the screen's state; use fake preview data only in `@Preview`.

## Verify

One quick compile. Compare with the Figma screenshot only when the user asks for
a visual check; never boot an emulator unprompted.
