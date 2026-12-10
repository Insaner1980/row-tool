# RowTool visual alignment with KnitTools — implementation plan

**Goal.** Make RowTool recognizable as the smaller app in the KnitTools family. Apply the family typography, colors and control styling to the screens and actions that RowTool already has.

**Handoff.** This is an implementation brief for a new chat working in `C:\Dev\RowTool`. The six tasks and acceptance checks below are the deliverable. The previous review compared source code, packaged assets and existing KnitTools screenshots. It did not produce an updated RowTool build or a Samsung screenshot. All implementation and device checks in this document are pending.

**Design reference.** Read sections 1–7 of `C:\Dev\KnitTools\KNITTOOLS-VISUAL-STYLE.md` as a reference for appearance. In the existing gallery at `C:\Dev\KnitTools\reports\knittools-pixel9-kuvagalleria-2026-11-23\fi\100`, inspect `01-projects/01-projects.png`, `06-counter/01-counter.png` and `05-settings/01-settings.png`. The plain background behind the main count, the subdued project cards and the stronger selected theme segment are particularly relevant. The reference describes a larger app. Only the RowTool elements identified below are in scope.

## User decisions and implementation boundaries

- **The RowTool logo is protected.** Keep the original files, lettering, colors, proportions, launcher artwork, monochrome icon, launch backgrounds, splash drawable and reveal animation. This applies to both repository-root artwork and packaged resources. A change to widget colors must use widget-specific resources.
- **Style existing elements only.** Keep the current screen inventory, navigation, actions, data, settings, translations and gestures. Use the current icons and the three button images that RowTool already ships. The font files and their license are the intended typography change.
- Exclude KnitTools-only artwork and UI such as stitched icons, project thumbnails, fabric textures, a Continue card, navigation tabs, a step multiplier, additional repeat controls and decorative badges. Keep existing empty states, menus and sections. A rounded background may style an existing control. It must not become another control or introduce another label.
- **Device testing uses the physical Samsung only.** The review identified a Galaxy A13, model `SM_A135F`, serial `RF8T30MZSHY`, running API 34. Verify the device again before deployment. Leave any emulator and other users’ processes alone.
- Follow the current repository instructions. Inspect the branch and working tree before editing. Preserve unrelated work. Commit and push require separate user requests. The user handles pull requests manually.

## Starting point

The reviewed RowTool revision was `5e39ec9`. Recheck the named components if HEAD has moved. This is a single Android application module with Kotlin, Jetpack Compose Material 3 and a Glance app widget. At review time the app used compile/target SDK 37, minimum SDK 29, Compose BOM `2026.09.00` and Glance `1.2.0`. Use the existing wrapper, version catalog and dependencies.

Source paths below use `UI` for `app/src/main/java/com/finnvek/rowtool/ui`, `WIDGET` for `app/src/main/java/com/finnvek/rowtool/widget` and `RES` for `app/src/main/res`. Test classes live under the matching package in `app/src/test` or `app/src/androidTest`. These abbreviations describe file locations only.

Before editing, read `UI/theme`, the six named component groups and their current tests. Report the observed baseline, intended edits and validation briefly in chat. The core light/dark page colors, 8/12/16 dp shape scale, existing type sizes and main counter button dimensions already match the family. The three installed counter WebPs matched the corresponding KnitTools files byte for byte. Work from those assets directly.

## 1. Typography and project names

**Owners** — `UI/theme/Type.kt`, `UI/screens/counter/CounterScreen.kt`, `RES/font` and the packaged font license.

- [ ] Copy the five static `barlow_semi_condensed_*.ttf` files from `C:\Dev\KnitTools\app\src\main\res\font`. Map `regular`, `medium`, `semibold`, `bold` and `extrabold` to weights 400, 500, 600, 700 and 800. Copy `app/src/main/assets/licenses/barlow_semi_condensed_ofl.txt` from KnitTools to the corresponding RowTool assets path with its copyright notice intact.
- [ ] Replace the variable Outfit registration in `Type.kt` with the static faces. Retain the existing optional-local loading and same-weight device sans-serif fallback order. Remove the Outfit variation-axis configuration. Retain the fifteen existing Material text roles, sizes, weights and tracking. Search for `R.font.outfit` and XML references before removing the superseded bundled font. Glance and launcher XML text continue using platform-supported fonts.
- [ ] In the counter app bar, render `project.name` as entered. Keep the current heading semantics, bold title, single-line overflow handling and actions. Preserve locale-aware uppercase conversion for actual section labels in `UI/RowToolSectionHeadingText.kt`. Preserve localized count formatting, tabular numerals, count editing and the existing responsive type sizing.
- [ ] Change the Turkish title test in `CounterScreenContentTest` to assert that `inci` is displayed exactly as entered and still has heading semantics. Keep the separate locale-specific section-capitalization tests. Search instrumented tests for `uppercase(` and uppercase title literals, including `CounterReadiness.kt`, `CopySetupFlowTest.kt`, navigation tests and `WidgetHostTest.kt`. Match the original fixture name **on the counter heading** when list rows or an editor can display the same name. Preserve route, selected-project and callback assertions.

