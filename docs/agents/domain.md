# Domain Docs

How the engineering skills should consume this repo's domain documentation when exploring the codebase.

## Before exploring, read these

This repo has a single context:

- **`GLOSSARY.md`** at the repo root: the show (act, pause, night rest…) and what is drawn (prop, pixel sprite…).
- **`docs/adr/`**: read every ADR whose title touches the area you're about to work in.

`CLAUDE.md` says how both are written and kept up to date. What is still open is in the GitHub issues
alone (`docs/agents/issue-tracker.md`).

## Use the glossary's vocabulary

When your output names a domain concept (in an issue title, a refactor proposal, a hypothesis, a test name), use the
term as defined in `GLOSSARY.md`. Don't drift to synonyms it lists under _Avoid_.

If the concept you need isn't in the glossary yet, that's a signal: either you're inventing language the project doesn't
use (reconsider) or there's a real gap (note it for `/domain-modeling`).

## Flag ADR conflicts

If your output contradicts an existing ADR, surface it explicitly rather than silently overriding:

> _Contradicts ADR 0009 (no rim light), but worth reopening because…_
