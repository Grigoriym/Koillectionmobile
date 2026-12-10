# Frictions

Tooling friction hit during work, newest last. One line each. Promoted or fixed
entries get deleted — see /finalize.

- 2026-11-14 — `sed -e 's#...#...#'` failed with "unknown option to `s'" because the replacement
  text held a `#` comment. Use `|` as the delimiter when the text may contain `#`.
- 2026-11-15 — A KDoc holding `` `application/*+json` `` opened a nested `/*` comment; the
  compiler reported "Unclosed comment" and an unresolved name far below it.
- 2026-11-15 — Ktor `parseUrl("https:///sub")` returned a `Url` with a non-blank host, so a
  host check on the parsed URL passed a URL with no host. Read the host from the text instead.
- 2026-11-15 — `git rm` of a module's only source file (M1.7) also removed its empty directories,
  so the next heredoc writes failed "No such file or directory". Run `mkdir -p` after it.
- 2026-11-15 — `../../koillection` has no `vendor/` (M1.7), so API Platform internals (default
  list order) cannot be read from source; the plan records that claim as unchecked.
- 2026-11-15 — A Python heredoc that spliced Kotlin raw strings (`"""`) into a test file failed with
  a SyntaxError (M1.9). Write the Kotlin to a scratchpad file and have Python read it.
- 2026-11-15 — `git rm` of a module's only source file removed its empty directories again
  (M2.1), and five heredoc writes failed "No such file or directory". Second time; a third
  makes it a `CLAUDE.md` line.
- 2026-11-15 — Emulator login form (M2.2): tapped each field by its pre-keyboard coordinate,
  though the skill says to use `KEYCODE_TAB`; the keyboard moved the fields and all three values
  went into the URL field.
- 2026-11-15 — A Python heredoc with Kotlin raw strings (`"""`) in a `"""`-delimited Python string failed with a
  SyntaxError again (M2.6). Second time; `'''` delimiters in the Python fixed it.
- 2026-11-15 — Piped a hung `./gradlew :composeApp:smokeWriteRun` through `| tail -40` (M3.1): `tail` prints
  only at the end, so 10 minutes passed with no output. Redirect to a file under `timeout` instead.
- 2026-11-15 — `pkill -f LiveWriteSmokeKt` (M3.1) also matched the Bash tool's own shell, whose command
  line held that text, and killed it (exit 144). Kill by PID from `pgrep`.
- 2026-11-15 — `io.ktor.http.contentType(this, ...)` in a debug edit (M3.1) failed "Unresolved reference":
  it is an extension, as the `CLAUDE.md` gotcha says. Used `header("Content-Type", ...)`.
- 2026-11-15 — A Python `str.replace` on `KoinGraphTest.kt` (M3.5) matched nothing and changed nothing, with no
  error; only `git diff --stat` (1 line, not 3) showed it. Assert the old text is in the file before replacing.
- 2026-11-15 — `grep -rl <name> feature strings | xargs sed -i` (M3.6) also rewrote generated files under `build/`.
  Harmless, but exclude `build/` from such a grep.
- 2026-11-16 — `adb exec-out screencap -p > s.png` on the API 37 AVD (M4.1) wrote the abort text
  ("Assertion failed: ...hasReadColorBufferDma") into the `.png` with exit 0; only `file` showed it.
- 2026-11-16 — On the crashing API 37 AVD, `nc` and `ping` from `adb shell` said "Network is
  unreachable" even for `1.1.1.1`, and an `adb install` printed "Success" but the app was gone after
  the next boot. Both were the crash loop, not a network block or an install bug.
- 2026-11-16 — `sdkmanager` installing the API 37 system image also updated the shared emulator
  binary (to 37.2.13) without asking. The already-running `koil36` kept the old binary in memory.
- 2026-11-16 — `pkill -f "fwd.py ..."` killed the Bash tool's own shell again (exit 144), as in M3.1.
  Second time; kill by PID from `pgrep` (a pattern like `fwd\.py` does not match its own command line).
- 2026-11-16 — The auto-mode classifier gave "no verdict (error)" on Bash calls in M4.1, M4.2 and
  M4.3 (three times in M4.3: a `find`, a `docker rm` + `grep`). A retry passed each time; Read kept
  working. Third session: harness-side. Promoted: `.claude/settings.json` allows read-only
  commands (user, 2026-11-16); delete this entry if it stops recurring.
- 2026-11-16 — `jq` is not installed on this machine; a `jq -e ... && next` chain skipped the next
  step and the rest ran anyway. Validate JSON with `python3 -c "import json; ..."`.
- 2026-11-16 — `npx --yes --package renovate -- renovate-config-validator` (M4.5) was denied by the
  auto-mode classifier ("Unauthorized Access"), as a package download. The user chose to skip it.
