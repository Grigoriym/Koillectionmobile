# 2026-12-04 — Google Play adaptive quality standards (Tier 3 from April 2027)

**Status:** Awaiting decision
**Link:** https://developer.android.com/blog/posts/google-play-adaptive-quality-standards
**Updated:** 2026-12-04

## Report

From `docs/revisit.md` (entry 2026-12-04). Google Play's post of 2026-11-18 says:

- **April 2027:** "Baseline Tier 3 adaptive quality support takes effect for standard
  applications." An app below Tier 3 "will no longer be able to publish or update on Google Play,
  and may have reduced visibility on the store." Existing apps that are not updated stay
  downloadable. New apps and updates also need **3 foldable screenshots** next to the 2 phone
  screenshots.
- **August 2027:** new apps and updates target API 37.
- Tier 2 and Tier 1 are optional for now. They give a Play badge. The post says Play "will
  progressively expand" to them.

Scope: only the `gplay` flavor goes to Play. The `fdroid` flavor is not affected.

The post does not say how Play checks Tier 3 (review, automatic test, or self-declaration). It
names no exemption for phone-only apps.

## The checklists

Tier 3 ("Adaptive ready"):
https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-3. The items that
apply to this app:

| ID | Requirement, short |
|---|---|
| T-Config_Orientation | Fill the window, no letterboxing, no compatibility mode, content fits, in portrait, landscape, multi-window and on an unfolded foldable. |
| T-Config_State | Keep scroll position and typed text across rotation, fold/unfold and multi-window resize. |
| T-Config_Combinations | The same after a combination of these changes. |
| T-Multi-Window_Functionality | Fully usable in multi-window, at every size. |
| T-Multi-Window_Focus / _Resources | Keep updating when not focused; give back the camera or microphone. |
| T-Camera_Preview | Camera preview correct in every state. |
| T-Keyboard_Input | Text entry with an external keyboard; connect and disconnect without a relaunch. |
| T-Mouse_Trackpad_Basic, T-Stylus_Basic, T-Stylus_Text_Input | Click, select, scroll with a mouse; stylus input. |

The page says to test on a large screen (sw ≥ 600 dp), including the "Foldable (1:1 inner
display)" and "Foldable (4:3 inner display)" emulators, on API 31 or higher.

Tier 2 ("Adaptive optimized"):
https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2. Layouts adapt by
window size class (navigation rail, list-detail, more grid columns). Text fields, buttons and
sheets are not full width on a large screen. Keyboard navigation and shortcuts, hover states,
right-click menus.

## Findings

### Code

- **No letterboxing trigger.** The manifest has no `screenOrientation`, `resizeableActivity`,
  `maxAspectRatio`, `minAspectRatio` or `configChanges`
  (`androidApp/src/main/AndroidManifest.xml:20-28`; `androidApp/src/gplay/AndroidManifest.xml` adds
  only a `meta-data`). No Kotlin code sets `requestedOrientation` (grep, 2026-12-04). There is one
  activity, `MainActivity`, a `ComponentActivity`
  (`androidApp/src/main/kotlin/com/grappim/koillectionmobile/MainActivity.kt:10`). With no
  `configChanges`, every rotation, fold or resize recreates the activity. The tests below use that
  path.
- **Screen state lives in ViewModels.** Text, chips and dialogs are fields of each screen's
  `uiState`. Only four `remember { mutableStateOf(...) }` hold UI state outside a ViewModel. Three
  are a dropdown menu's `isExpanded` (`EditCollectionScreen.kt:127`, `ItemFormParts.kt:242`,
  `TemplateFormScreen.kt:350`). One is a value that is computed again on resume
  (`LocalNetworkPermissionRequest.android.kt:59`). An open dropdown menu closes on rotation. Tier 3
  does not name that case.
- **Scroll state** is the default `LazyListState` or `ScrollState`. Both are saved with
  `rememberSaveable`.
- **Camera:** the app does not show its own preview. "Take photo" starts the system camera with
  `ActivityResultContracts.TakePicture` (`core/photos/.../PhotoSources.android.kt:50`).
  T-Camera_Preview then concerns the camera app, not this app. The pending camera URI is in saved
  state (`PhotoSources.android.kt:40`).
- **Multi-resume:** the app has no media, live updates or microphone. T-Multi-Window_Focus and
  T-Multi-Window_Resources have nothing to test (inference from the code).

### Emulator (2026-12-04)

Build: `gplayDebug` from `dev` at `b721a0a`. Backend: the local test instance. Two AVDs, both
API 36 `x86_64`:

- **Foldable:** Pixel 9 Pro Fold profile, inner display 2076x2152 (near 1:1), outer 1080x2424.
- **Tablet:** Pixel Tablet profile, 2560x1600.

| Check | Screen | Result |
|---|---|---|
| Fills the window | Collections, Books, item, Add item, login | Pass. `dumpsys window`: `areBoundsLetterboxed=false`, `isLetterboxRunning=false`. |
| Rotation keeps scroll | Books, after 3 swipes (foldable and tablet) | Pass. Same first rows, same bounds. |
| Rotation keeps scroll | Item "Brömseshof", after 2 swipes | Pass. The same rows are at the top. They moved 149 px down because the cover image is `ContentScale.FillWidth` (`ItemScreen.kt:264-266`) and grows with the width. |
| Fold, then unfold, keeps scroll | Books | Pass. |
| Typed text and a chip survive rotation | Add item: Name, one field row (Label, Value), the "Drama" tag chip | Pass. |
| The same after fold, then unfold | Add item | Pass. |
| Resize in a free-form window | Add item, at 1004x1784, 800x1400, 1800x800 | Pass. Text and chip kept. In the 800 px-high window the chips are below the fold, and a scroll shows them. |
| Content fits on the outer display | Books, Add item | Pass. |
| Split screen | — | **Not tested.** `am start --windowingMode 6` and WMShell `moveToSideStage` did not start a split on this image. |
| External keyboard, mouse, stylus | — | **Not tested.** |

