# Revisit

Real problems found outside the current task. One entry each, with `file:line` or a link so a
cold session can act on it. Delete an entry when it's fixed.

- 2026-11-14 (M0.2) — Every Kotlin compile prints `Koin compiler plugin: Kotlin 2.4.21 is newer
  than the newest verified version (2.4.20)`. Catalog: `kotlin = "2.4.21"`, `koin-plugin =
  "1.2.3"` (`gradle/libs.versions.toml`). Harmless today; bump `koin-plugin` once a release
  lists 2.4.21 as verified (https://github.com/InsertKoinIO/koin-compiler-plugin/releases).
  Verdict (user, 2026-11-25, M14.1): fix before release, M14.24.
  M14.24 (2026-11-30): the newest release is 1.2.3; it verifies Kotlin up to 2.4.20 only. Bump
  when a release lists 2.4.21.
- 2026-11-15 (M2.5) — Hand-copied UI parts across `ui` modules. M14.10 (`core:ui` `toMessage`,
  `EmptyOrError`) and M14.11 (`core:form`; `core:ui` `DeleteSummary`, `descendantIds`,
  `DeleteDialogs`) moved the shared parts. Two copies are left, outside M14.11's list:
  `NewPhotoViewModel` and `EditPhotoViewModel` (`feature/albums/ui`) copy `NewWishViewModel` and
  `EditWishViewModel` (`feature/wishlists/ui`), and `PhotoFormValues` copies `WishFormValues`.
  `AddItemViewModel.kt` (`feature/items/ui`, `Throwable.toSaveMessage`) is the same mapping as
  `core:form`'s `toSaveMessage` with the `add_item_save_error_*` strings, whose text may differ.
  Verdict (user, 2026-11-25, M14.1) covered M14.10 and M14.11; these two copies need their own.
- 2026-11-17 (M6.6) — The collection screen does not show the collection's own image. Only the
  parent's child row and the collection list show it, as a thumbnail (`CollectionScreen.kt:112`
  puts only `uiState.title` in the top bar). After an edit that sets or replaces the image, the
  edited screen looks the same; the user sees the change only in the parent or the list. Not a
  bug against any step: M2 never asked for it. Decide in M14.1 whether the screen gets a header
  image.
  Verdict (user, 2026-11-25, M14.1): fix before release, M14.26.
  Fixed in M14.26 (2026-11-30): the screen shows the image at the top.
- 2026-12-04 (no step; user, via another session) — Google Play adaptive quality standards,
  from April 2027. Source: the Google Play post of 2026-11-18,
  https://developer.android.com/blog/posts/google-play-adaptive-quality-standards. The linked tier
  pages were not read yet. Only the `gplay` flavor's Play listing is affected; F-Droid is not.
  What Play will require:
  - **Tier 3, "Adaptive ready", is mandatory.** The app fills the display with no letterboxing and
    no compatibility mode. It keeps state (scroll position, typed text) across rotation,
    fold/unfold, resize and multi-window. An app below Tier 3 can't publish or update on Play.
  - **3 foldable screenshots** on the Play listing, next to the phone screenshots. M14.3 asks only
    for phone screenshots (`docs/CHECKLIST.md`, M14.3).
  - **Target API 37** for new apps and updates, from August 2027. This app already meets it:
    `targetSdk = "37"` (`gradle/libs.versions.toml`).
  - Tier 2 "Adaptive optimized" and Tier 1 "Adaptive differentiated" are optional, for Play badges.
  Known gaps: the app has phone layouts only. No code reads a window size class, and no screen has
  a list-detail or other multi-pane layout (no `WindowSizeClass`, `ListDetailPaneScaffold` or
  `NavigationSuiteScaffold` in the source, 2026-12-04). That is a Tier 2 gap, not a Tier 3
  blocker. The manifest does not lock the orientation. Tier 3 state keeping was not checked on
  device.
  What to do:
  1. Read the checklists:
     [Tier 3](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-3) and
     [Tier 2](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2).
  2. Test against Tier 3 on a tablet AVD and a foldable AVD. On each main screen, do rotation,
     fold/unfold, resize and multi-window, and check that scroll position and typed text stay.
  3. Capture the foldable screenshots (folded and unfolded) for the Play listing.
  Trigger: before April 2027. Any Play release after that date is blocked until Tier 3 passes.
  Investigation (2026-12-04): `docs/issues/2026-12-04-play-adaptive-quality.md`. The tested Tier 3
  checks pass on a foldable and a tablet AVD; split screen and external input are not tested yet.
  A fix plan waits for the user's decision.