- 2026-11-16 — `uiautomator dump` (M6.3) had the delete dialog's title and buttons but not its body text,
  which the screenshot showed. Read dialog body text from a screenshot.
- 2026-11-17 — `ui.py list` (M7.1) did not print the "No item name contains "zzqx"." line, though the
  screenshot showed it. Second hit after M6.3; both missing texts hold a `"`. Untested guess: the
  quote breaks the dump or the parse.
- 2026-11-17 — `adb shell input text "m7.7%sedittag"` (M7.7) landed as "m76.7 edittag" in the
  new-tag dialog; the same call with "M7.7%sdevicetag" a minute earlier landed correctly.
- 2026-11-18 — A lambda in a `MutableStateFlow(...)` initializer that used `_uiState` itself (M8.5)
  failed with "Type checking has run into a recursive problem", plus a false "needs opt-in" and "No
  parameter with name" error on the same line. A method reference (`::dismissActionError`) fixed it.
- 2026-11-21 — Two smoke files in one package (M9.2) each declared `private class Created`; the
  compile failed "Redeclaration": a private top-level class is still one JVM class per package.
  Renamed to `WishlistRunCreated`.
- 2026-11-22 — detekt (M9.7) failed `build` for a `@Composable` that emitted a `Text`, an image
  and a `Row` at its top level ("should only be emitting content ... from one source"). Wrapped it
  in a `Column`; `jvmTest` does not run detekt, so only `build` caught it.
- 2026-11-22 — ktlint `compose:parameter-naming` and detekt `ParameterNaming` (M10.5) failed
  `build` for a `@Composable` lambda parameter in past tense (`onMarkReturned`). Renamed to
  `onMarkReturn`. A `UiState` field with the same name is fine; only composable parameters count.
- 2026-11-23 — `./gradlew build ktlintCheck` (M11.1) stopped at the first module's ktlint failure,
  so a second new module's violations showed only on the next run. `ktlintFormat` on every new
  module first, or `--continue`, shows them all in one run.
- 2026-11-23 — A background Bash call (M11.3) that ran `gradlew build` into a log and then grepped it
  reported exit code 0, though the build had failed: the code was grep's. Read the log for
  `BUILD FAILED`.
- 2026-11-23 — `adb shell am broadcast -q` (M11.8) failed with "Unknown option: -q" on API 36: `am broadcast` has no quiet flag; drop it and tail the output.
- 2026-11-23 — `../wallosmobile` (M11.11, named in `CLAUDE.md` and plan §4) did not exist: the
  checkout is `../Wallosmobile`, and the path is case-sensitive on Linux.
- 2026-11-23 — ktlint `compose:lambda-param-in-effect` (M11.11) failed `ktlintFormat` for a
  lambda parameter used inside `LaunchedEffect(Unit)` that sets `LocalTopBarConfig`. Fixed with
  `rememberUpdatedState`. Every screen M11.12–M11.14 moves onto the shell bar hits the same rule.
- 2026-11-23 — `am kill` (M11.11) right after `KEYCODE_HOME` left the process alive (`pidof`
  still printed a pid), as the skill warns. A 5 s wait before `am kill` worked.
- 2026-11-24 — `koil36` (M11.12), started from the sandboxed Bash and resumed from its snapshot,
  reached the internet but not `10.0.2.2:8290` (`nc` timed out from shell and app UID; the host
  `curl` answered 200). The first screens had loaded. A cold start (`-no-snapshot-load`) with the
  sandbox off fixed it.
- 2026-11-24 — `ktlintFormat` (M11.13) did not remove imports that a scripted edit left unused
  (`DropdownMenu`, `IconButton`, `TopAppBar`); a name-match script did, but it also dropped
  `getValue`/`setValue`, which `by` delegation needs without naming them. Put those two back.
- 2026-11-24 — `find ~/.gradle/caches -name "grappim-kit-uikit*0.1.9*sources*.jar"` (M11.14) found
  nothing, so the `unzip` after it failed. The kit source was readable in the local
  `../grappim-kit` checkout instead (`uikit/src/commonMain/.../topbar/`).