**Accept when** a mixed-case project such as “Sunday Socks” reads the same in the list and counter header, localized section labels retain their intended casing, and a six-digit localized count fits the counter’s supported widths and font scales.

## 2. Shared colors, section labels and dialog actions

**Owners** — `UI/theme/Color.kt`, `UI/theme/Theme.kt`, `UI/RowToolSectionHeadingText.kt`, `UI/RowToolDialogActionColors.kt` and `UI/RowToolConfirmationDialog.kt`. Follow the action-color helper into its callers before changing it.

| Use | Light | Dark |
| --- | --- | --- |
| Existing page background | `#E8E4D0` | `#1E1E12` |
| Project card | `#D6D0B8` | `#3A3A2A` |
| Background behind the project creation control | `#C4D9D0` | `#1A2E2B` |
| Section label on the page | `#7F5452` | `#B8908F` |
| Orange text on the page and target-progress fill | `#9A3F00` | `#E8823A` |
| Filled primary control / text on it | `#C45100` / white | `#C45100` / white |
| Input fill in editors | `#F3F0E3` | `#454535` |

- [ ] Supply only the missing color roles that the following tasks consume. Resolve them from the **active RowTool theme**, including an explicit app theme overriding Android’s system theme. Keep the Material scheme’s existing error colors and deliberate dialog-surface contrast adjustments. Reuse existing roles for neutral text, surface variants and outlines.
- [ ] Use the muted rose for existing page section labels. Retain `labelSmall`, its tracking, local uppercase conversion and any existing heading semantics. Use the text color assigned to a surface consistently in light and dark modes.
- [ ] Distinguish the two roles currently sharing `ordinaryDialogActionColors()`. A non-destructive confirm, Save or Apply gets an accessible orange accent. Cancel, dismiss and other secondary actions use `onSurfaceVariant`. Map each caller by what its callback does. Shared confirmation dialogs, the project and counter editors, reminders, notes, language settings, copy setup and the custom replacement-import dialog all have relevant call sites. Retain error-container styling for existing destructive actions and the current classification of reset/archive. Let disabled controls retain disabled feedback.
- [ ] Check the color behind each small label, including any tonal elevation. The guide’s page-orange text gives approximately **5.33:1** on the light page and **6.15:1** on the dark page. On the project cards those same pairs give only **4.40:1** and **4.23:1**. Use normal `onSurface` for card content. For orange confirm text on a darker light dialog or a lighter dark dialog, start with `#803400` in Light and `#FFAE75` in Dark. These are proposed RowTool contrast adaptations. Verify the rendered pair at **4.5:1 or better** for normal enabled text. Do not assign a single orange to every surface.
- [ ] Extend the relevant assertions in `ThemeTest` and `DialogReadabilityTest`. The latter currently expects the secondary color on ordinary actions and the count field. Assert the intended new color **and actual contrast on its own background**. Preserve checks for error text, focus, input selection, disabled Save, dismissal and destructive confirmation.

**Accept when** the page titles and section labels have distinct roles, Save and Cancel are visually distinguishable, and ordinary, error and destructive text remain readable on their actual surfaces in both themes.

## 3. Project list and its existing creation actions

**Owner** — `UI/screens/projects/ProjectsScreen.kt`. Reference the regular project cards and the create control in the KnitTools Projects screenshot. Use RowTool’s current row content.

