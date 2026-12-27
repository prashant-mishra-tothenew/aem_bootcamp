# Cursor Configuration Plan — AEMaaCS Repository

**Purpose:** Document the Cursor setup for this repository — what is indexed, what is excluded and why, which model is used for which task, and how a teammate verifies the setup in under two minutes before the first AI-assisted sprint.
**Date:** 27 December 2026 · **Owner:** Platform engineering (first Cursor user on the team)

---

## 1. Development Environment

Development uses **Cursor standalone 3.36.4 on macOS 26.5 (arm64)**, with JDK 21 and Maven 3.9.14. The workspace folder `AEMaaCS/` contains a local AEM as a Cloud Service SDK runtime (2026.10; `aem-author-p4502.jar` plus the extracted `crx-quickstart/`, ~2 GB) alongside `mysite/`, the actual project: a Maven multi-module AEMaaCS application generated with `aem-project-archetype` 58, comprising a Java OSGi/Sling bundle (`core/`), FileVault content packages (`ui.apps/`, `ui.content/`, `ui.config/`, `ui.apps.structure/`), a JavaScript/TypeScript frontend (`ui.frontend/`), and test modules (`it.tests/`, `ui.tests/`), targeting Java 21 (bytecode release 11). Git was initialised in `mysite/` on branch `main` on 27 Dec 2026, with remote `origin` (`github.com/prashant-mishra-tothenew/aem_bootcamp.git`) added the same day (first commit not yet pushed), while the SDK runtime in the parent folder is local tooling only and is never committed.

## 2. Repository Indexing Scope and `.cursorignore` Rules

### 2.1 Index scope (selected option)

**Selected: Git-tracked files only**, applied to the `mysite/` repository.

Why: it makes the index definitionally equal to the deliverable source. The parent folder as currently opened contains 6,298 files in `crx-quickstart/` alone versus 293 source files in `mysite/` (excluding `target/` and `node_modules/`); without a Git-tracked scope, over 95% of indexed content would be generated runtime, binaries, and another copy of every source file under `target/classes`. Git-tracked scoping also fails safe — anything not yet committed (local SDK, build output) is invisible to the AI by default.

**Prerequisite actions before the first AI-assisted sprint** (in order):

1. `git init` in `mysite/` on `main`, add the `origin` remote, and make a first commit (done 27 Dec 2026; push pending). The archetype `.gitignore` already covers `target/`, `node_modules/`, `*.class`, `*.jar`, `*.log`.
2. Add the `.cursorignore` below at the `mysite/` repository root and commit it (done 27 Dec 2026).
3. Open **`mysite/` as the Cursor workspace root** (not the `AEMaaCS/` parent) so the SDK runtime sits outside both Git and the index. If the parent folder must be opened, the same `.cursorignore` at the parent root — extended with `crx-quickstart/` and `aem-*.jar` — achieves the same exclusion.

### 2.2 `.cursorignore` entries by category, with rationale

Each category completes the sentence: *"I excluded … because including it would cause the AI to …"*

**Dependency directories — `**/node_modules/`**
Excluded because including it would flood the index with third-party code (177 MB in `ui.frontend/`, 88 MB in `ui.tests/`), drowning first-party modules in `ui.apps/` and `core/` and degrading suggestion relevance and speed.

**Build artifacts — `**/target/`, `*.jar`, `*.zip`, `**/dist/`, `**/build/`**
Excluded because including it would index second, stale copies of every source file under `target/classes` (copied `.content.xml`, HTL, and compiled classes) alongside the real sources in `src/main/...`, causing the AI to cite outdated content — a failure already observed in this project when IDE-compiled classes shadowed Maven output.

**Generated files and local runtime — `crx-quickstart/`, `aem-*.jar`, `*.log`, `*.class`, `.DS_Store`, `**/screenshots/`, `**/videos/`**
Excluded because including it would index 6,298 files (~2 GB) of generated SDK runtime — extracted starter content, Felix/OSGi caches, Oak repository segments, and logs — none of which is authored code, producing irrelevant matches and severe index bloat for zero benefit.

