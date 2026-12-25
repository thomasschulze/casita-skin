# Issue tracker: GitHub

Issues and specs for this repo live as GitHub issues on `thomasschulze/casita-skin`. Use **`gh api` (REST) for every
operation**: cloud sessions refuse `gh issue`, `gh pr` and GraphQL, while these calls work there and locally alike.
`R=repos/thomasschulze/casita-skin` below.

## Conventions

- **Create an issue**: `gh api $R/issues -f title='...' -f body="$(cat <<'MD' ... MD)"`, adding `-f 'labels[]=<label>'`
  per label. The response's `.number` is the issue number, `.id` its database id.
- **Read an issue**: `gh api $R/issues/<n> --jq '{number, title, body, state, labels: [.labels[].name]}'`, then its
  comments with `gh api "$R/issues/<n>/comments?per_page=100" --jq '[.[].body]'`.
- **List issues**: `gh api "$R/issues?state=open&per_page=100&page=1&labels=<label>" --jq '[.[] | select(.pull_request | not) | {number, title, labels: [.labels[].name]}]'`.
  The endpoint also returns PRs, hence the `select`. Page with `page=N` until a page comes back short; don't rely on
  `--paginate`.
- **Make an issue a sub-issue of a parent**: `gh api -X POST $R/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>`
  (database id: `gh api $R/issues/<n> --jq .id`, _not_ the `#number` or `node_id`). Without sub-issues, put
  `Part of #<parent>` at the top of the child body.
- **Blocking**: GitHub's **native issue dependencies**, the canonical, UI-visible representation. Add an edge with
  `gh api -X POST $R/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`. Where dependencies aren't
  available, fall back to a `Blocked by: #<n>, #<n>` line at the top of the child body. A ticket is unblocked when
  every blocker is closed.
- **Count open blockers**: `gh api $R/issues/<n> --jq .issue_dependencies_summary.blocked_by` (open blockers only; 0
  means startable).
- **Comment on an issue**: `gh api $R/issues/<n>/comments -f body='...'`.
- **Apply / remove labels**: `gh api $R/issues/<n>/labels -f 'labels[]=<label>'` /
  `gh api -X DELETE $R/issues/<n>/labels/<label>`.
- **Close**: post the explanation as a comment first, then `gh api -X PATCH $R/issues/<n> -f state=closed`, adding
  `-f state_reason=not_planned` for `wontfix`.

File issues only into this repo. Never file into `mattpocock/skills` (the repo these skills come from).

## Findings

Issues are the only place for a **finding** left open; the `change-workflow` skill says what counts as one. For this repo
this section replaces what that skill and `docs-check` say about `docs/findings.md`, and about asking before an issue is
made.

- **File it right away, without asking**: the user has agreed to that for this repo. First look for an issue that covers
  it, open or closed. The body says **Where**, **What**, **Effect** and **Why it was left**, each paragraph on one line,
  as GitHub shows line breaks.
- **To be fixed**: leave it open, with a label from `triage-labels.md`.
- **Known and accepted**: label it `wontfix` and close it as under **Close** above, with the reason as the comment. It can
  then be found without standing among the open work. If it is fixed later after all, the pull request that fixes it names
  the issue, and its `wontfix` comes off as under **Apply / remove labels**, so that it no longer counts as known.
- **Before a simplify, a review or a docs check**, read the known findings, which are the open issues and the closed ones
  with `wontfix`:
  `for q in 'state=open' 'state=closed&labels=wontfix'; do gh api "$R/issues?$q&per_page=100&page=1" --jq '.[] | select(.pull_request | not) | "#\(.number) \(.state) \(.title)"'; done`.
  Page as in **List issues**.
- **The repo is public.** A security hole that can be exploited, private paths or names, and anything about a private repo
  go to the user instead, who has a private place for them.

## Pull requests as a triage surface

**PRs as a request surface: no.** _(Set to `yes` if this repo treats external PRs as feature requests; `/triage` reads this flag.)_

When set to `yes`, PRs run through the same labels and states as issues:

- **Read a PR**: `gh api $R/pulls/<n> --jq '{number, title, body, user: .user.login}'`, its comments with
  `gh api "$R/issues/<n>/comments?per_page=100" --jq '[.[].body]'`, and the diff with
  `gh api $R/pulls/<n> -H 'Accept: application/vnd.github.diff'`.
- **List external PRs for triage**: `gh api "$R/pulls?state=open&per_page=100" --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`.
- **Comment / label / close**: the issue calls above work on PRs too (same number space); close with
  `gh api -X PATCH $R/pulls/<n> -f state=closed`.

GitHub shares one number space across issues and PRs, so a bare `#42` may be either: `gh api $R/issues/42` answers
for both, and a PR carries a `pull_request` field.

## When a skill says "publish to the issue tracker"

Create a GitHub issue.

## When a skill says "fetch the relevant ticket"

Read it as in **Read an issue** above.

## Wayfinding operations

Used by `/wayfinder`. The **map** is a single issue with **child** issues as tickets.

- **Map**: a single issue labelled `wayfinder:map`, holding the Notes / Decisions-so-far / Fog body. Create it with
  `-f 'labels[]=wayfinder:map'`.
- **Child ticket**: an issue linked to the map as a GitHub sub-issue (see **Make an issue a sub-issue of a parent**).
  Where sub-issues aren't enabled, add the child to a task list in the map body and put `Part of #<map>` at the top of
  the child body. Labels: `wayfinder:<type>` (`research`/`prototype`/`grilling`/`task`). Once claimed, the ticket is
  assigned to the driving dev.
- **Blocking**: see **Blocking** under Conventions.
- **Frontier query**: list the map's open sub-issues with no assignee and no open blocker, in map order; the first
  wins. `gh api "$R/issues/<map>/sub_issues?per_page=100" --jq '.[] | select(.state == "open" and (.assignees | length) == 0 and .issue_dependencies_summary.blocked_by == 0) | "#\(.number) \(.title)"'`.
  Without sub-issues, read the children from the map's task list instead, and drop any with an assignee or an open
  issue in its `Blocked by` line.
- **Claim**: `gh api $R/issues/<n>/assignees -f "assignees[]=$(gh api user --jq .login)"`, the session's first write.
- **Resolve**: comment the answer, close the issue (see **Close**), then add a context pointer (gist + link) under the
  map's `## Decisions so far` heading.