- [ ] Give each active or expanded archived project row a flat card surface with 16 dp corners, zero elevation and the card colors from task 2. Use approximately 16 dp list side margins, 10 dp between cards and 12–16 dp internal padding. Limit this spacing edit to the list. Remove the divider immediately associated with each newly separated card. Keep the active section and expandable archive header as separate elements.
- [ ] Use Barlow Semi Condensed at 18 sp, semibold, for the project name. Keep its current two-line allowance. Give the existing count a readable `onSurface` emphasis and use `onSurfaceVariant` for supporting target, repeat and archive information. Preserve the current content-width cap and wrapping. Keep the overflow action at the trailing edge with its existing independent hit target.
- [ ] In a nonempty library, apply the petrol background to the existing circular New project control. Keep its 64 dp orange plus artwork inside the existing 72 dp target. Keep the accessible New project description and image-only visible treatment. In the empty library, keep the existing single labeled creation button and style it as a filled primary action. Loading must not briefly expose either creation path.
- [ ] Preserve row IDs/keys, click ownership, semantics and archive behavior. The active card opens the correct project once. The archived card body remains inactive and its overflow actions remain usable. Retain bottom clearance for the floating plus and keep the final row reachable.
- [ ] Run `ProjectsScreenContentTest`, particularly `nonemptyLibraryHasOneLabelledImageCreationAction`, `activeMenuKeepsItsProjectIdentityWhenRowsReorder` and `narrowRowGrowsWithLargeTextAndKeepsOptionalMetadata`. Use the existing empty, loading, active and expanded archive fixtures. Check a long project name with target and repeat information on Samsung.

**Accept when** names and counts are easy to scan as a list, all existing row actions have their original targets, and each library state offers its existing number of creation actions.

## 4. Main counter, target, repeat and additional counters

**Owners** — `UI/screens/counter/CounterScreen.kt` and `AdditionalCountersSection.kt` in the same directory. Read `CounterButtonLayout.kt`, `CounterImageButton.kt` and `UI/theme/RowToolDimens.kt` as the reference for the main controls.

- [ ] Keep the editable number dominant on the page background. Preserve the main count’s existing sizing logic, the green minus on the left, orange plus on the right and mustard Undo underneath. Their nominal artwork sizes are 123, 125 and 92 dp. The main pair uses 144 dp touch slots and an optical 1 dp offset on minus. Preserve the current press response, disabled behavior and accessibility descriptions.
- [ ] Style the existing target bar as a continuous 4 dp rounded track, `onSurface` at 10% for the track and the readable orange for the fill. Use the current fraction and conditional visibility. Keep its progress semantics, target/reached text and maximum width. If replacing the Material indicator with drawing, explicitly retain its determinate progress range, including 0 and 1.
- [ ] Give the existing tappable repeat summary a quiet tonal background, rounded ends and roughly 16 dp horizontal padding. Use a minimum 48 dp target, grow vertically for wrapping, and keep the existing conditional start/completed lines readable. Keep the original editor callback and the current ordering of unit, count, target, repeat and main controls. The pill has one action.
- [ ] For existing **manual additional counters**, keep the current decrement and increment callbacks and order. Give these secondary controls flat circular faces around 42 dp inside the current 56 dp touch slots. Render the familiar minus and plus symbols already used by RowTool, using `onSurfaceVariant` for minus and the primary accent for plus. A circular border and subdued disabled state are sufficient. Use existing glyphs or simple Compose strokes, with no new icon resource. Preserve wrapping of the name, count and controls. A counter that follows the main count keeps its existing readout and menu.
- [ ] Use `CounterScreenContentTest`, `CounterImageButtonTest`, `AdditionalCountersUiTest` and the existing repeat editor tests. Check zero, maximum, disabled Undo, target reached, shifted repeat start, completed repeats, manual and following counters. Inspect count and control fit at the four configurations below. The existing hero test already exercises 320 and 400 dp, 100% and 200%, both themes and 0/999999.

**Accept when** the main controls remain recognizable and easy to hit, supplemental controls read as secondary, and styling changes neither a count delta nor the action opened by the repeat summary.

## 5. Settings, editor fields and notes

**Owners** — `UI/screens/settings/SettingsScreen.kt`, `UI/screens/projects/ProjectEditorDialog.kt`, `UI/screens/counter/EditorTextFieldColors.kt`, the existing counter/reminder editor callers and `UI/screens/note/NoteEditorScreen.kt`. Inspect `UI/EditorDialogFrame.kt` for existing width and keyboard behavior.