- 2026-11-25 — (M12.4) Again no `grappim-kit-uikit` 0.1.9 sources jar in the Gradle cache. Guessed from call sites that `TopBarMenuItem` had no `enabled` and wrote that into a comment; `javap` on the cached `uikit-jvm.jar` showed `enabled`. Read the kit API from `../grappim-kit` or `javap`, not from usages.
- 2026-11-25 — (M12.4) A Python `str.replace` in an edit script matched nothing (wrong indent in the needle) and failed silently; a grep after the script caught it.
- 2026-11-25 — (M13 breakdown) A `docker exec ... sh -c` grep chain exited 2 with no output: one `ls` of a missing folder (`src/ApiPlatform`) failed the whole call. Run the probes one per command, or end with `|| true`.
- 2026-11-25 — (M13.3) `./gradlew build` failed once in `:androidApp:packageFdroidDebug` and `packageGplayDebug` (`IncrementalSplitterRunnable`, no cause in the log); the task alone and a second `build` passed with no change.
- 2026-11-25 — (M13.4) The web `/history` page returned an empty table with no query: it lists rows only with its filter params set.
- 2026-11-25 — (M13.4) A curl post of the web add-item form gave 500 with nothing in `docker logs`; the cause (`json_decode` of a missing `item[tags]`) was only in the container's `var/log` file.
- 2026-11-25 — (M14.8) `javap` on `koin-annotations-jvm-4.2.2.jar` under `~/.gradle/caches/*/transforms/` found no classes: that copy held only `META-INF`. The `-sources.jar` under `caches/modules-2/` had the annotation source.
- 2026-11-26 — (M14.11) ktlint `compose:parameter-naming` failed `ktlintCheck` for a new `@Composable` parameter `onErrorShown` (past tense); renamed to `onErrorDismiss`. Second time (M10.5).
- 2026-11-26 — (M14.11) `ktlintCheck` passed with about 40 unused imports left by moving code out of three files: no gate here reports them. A script that drops imports whose name the file never uses found them.
- 2026-11-26 — (M14.12) `ffmpeg -vf crop=1:1:x:y` failed on a JPEG ("Invalid too big or non positive size"): a 1x1 crop is below the yuv420 chroma size. `crop=2:2:x:y,scale=1:1` worked.
- 2026-11-26 — (M14.13) `docker logs --since 1m` after `docker restart` of the proxy front still showed the baseline run's 401s next to the new 200s; the old log survives a restart. The per-line timestamps split them.
- 2026-11-29 — (M14.16) `ui.py tap Delete 1` on an open loan delete dialog found only 1 "Delete": the dump held only the dialog window, so the confirm was index 0, not the list count plus one.
- 2026-11-30 — (M14.18) A background `build ktlintCheck` run reported exit code 0 while Gradle failed on import order: the code was grep's. Read the log's `BUILD` line, as CLAUDE.md says.
- 2026-11-30 — (M14.18) A Python edit script on `docs/revisit.md` matched but never wrote the file (no `write` call); the follow-up print showed the old text.
- 2026-11-30 — (M14.23) On the API 37.2 AVD the denied app still reached the server: the image ships `RESTRICT_LOCAL_NETWORK` disabled. `am compat enable` for the package turned it on.
- 2026-11-30 — (M14.23) With that override on, `run-as <pkg> nc` timed out to every host, a public one too and with the permission granted, while the app itself connected. The `nc` probe from the skill misreported.
- 2026-11-30 — (M14.23) M4.1's doc said `10.0.2.2` cannot test the local network block and a forwarded `192.168.122.1` must. The reverse was true: the OS blocked only `10.0.2.2` (the connected subnet).
- 2026-11-30 — (M14.23) After `pm revoke` the banner's permission ask did not come back: the revoke kills the process but keeps the task, so the saved "asked" flag returned. `am force-stop` first.
- 2026-12-01 — (M14.28) A pull-to-refresh swipe on the `Books` screen did nothing; that screen has none. Opening an item sent the request instead.
- 2026-12-02 — keytool `-importkeystore -srckeypass` ignores the key password on a PKCS12 store and reported a false "key pass FAILED". A Java `KeyStore.getKey(alias, keyPass)` check was the real test.
- 2026-12-02 — `gh pr edit` failed with a GraphQL "Projects (classic) is being deprecated" error; `gh api -X PATCH repos/.../pulls/<n>` worked.
- 2026-12-04 — Gradle: `assembleGplayDebug` failed twice with "Gradle build daemon has been stopped: stop command received"; a Wallosmobile session was building at the same time and its daemon stops hit this build's daemon.
- 2026-12-04 — adb: `settings put system user_rotation 1` and `wm user-rotation lock 1` did not rotate the API 36 Pixel 9 Pro Fold AVD (stayed ROTATION_0); `adb emu rotate` did.
- 2026-12-10 (M14.4): `ui.py` failed with "more than one device" while another session's emulator ran; it needs `ANDROID_SERIAL`, and `adb -s` in other calls does not reach it.
- 2026-12-10 (M14.4): the Pixel launcher's `grid_control` provider refused `adb shell content` (needs `BIND_WALLPAPER`); themed icons had to be turned on in Wallpaper & style instead.