Test steps used (for a repeat): rotate with `adb emu rotate`; `wm user-rotation` and
`settings put system user_rotation` did not rotate this AVD. Fold with `adb emu fold`, unfold
with `adb emu unfold`. A fold locks the screen: send `KEYCODE_WAKEUP`, then key 82. Free-form:
`settings put global enable_freeform_support 1`, `am start --windowingMode 5 -n <activity>`, then
`am task resize <taskId> l t r b`. `screencap` on the foldable needs
`-d <id from dumpsys SurfaceFlinger --display-id>`.

### Tier 2 gaps (optional; for the badge only)

- No code reads a window size class. No screen has a list-detail or multi-pane layout. There is no
  `WindowSizeClass`, `ListDetailPaneScaffold` or `NavigationSuiteScaffold` in the source.
- Navigation is a modal drawer (`AuthenticatedMainScreen.kt:51`, `DrawerWidget` from
  `grappim-kit-uikit`). Tier 2 wants a navigation rail on a large screen.
- Text fields fill the width. On the unfolded foldable, the login fields are 2000 px wide
  (`LoginScreen.kt:111,132,145`). The Add item fields and the item screen's rows also fill the
  width.
- The item cover image fills the width (`ItemScreen.kt:264-266`). On the unfolded foldable it
  fills the whole first screen, and the fields start below it.
- Keyboard navigation, shortcuts and hover states: not checked.

### Play listing

- M14.3 asks for phone screenshots only (`docs/CHECKLIST.md`, M14.3). From April 2027 an update
  also needs 3 foldable screenshots: an unfolded 1:1, an unfolded 4:3, and a folded outer-display
  10:16 portrait. The Pixel 9 Pro Fold AVD gives the 1:1 and the outer one. This `avdmanager` lists
  no "Foldable (4:3 inner display)" profile. The 4:3 shot needs a newer emulator profile, or a
  generic foldable profile with a 4:3 inner display ("7.6in Foldable" or "8in Foldable", not
  checked).
- Target API 37: met. `targetSdk = "37"` (`gradle/libs.versions.toml:11`).

## Root cause

No defect. The app is a single resizable activity with no orientation lock. Its screen state is
in ViewModels and its scroll state in saveable state. On the paths tested, it already meets the
Tier 3 items that a config change can break. Split screen and external input devices are not yet
tested.

## Impact

If nothing is done and split screen or keyboard input fails a Play check, the first Play update
after April 2027 is blocked. The F-Droid build is not affected. The code gives no reason to expect
such a failure: split screen sends the same config change as the tested free-form resize
(inference).

## Open questions

1. How does Play check Tier 3: a reviewer, a pre-launch report, or a form in Play Console? The post
   does not say. This decides how much proof to keep.
2. Split screen: test it by hand in the emulator window (drag from Recents), or on a real foldable
   if the user has one.
3. Does the user want the Tier 2 badge? Tier 2 is the only part with real work.

## Options

**A. Tier 3 only: finish the check, add the screenshots (recommended).**
- Changes: no code. One manual pass, plus the screenshots.
- Pros: meets the April 2027 rule with the least work. The code already passes the tested checks.
- Cons: phone layouts on a big screen stay as they are, wide and sparse. No badge. When Play adds
  Tier 2 to the rule, the work comes back.
- Risk: low. Blast radius: none in code.

**B. A plus Tier 2 layouts.**
- Changes: window size classes, a navigation rail, list-detail for collection → item, a maximum
  width for forms and the login screen, a smaller cover image on wide screens.
- Pros: the app looks right on a tablet and an unfolded foldable. Ready for the badge, and for a
  later Play rule.
- Cons: large. It touches the navigation (`MainNavHost.kt:91`, the drawer) and about 30 screens.
  Two-pane navigation brings new back-stack cases to test. Not needed for April 2027.
- Risk: medium. Blast radius: every screen and the navigation.

**C. Do nothing now.**
- Pros: no work before the user's first release.
- Cons: the foldable screenshots are still needed for any update after April 2027, and the split
  screen check stays open.

## Proposed parts (for option A; each one can be checked on its own)

1. **Split screen and external input check** (small, no code). In the emulator window, put the app
   in split screen next to Settings. On Books, Add item and Edit item, scroll and type, then move
   the divider and rotate. Check that text and scroll stay. Connect the host keyboard (the
   emulator passes it through) and type in Add item. Verify: write the results in the table above.
2. **Sweep of the remaining forms** (small, no code). Rotate and fold with typed text on Edit
   item, New collection, Edit collection, the wishlist, album, template, choice list and loan
   forms, search, and login. Verify: the same as T-Config_State above, one row per screen.
3. **Foldable screenshots in M14.3** (small, docs). Add the 3 foldable screenshots to M14.3's list
   and to `fastlane/metadata/android/en-US/`. Find a 4:3 foldable profile first. Verify: the user
   approves them, as for the phone screenshots.
4. **Regression guard** (optional, small). A recorded checklist in `docs/EMULATOR_TESTING.md`
   with the commands above, so the check can run again before each Play release. No test code:
   these checks need a device.

Option B's parts would come after these, as a separate plan, if the user wants the badge.

## Decision

(Waiting for the user.)