- [ ] Replace the three theme-radio presentations with one segmented group in the existing Appearance section. Use the existing localized Light, Dark and System options, in that reference order. Bind selection solely to `preferences.themeMode` and dispatch each existing `actions.onThemeMode` callback once. Keep the stored default and the meaning of System. Preserve radio roles, selection state and one accessible click target per choice. The nearby language setting can also say “System” and must remain independently identifiable.
- [ ] Use a 6 dp inset on a `surfaceVariant` track, filled primary for the selected segment and `onPrimary` for its text. Use `onSurfaceVariant` for inactive labels. Keep a minimum height of 48 dp for each option. In regular width, give the three options equal space and round the track ends. When available width or large text prevents the full labels from fitting, use the same group in a stacked layout with 16 dp outer and 12 dp inner corners. Keep selection visible and all three names readable.
- [ ] Unify the appearance of current project name/number fields, the count editor, the repeat fields reused from the project editor, additional-counter fields and reminder message/count fields. Use the input fill from task 2, a 14 dp radius, a quiet 1 dp idle outline and a 2 dp focused outline in `primaryContainer`. The focus outline and cursor may be orange. Use a readable foreground for the label. Ensure one outline is drawn. Preserve existing labels, validation messages, selection, keyboard actions, line limits, enabled states, draft handling and keyboard insets. Express error state with the current readable error roles and supporting text.
- [ ] Reuse the common field-color functions for fields that already share them. Check direct `TextField` and `OutlinedTextField` users as well. In the full-screen note editor, give the current multiline writing area a quiet surface, `bodyLarge` text and a restrained outline. Preserve its label, minimum eight lines, read-only state, attachment option, count metadata and keyboard-accessible Save. Other simple surfaces such as History inherit the shared typography.
- [ ] Exercise `SettingsScreenContentTest` in English and Finnish for the “System” scope and in its existing long-label scenarios. Use `ProjectEditorDialogTest`, `DialogReadabilityTest`, `ReminderUiTest` and `ProjectNoteUiTest` for the affected fields. Verify invalid input, focus, keyboard-visible Save and cancel/discard through the existing entry points. Reuse fixture-backed tests as described in the Samsung section.

**Accept when** exactly one theme is visibly selected, long translations wrap legibly, every field shows its label and focus, and valid/invalid input and existing save/cancel flows behave as before.

## 6. Home-screen widget and picker previews

**Owners** — `WIDGET/CounterWidget.kt`, `RES/layout/widget_preview.xml` and `RES/drawable-nodpi/widget_preview.png`. The fallback views are `RES/layout/widget_loading.xml` and `RES/layout/widget_error.xml`.

- [ ] In `WidgetLayout`, use the family widget background `#D2CDB5` in Light and `#2E2E20` in Dark. Use `#2E2A1E` / `#E8E4D0` for the count and project title and `#4C4634` / `#B8B4A0` for supporting text. Use the existing `widgetColor` resolution so explicit app theme and System keep working. Preserve Glance’s platform font fallback and the established widget dimensions and row order.
- [ ] In `WidgetCountButton`, replace the visible text minus/plus with `R.drawable.counter_minus_button` and `R.drawable.counter_plus_button`. Use resource-backed Glance images, original colors and aspect ratio, around 44 dp artwork within each existing 56 dp high slot. Keep the entire current click target, including its width. Supply exactly one localized accessible name per action. Visually subdue inactive images while preserving the existing inactive click behavior. Keep existing intent construction, widget ID, binding token, operation, configuration, reminder and retry handling.
- [ ] Update the Android 12+ picker XML to show the same sample content, color hierarchy and two resource-backed button images. Use launcher-compatible RemoteViews widgets. The static preview images are illustrative. Preserve the existing edit glyph and its description, and avoid duplicate announcements. Give loading/error XML matching day/night colors through widget-specific resources in `RES/values/colors.xml` and `RES/values-night/colors.xml`. These platform layouts resolve from host configuration before the live app preference is available.
- [ ] Regenerate the existing 560 × 560 `widget_preview.png` from the updated light sample layout at a square viewport, preserving the sample name/count and excluding phone chrome or personal data. Inspect the resulting bitmap. Both provider XML variants already reference this PNG and API 31+ additionally references the XML preview. Keep those links and the existing 280 × 280 dp minimum widget size.
- [ ] Run the host-side `WidgetLayoutTest` for real action names, targets and inactive states. Update `WidgetPreviewTest` to check the two new image views/resources in the inflated sample instead of the removed combined text line. In `WidgetHostTest.minimumHostedLayoutFitsLongNameMaximumCountAndBothThemes`, locate the two actual controls by their localized action descriptions instead of literal plus/minus TextViews. Retain the count, clipping, touch bounds and 48 dp assertions. See the data-preservation restriction below before executing this class.

**Accept when** the live widget and both picker representations show the same recognizable controls, a screen reader identifies each live action once, and an action still addresses its original widget/project binding.

## Verification on Windows and the physical Samsung

### Build and targeted checks

