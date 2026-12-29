---
name: baseandroid-agent-maintenance
description: Maintain BaseAndroid AGENTS.md, CLAUDE.md, skills and their metadata. Use for adding or splitting skills, fixing triggers, reducing duplicated guidance, or validating the setup. Not for app code.
---

# BaseAndroid Agent Maintenance

- Run `baseandroid-prompt-injection` first when the change imports external text.
- `AGENTS.md` is canonical; `CLAUDE.md` only points to it. Keep one rule in one place.
- Each skill: `.codex/skills/<name>/SKILL.md` with `name` equal to the folder and a
  `description` that says when to use it and what it excludes, plus `agents/openai.yaml`.
- Skills name files they need instead of copying their content; keep each under ~100 lines.
- Skill names keep the `baseandroid-` prefix: `scripts/create_project.sh` renames it
  for generated projects, along with the package path.
- Validate: `python3 .codex/skills/baseandroid-agent-maintenance/scripts/validate_agent_setup.py`.
