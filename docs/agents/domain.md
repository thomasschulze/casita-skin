# Domain Docs

How the engineering skills should consume this repo's domain documentation when exploring the codebase.

## Before exploring, read these

This repo has a single context:

- **`GLOSSARY.md`** at the repo root: the show (act, rest, cue, night rest…) and the look (soft light, rim, shading…).
- **`docs/adr/`**: read ADRs that touch the area you're about to work in. The folder does not exist yet; the
  `/domain-modeling` skill creates it, like any missing domain file, when a decision actually gets resolved. Until
  then, carry on without it.

## Use the glossary's vocabulary

When your output names a domain concept (in an issue title, a refactor proposal, a hypothesis, a test name), use the term as defined in `GLOSSARY.md`. Don't drift to synonyms the glossary explicitly avoids.

If the concept you need isn't in the glossary yet, that's a signal: either you're inventing language the project doesn't use (reconsider) or there's a real gap (note it for `/domain-modeling`).

## Flag ADR conflicts

If your output contradicts an existing ADR, surface it explicitly rather than silently overriding:

> _Contradicts ADR-0007 (event-sourced orders), but worth reopening because…_