- [ ] Use the repository wrapper from `C:\Dev\RowTool`. With limited RAM, run Gradle invocations sequentially, request one worker and use a single-use daemon. Check available memory before building. The project declares a 3 GB Gradle heap. Use the project’s supported JDK 21 installation. Report any real resource/build blocker.
- [ ] Build and run the affected local tests. These commands are for the implementation chat.

```powershell
.\gradlew.bat --no-daemon --max-workers=1 :app:testDebugUnitTest --tests 'com.finnvek.rowtool.ui.theme.ThemeTest' --tests 'com.finnvek.rowtool.widget.WidgetLayoutTest'
.\gradlew.bat --no-daemon --max-workers=1 :app:assembleDebug :app:assembleDebugAndroidTest
```

- [ ] Run the project-required checks applicable to the final patch, including debug lint on the changed Android resources. A successful APK build proves compilation. Keep device and contrast results separately identifiable.

### Samsung installation and data preservation

- [ ] Run `adb devices -l` and verify that the selected serial is the authorized Samsung. Check existing installation and instrumentation before installing anything. Pin **every** device command to that serial, including installation and test commands. Do not use automatic multi-device Gradle deployment.

```powershell
$samsungSerial = 'RF8T30MZSHY'
adb -s $samsungSerial shell getprop ro.product.model
adb -s $samsungSerial shell pm path com.finnvek.rowtool
adb -s $samsungSerial shell wm size
adb -s $samsungSerial shell wm density
adb -s $samsungSerial shell settings get system font_scale
```

- [ ] Deploy compatible debug and test APKs only to the verified Samsung. On an existing installation, preserve its data and verify package/signature compatibility. If installation conflicts, record it. Never resolve it by uninstalling the user's app, clearing its data or forcing a downgrade.
- [ ] **Select instrumented tests individually.** `PrepareApplicationStateRule` and `WidgetHostTest.prepare()` clear the target application’s database. Audit each selected fixture for database resets, locale/theme writes and launcher changes. Use in-memory or screen-content fixtures on a phone with user data. Restrict database-clearing cases to a positively identified disposable test installation or isolated Android user on the same Samsung. Otherwise verify those surfaces manually using task-owned sample data and report the instrumented cases skipped. No blanket instrumentation run on a personal installation.
- [ ] Example for a fixture-backed counter layout test after installing both APKs. Check the runner with `pm list instrumentation`. Check the number of tests actually executed, including parameterized cases or skips.

```powershell
adb -s $samsungSerial shell pm list instrumentation
adb -s $samsungSerial shell am instrument -w -e class 'com.finnvek.rowtool.ui.screens.counter.CounterScreenContentTest#heroFitsNarrowAndPhoneWidthsWithLargeTextInBothThemes' com.finnvek.rowtool.test/androidx.test.runner.AndroidJUnitRunner
```

### Visual acceptance matrix

Run all four configurations in **both Light and Dark**. Check System selection separately. Record whether each result came from the full app on the Samsung, a Samsung-hosted Compose fixture, the actual launcher or a host-side test.

| Width available to content | Font scale | What this isolates |
| --- | --- | --- |
| Normal Samsung phone width | 100% | Ordinary appearance and visual comparison |
| 320 dp | 100% | Compact width and independent touch targets |
| Normal Samsung phone width | 200% | Text growth and vertical reflow |
| 320 dp | 200% | Combined narrow/large-text behavior |

- [ ] Prefer the current physical configuration for the live app and existing Compose test fixtures for controlled sizes on that same device. Establish actual layout bounds in dp. A `Box(width = 400.dp)` on a narrower physical parent can be constrained below 400 dp. If live display overrides are needed, record original size, density, font scale and override presence, then restore those exact values in teardown. For live widget checks, record actual launcher widget bounds. A Compose constraint does not resize a launcher widget.
- [ ] Inspect Projects with zero projects, a long active name and an expanded archive. Inspect Counter with targets, repeats, additional counters, two count limits and Undo disabled/enabled. Inspect Settings with all three choices and a long localized label. Open a number editor in valid/error states and a multiline note with the keyboard visible. Check the widget picker preview and the configured widget at its supported minimum, plus day/night presentation where the host allows it.
- [ ] Verify no new actions, routes, labels, icons or artwork appeared. Confirm the current logo, splash/launcher resources and three packaged counter WebPs against their starting versions. Inspect the scoped diff, including untracked resources. Preserve existing uncommitted work.
- [ ] Close task-owned capture sessions, stop temporary build/helper processes, restore device/app preferences changed for the check and remove only task-owned disposable fixtures and outputs. Report the implementation, actual test results and any unverified combinations. Stop after local verification unless the user separately requests a Git action.