**Secrets and credentials — `.env`, `.env.*`, `**/.env*`, `*.pem`, `*.key`, `*.p12`, `*.pfx`, `*.keystore`, `**/credentials.json`, `**/settings.xml`**
Excluded because including any of them would send credentials to the indexing/AI pipeline — an explicit, standalone control *independent* of `.gitignore`, since a file can be committed by mistake or, conversely, must stay unindexed even if tracked (e.g., a developer-local Maven `settings.xml` holding Adobe repository tokens, or secret-bearing OSGi configs added under `ui.config/` in future).

### 2.3 Reference `.cursorignore` (repository root)

```gitignore
# Dependency directories
**/node_modules/

# Build artifacts
**/target/
*.jar
*.zip
**/dist/
**/build/

# Generated files and local AEM SDK runtime
crx-quickstart/
aem-*.jar
*.log
*.class
.DS_Store
**/screenshots/
**/videos/

# Secrets and credentials (independent of .gitignore)
.env
.env.*
**/.env
**/.env.*
*.pem
*.key
*.p12
*.pfx
*.keystore
**/credentials.json
**/settings.xml
```

## 3. Model Selection Rationale

**Configured primary model: Muse Ember 1.1** (Cursor Settings → Model), chosen for cross-file reasoning capability rather than by default.

- **Complex tasks — primary model required.** Cross-module work in this repository spans the Java bundle (`core/` Sling models, OSGi services), FileVault content (`ui.apps/` dialogs/HTL), and Maven build validation, where a correct fix requires tracing data flow across all three (e.g., dialog field → JCR property → Sling Model injection → HTL rendering; or diagnosing FileVault validator errors whose second message is a cascade of the first). The higher-capability model earns its cost here because errors are expensive and context is wide.
- **Routine tasks — faster/lighter model preferred.** Single-file edits (HTL snippets, `.content.xml` boilerplate, adding a dialog field, explaining one build error line) do not need deep cross-file reasoning; a lighter/faster model gives lower latency at lower cost with equal quality, and is the default for completions and quick questions.
- **Rule:** start routine, escalate to the primary model when a task touches ≥2 modules, involves build/OSGi/FileVault behaviour, or a first attempt fails. Reassess quarterly, not permanently — the choice is per task type, not one-size-fits-all.

## 4. Verification Checklist (smoke test, < 2 minutes)

| # | Where to look | What to do / look for | Successful result |
|---|---|---|---|
| 1 | Cursor status bar (bottom-left) | Check the branch indicator after opening `mysite/` as workspace | Branch name (e.g. `main`) is shown and the source-control icon shows no "repository not found" state — Git connectivity confirmed |
| 2 | Cursor Settings → Indexing; terminal in `mysite/` | Compare the indexed file count with `git ls-files \| wc -l` | Counts are of the same magnitude (~hundreds, matching the 293 source files plus project files) — not thousands |
| 3 | Cursor Settings → Indexing → indexed-files list | Search the list for `crx-quickstart`, `node_modules`, `target/`, `aem-author` | **No matches** — `.cursorignore` effectiveness confirmed |
| 4 | Same indexed-files list | Search for `.env`, `.pem`, `.key`, `settings.xml`, `credentials` | **No matches** — secrets exclusion confirmed (vacuous today: none exist in the repo; must remain true if any are ever added) |
| 5 | Chat, with `@Codebase` | Ask: *"Explain how `CustomModel` title default flows from `CustomModelImpl` to `customcomponent.html`"* | Response cites the actual files/lines (`@Default` in the model → `${model.title}` in HTL) — proves model + index are working with project context |

## 5. Summary of Decisions

| Decision | Choice | One-line rationale |
|---|---|---|
| Workspace root | `mysite/` (repository), SDK runtime outside it | Keeps 6,298 generated runtime files out of Git and the index by construction |
| Index scope | Git-tracked files only | Index ≡ deliverable source; fails safe for uncommitted local files |
| `.cursorignore` | Committed at repo root, 4 categories | Explicit, auditable exclusions; secrets controlled independently of `.gitignore` |
| Model | Muse Ember 1.1 primary; lighter model for routine tasks | Pay for reasoning only where tasks are cross-module/complex |
| Verification | 5-item smoke test (§4) | Any teammate can confirm setup correctness in < 2 minutes |
