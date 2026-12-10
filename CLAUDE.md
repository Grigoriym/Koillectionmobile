# koillectionmobile

Unofficial mobile client (KMP/Compose) for [Koillection](https://github.com/benjaminjonard/koillection),
a self-hosted collection manager. Not affiliated with the Koillection project.

First real use case: the user's book catalogue. Photograph a book on the phone, file it as an
item with text fields, a main image and page images, without a PC in between.

## API contract

The Koillection source at `../../koillection` (`src/Entity/*.php`, `#[ApiResource]`
attributes; where a machine has no checkout there, `docs/machine.local.md` says where to read it) and the server's own OpenAPI docs describe the API. If this repo's docs and the
server disagree, the server wins. Re-read the source at the start of any step that touches
the API.

**A probe or setup script copies the API details from the app's code, not from memory.** Keys,
multipart part names and `Accept` headers come from the `feature:*:data` repositories or
`fixtures/capture.py`. Guessed ones have failed, and a wrong part name answers 200 and stores nothing.

**Test against the local instance, never the user's real server.** The real one holds the
working book catalogue. A local Koillection with a copy of it is in `docs/local-info.md`
(user, 2026-11-15).

For an on-device check, use the `emulator-testing` skill. This app's facts for it are in
`docs/EMULATOR_TESTING.md`.

**Machine specifics stay off the repo.** The project works from more than one machine. Committed
docs say which services and values the project needs. Paths, AVD names and container names on
one machine go in `docs/machine.local.md` (gitignored, `*.local.md`).

## How work happens here

One checklist step per session: "read `docs/CHECKLIST.md` and do step `<N>`". The workflow
rules are at the top of that file. Do exactly that step, run its Verify line, tick it, update
the banner.

**Before starting a step:** read `docs/machine.local.md` (if present) before the first Gradle,
source or container command. Then check `git status` and the current branch. A prior session can
leave uncommitted work behind. Commit stray work separately (or ask); don't fold it into the
new step.

## What this file is not

**Point, don't copy.** Where another file owns a fact, link it and stop. A version
number, a progress marker, a task list restated here is a second copy free to drift
from the first, and it will.

- Status / progress → `docs/CHECKLIST.md` banner
- Versions → `gradle/libs.versions.toml`
- Goal, API facts, architecture, open decisions → `docs/IMPLEMENTATION_PLAN.md`

**Not a growing catalogue, either.** A convention that fits in a sentence or two, with
at most one example, belongs here. The moment a rule starts accumulating dated,
confirmed cases ("also true for X (date)... and for Y (date)...") or a worked-example
script, it has become reference material earned by a specific investigation, not a
day-to-day rule every session needs to read — split it into its own doc under `docs/`
and leave a one-line pointer where the rule used to live. Do this the first time a
section outgrows the rest of the file, not after several more sessions have added to it.

## Shared skills and agents

Skills and agents live in the **`agentic-grappim`** repo and are symlinked into
`~/.claude/skills/` and `~/.claude/agents/`. They are wired up **per machine, not per
clone** — there is nothing in this repo to install.

Consequences worth knowing before touching one:

- **An edit there changes behaviour in every project on this machine.** That is the
  point of the repo, not a hazard to avoid — but it has to be said out loud, and it
  has to be committed in `agentic-grappim`, not here.
- **Never edit a shared skill for a fact about this project.** One occurrence in one
  project is project knowledge and belongs in this file.
- A stale in-repo copy of a shared agent will silently shadow the real one. Don't
  duplicate them locally.

`.claude/agents/` in this repo holds **only** project-specific agents: none.

## Close-out

At the end of each checklist step (and any other non-trivial task), without being asked:

1. Run the **`/finalize` skill** — the work almost always taught something the plan
   didn't know, and this is where it gets written down instead of dying with the
   context.
2. **Check the docs for claims the work just made false.** Grep for what changed
   rather than trusting a read-through; a file full of stale present-tense statements
   is actively misleading, and the next session will cite it as current. Correcting it
   is part of the work, not a follow-up.
3. One commit per checklist step, subject `M<n>.<m>: <what>`; the `/finalize` doc updates go
   in a second commit, `docs: M<n>.<m> finalize (...)`. Push — the branch rule is in the
   ground rules of `docs/CHECKLIST.md`.
4. A PR that changes UI carries before/after screenshots in its body. Follow Step 5c of the
   shared `emulator-testing` skill. Here the base branch is `dev`, and the image branch is
   `pr-assets` (never delete it). The repo is public: photograph the login screen and any screen
   with the server URL, username or token against the local instance only, never the real server
   (user, 2026-11-23).

## Changing a check means saying so

The gates constrain what a session may write; nothing constrains a session from
widening a gate so its own work passes. Loosening one is often right — doing it
quietly never is.

Say so explicitly, in the commit message and in the report, whenever you:

- suppress, ignore, or disable a rule, warning, or test
- lower a threshold, floor, or limit
- delete a rule from this file, or a step from a plan document
- change lint, formatting, dependency, or CI configuration

A suppression **carried over from another project** is worth deleting and re-running
first — it is often for a problem this toolchain doesn't have.

## Verification

**"Done" means the relevant check ran and passed.** If it didn't run, say that instead.

- **A narrow pass proves your change works, not that you broke nothing.** When a failure shows
  up alongside your change, A/B it against a clean tree (`git stash -u`).
- **Run `ktlintCheck` alongside `build`.** `build` skips the root `:ktlintKotlinScriptCheck`.
  After a script inserts imports, run `ktlintFormat` on the module: scripted inserts break the
  import order. It does not remove unused imports, and no gate reports them (M14.11): drop those yourself, and keep `getValue` /
  `setValue`, which `by` delegation needs without naming them.
- **A mutation check copies the file to the scratchpad first and restores from the copy.**
  `git checkout --` fails on an untracked file and drops the step's own edits. Run one mutation
  per run, without `-q`: `jvmTest` has `failFast = true` (`Quality.kt`), so the report lists
  fewer tests than exist, and `-q` hides which test failed (or that it was a compile error).
- **Send a gate run to a log file, then grep the file** for `BUILD (SUCC|FAIL)|What went wrong`.
  Piping Gradle straight into `grep` has lost the proof. The exit code of such a call is grep's, not Gradle's.
- **"Gradle build daemon has been stopped: stop command received" is another project, not this build.**
  A session in another repo ran `--stop` on the shared daemon. Rerun the task. A loop of Gradle runs
  checks each run's exit code: a stopped run leaves the previous output (or none) behind (M14.30).
- **Signed and Firebase variants need inputs a plain run lacks.** `fdroidDebug` and every
  `*Release` task need the keystores at the repo root and the `KOILLECTION_*` env vars
  (`docs/machine.local.md` says where they come from on this machine). Crashlytics exists only in a
  gplay build with `-PgplayBuild` and `androidApp/src/gplay/google-services.json`; `build` runs
  without it, so a Firebase check needs its own `-PgplayBuild` run. Never pass it to an fdroid task.
- **Force Gradle tests with `--rerun`** when the test is the proof: an `UP-TO-DATE` task prints
  "BUILD SUCCESSFUL" without running. `--rerun` applies only to the task just before it:
  `:a:jvmTest --rerun :b:jvmTest --rerun`.
- **A new Koin module needs its `includes` line in `AppModule`** (`composeApp/.../di/Koin.kt`).
  Without it Android crashes with `NoDefinitionFoundException`, and `KoinGraphTest` still passes.
  `AppModuleIncludesTest` (`composeApp` `jvmTest`) catches it for a `@Configuration` module.
- **A URL check needs a root-path case** next to `core:api`'s `/sub` base URL: at a root-path
  server Ktor's merged path has no leading `/` inside a plugin.
- **A check that looks the same whether the thing worked or not is not a check.** Name what it
  would show if the change had done nothing.
- **Before/after comparisons need equally fresh runs**, and a baseline confirmed to show the
  pre-change value. Copy each report to its own path at once: an overwritten "before" makes the
  diff show no change, which looks like a real result.

## Kotlin compile gotcha

An "Unresolved reference" or a wrong-overload error on a library call often means a missing
extension import. Ktor's `url.fullPath` and `url.encodedPath`, and kotlinx-serialization's reified
`decodeFromJsonElement<T>()`, are extensions, and so is grappim-kit's
`NativeText.asString()`. Import them by name.

okio's `FileSystem.SYSTEM` does not resolve in `commonMain` (jvm + Android + iOS); `jvmTest`
passes and only `build` fails. Take a `FileSystem` parameter and pass `SYSTEM` from the platform
(`deleteOrphanPhotos`, M14.21).

A `@Serializable` sealed subclass must not have a property named `type`: it clashes with the
default class discriminator, and the encode throws at runtime, not at compile time
(`EditRow.Text` says `datumType` for this reason).

A merge patch leaves out a DTO property that equals its default (`encodeDefaults` is off), so a
`null` default never clears a value on the server. To send `null` on purpose, give the property no
default (`CollectionDefaultTemplatePatchDto`) or type it `JsonElement?` and pass `JsonNull`
(`FieldPatchDto`, M14.20).

A file with one top-level class must carry that class's name. ktlint `standard:filename` and detekt
`MatchingDeclarationName` fail `build` otherwise; a top-level function next to the class does not
count (`LoanRoutes.kt` holding only `LoanFormRoute`, M10.4).

## Shell

Don't `cd` into a subfolder in a Bash call: the shell stays there, and the auto-mode classifier
then gives no verdict on the next calls that start with `cd` to the repo root. Run from the root
with paths. A slip costs a call or two; it is not logged as a friction.

## Shared UI parts

A `ui` module takes its load-error message and its error-or-empty view from `core:ui`
(`toMessage`, `EmptyOrError`, M14.10), and its nested delete from `core:ui` too (`DeleteDialogs`,
M14.11). A name-and-image form uses `core:form` (M14.11). Don't add a per-module copy or per-area error strings. A new create flow marks a
failed create with `mayHaveCreated` (`core:domain`) and asks with `LostCreateDialog` (`core:ui`)
before a retry (M14.18).
`EmptyOrError` also retries by itself after a local network grant (`LocalNetworkGrants`, M14.22);
a screen with its own error view does not get that.

## Test names

No comma in a backtick test name in `commonTest`. It passes `jvmTest` and fails
`compileTestKotlinIosArm64` ("Name contains illegal characters"); only `build` catches it. `jvmTest` source sets do not compile for iOS, so commas are fine there.

## Plain technical English

Write for a reader whose first language is not English. The model is ASD-STE100
Simplified Technical English, **minus its approved-word dictionary** — that list isn't
something I can verify against, so the rules below are the binding part, not "STE
compliance".

- **One word per idea.** Pick a term and reuse it. No synonyms for variety.
- **Short sentences.** Around 20 words for an instruction, 25 for an explanation. One
  instruction per sentence.
- **Active voice.** "Run the task", not "the task should be run".
- **One topic per paragraph**, six sentences at most.
- **Domain terms are fine.** Identifiers, task names, library names and API names are
  technical names — use them exactly, don't paraphrase them into plain words.

Where it yields: **uncertainty and conditions win over brevity.** If a claim holds only
under some condition, say the condition even if the sentence gets long. A short
sentence that drops the caveat is wrong, not simple.

## Chat replies

Answer in chat as a tl;dr: short, plain, human, straightforward. I will not read a
novel there — give me the result and the next step, not the reasoning that got you
there.

- This is about chat only. Docs, code, comments, commit messages: write them however
  the artifact and this file's other rules call for.
- If something genuinely doesn't compress — a real tradeoff, a caveat that changes the
  answer — explain it in full. Don't let that become the default excuse for length.

## Working agreements

**Tradeoff:** these bias toward caution over speed. For trivial tasks, use judgment.

### Think before coding

Don't assume. Don't hide confusion. Surface tradeoffs.

- State assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them — don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- If something is unclear, stop. Name what's confusing. Ask.
- **An answer is not an instruction to act.** If the user states a preference or decision that a
  later, not-yet-requested step will need, record it for when that step is asked for — don't treat
  it as authorization to run the step now.

### Simplicity first

Minimum code that solves the problem. Nothing speculative.

- No features beyond what was asked.
- No abstractions for single-use code.
- No "flexibility" or "configurability" that wasn't requested.
- No error handling for impossible scenarios.
- If you write 200 lines and it could be 50, rewrite it.

Ask: "would a senior engineer say this is overcomplicated?" If yes, simplify.

### Surgical changes

Touch only what you must. Clean up only your own mess.

- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor what isn't broken. Match existing style, even if you'd do it
  differently.
- Don't add UI or navigation that wasn't asked for.
- Remove imports, variables and functions **your** change orphaned. Leave pre-existing
  dead code alone — mention it instead.

**Every changed line should trace directly to the request.**

### Don't break production in favor of tests

Production code must not be shaped by testing needs. If a code path is flaky or can't
be observed deterministically as written, fix or remove the *test* — don't add a seam,
injectable parameter, or abstraction to production code purely so a test can control
it. This holds even when the change is small, additive, and provably safe (e.g. a
defaulted constructor parameter verified not to affect the DI graph) — the question is
not "is this change safe," it's "does this belong in production code at all."

Prefer, in order: (1) a lower-level test that already covers the behavior
deterministically without the racy synchronization; (2) simplify the test to avoid it;
(3) delete the test and say so plainly, rather than leaving a known flake undocumented.

Always ask before adding any production-code testability seam, even a well-verified
one.

### Determinism over process

If a task has one correct, computable answer, use a tool for it. Don't ask the agent to
follow a fixed procedure by hand.

- A checksum, a sort order, a date calculation, a schema check: write a script or a
  hook. Call it as a tool.
- An agent following prose steps can skip a step, or get one wrong. A script cannot.
- Reserve the agent's judgment for what needs judgment: ambiguous input, a plan, a
  choice between options.
- Writing a new skill: find a step that says "always do X the same way." Replace it
  with a tool call, not a longer instruction.

Ask: "does this step have one right answer, computable without judgment?" If yes,
write the tool, not the instruction.

### Goal-driven execution

Turn a task into a verifiable goal — "fix the bug" becomes "write a failing test, then
make it pass". For multi-step work, state the steps with a check each, then loop until
they pass.

### A real problem outside the task goes in writing

Write it into `docs/revisit.md` and keep going. Not fixed inline — that makes the
diff unreviewable. Not dropped. And **not just mentioned in chat: chat is not
persistence.** Give the entry enough evidence (`file:line`, or a link) that a cold
session can act on it without re-deriving anything.

### Friction goes in writing too

The rule above is for problems in the **code**. This one is for friction in the
**tooling**, and it is the one that silently never gets reported: a guessed URL that
404s, an auth error on something another tool already reaches, a command that needed
different quoting, a check that confidently returned the wrong answer. The reflex is to
route around it and say nothing.

Add a line to `docs/frictions.md` before moving on (create the file if it is missing).
One line, past tense, naming the tool and the surprise. Don't stop working to write it
and don't editorialise. **This is for what you routed around without mentioning** — not
for failures you were going to report anyway.

At the end of the task, **read the file** and list what you added, with a count, even when
the count is zero. Read it rather than recalling it: small friction is gone from recall by
then, which is the whole reason the file exists. And a silent miss must not look like a
smooth run.

The same friction three times is a fix, not a fourth line — a permission entry, a line in
this file, or a skill. `/finalize` is where that promotion happens.

## Settled decisions

Weighed and declined — don't re-propose these.

| Not used | Instead | Why |
|---|---|---|
| `iosApp` / desktop app | Android app; KMP modules also declare `jvm()` + iOS targets | Plan §5 decision 1; add one only when the user asks |
| Lean module list | wallosmobile-style `feature:<x>:{data,domain,dto,mapper,ui}` split | Plan §5 decision 4 (user, 2026-11-14) |
| Local `uikit` module | `grappim-kit-uikit` | Plan §5 decision 4 |
| Mocking library | Hand-written fakes | `docs/CHECKLIST.md` ground rules |

## Reference projects

Read these rather than guessing; the conventions here are ported from them.

The list with what to read in each is `docs/IMPLEMENTATION_PLAN.md` §4: `../wallosmobile`
(`build-logic`, Ktor client, server-URL login, store flavors), `../deskmate` and `../wayprint`
(M0 model), `../grappim-kit` (read `CONSUMING.md` before adding a module).

**Trust their code over their docs.** Another project's `CLAUDE.md` can contradict its
own implementation — wayprint and wallosmobile have both had exactly that. Note a drift here when
you find one.
