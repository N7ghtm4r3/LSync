This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM).

For CI, automatic releases and required activation settings, see [the release pipeline](.github/RELEASING.md).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Shared frontend state tests live in
`shared/src/commonTest/kotlin/com/tecknobit/lsync/ui/screens/home/filters`.
`PreviousLSyncFiltersTest` verifies nine behaviors:

- Replacing the device query preserves the selected type and time range.
- Selecting the device type preserves the query and time range.
- Selecting the time range preserves the query and device type.
- Clearing the query preserves both selected filters.
- Resetting both filters to `All` preserves the query.
- Reapplying the same values does not request another history refresh.
- Applying a complete selection stores every new value and requests a refresh.
- Selecting `Internal` preserves the query and time range.
- Reapplying `Internal` does not request another history refresh.

Each test creates its own frontend filter state. Run the same test class with
the existing target tasks:

```bash
./gradlew :shared:jvmTest \
  --tests='com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest'
./gradlew :shared:testAndroidHostTest \
  --tests='com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest'
./gradlew :shared:iosSimulatorArm64Test \
  --tests='com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest'
./gradlew :shared:wasmJsBrowserTest \
  --tests='com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest'
```

The JVM task uses JUnit Platform. Android runs the Android host tests, iOS runs
the native simulator test binary, and Web runs the Wasm tests in Chrome Headless.
These tests verify the shared frontend filter state directly.

Earlier state-test execution, before the Internal cases were added: seven found,
seven started and seven passed on
each of JVM, Android host, iOS Simulator and Web (28 passed in total, no failures
or skips). The JVM run took 18s; the combined Android/iOS/Web run took 1m 13s.
Both commands stored the Gradle configuration cache. XML results, HTML reports
and logs are retained under
`shared/build/parikshan/validation/adapted-first-wave/state-tests`.

### Synchronization and history integration tests

The registered suite contains 31 native integration/state cases and 10 UI
journeys. JVM, Android device and iOS Simulator register all 31 native cases.
Android host registers 18 cases; synchronization and preferences require the real
Android keystore and run exclusively on Android device. Wasm registers the same
31 integration/state cases. Parikshan runs the UI journeys against the packaged applications.

| Area | Native cases | UI journeys |
| --- | --- | --- |
| Folder selection and reselection | 2 | 4 (including cancellation and disabled sync) |
| Synchronization and persisted results | 7 | Covered at the native integration boundary |
| History search, filtering, details and pagination | 4 | 3 search/filter journeys |
| Previous-history isolation, filtering and pagination | 3 | Covered at the native integration boundary |
| Settings and preference persistence | 6 | 1 |
| Shared previous-history filter state | 9 | 1 Internal-filter journey |
| New synchronization navigation | — | 1 |

Theme-specific coverage was removed from the suite on 2026-11-20 by request:
three integration scenarios on each of JVM, Android device, iOS and Wasm, and
one shared UI journey. The language-change UI journey was also removed to keep
this suite focused on synchronization. Settings inspection and synchronization
preferences remain covered. Dated validation results below describe the suite
before these removals; their counts and failures are historical evidence, not
results for the reduced suite.

The shared integration scenarios use real platform folders, the dashboard
ViewModel and the SQLDelight repository. Target test classes register the
contracts on the platforms that provide their required capabilities:

- Synchronization copies nested files and records the result. With overwrite
  enabled, existing files are replaced even when their contents match; each
  replacement counts as overwritten. Stale deletion counts both files and
  directories. Repeating an aligned synchronization replaces the files again,
  resets the per-run counters and creates a separate history record.
- Four preference scenarios independently verify overwrite and stale-file
  deletion, including destination bytes, unchanged source bytes, counters and
  persisted differences.
- Preference scenarios verify disabled defaults, independent changes,
  reinitialization and reconstruction from stored values. The preference
  fixture restores both runtime values and stored keys even after failure.
- Internal synchronizations retain local device names/types and distinct source
  and destination paths. History and previous-history cases filter and paginate
  Internal records with equal device names while excluding other types/pairs.
- Existing folder reselection, history search, selection and persistence cases
  remain part of the suite.

Run the integration and filter-state tests on JVM:

```bash
./gradlew :shared:jvmTest \
  --tests='com.tecknobit.lsync.integration.*IntegrationTest' \
  --tests='com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest' \
  --no-daemon --console=plain
```

Use the same class filters with `:shared:testAndroidHostTest` and
`:shared:iosSimulatorArm64Test` (optionally `--device="$IOS_TEST_UDID"`).
The host run must discover 18 cases, not 31. The 13 keystore-dependent cases
remain registered in `androidDeviceTest`; no emulated keystore is substituted.
The standalone iOS test executable embeds `shared/src/iosTest/Info.plist`,
including the bundle version keys read by KInfo. This configuration applies
only to `TestExecutable` binaries and does not change the application or its
framework. See Apple's [single-file executable bundle metadata guidance](https://developer.apple.com/library/archive/documentation/Security/Conceptual/CodeSigningGuide/Procedures/Procedures.html).
For `:shared:wasmJsBrowserTest`, run the integration package and filter-state
class separately: this runner kept only the last repeated `--tests` option in
the full validation. Select the integration package with
`--tests='com.tecknobit.lsync.integration.*'`.
Device tests use `:shared:connectedAndroidDeviceTest` in two invocations:
`-Pandroid.testInstrumentationRunnerArguments.package=com.tecknobit.lsync.integration`
and then
`-Pandroid.testInstrumentationRunnerArguments.class=com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFiltersTest`.
Check discovered counts: the tested Android runner executed only the first class
from a comma-separated class argument. A native integration pass does not
establish a UI journey pass.
Product failures are retained as failed assertions; test adaptation does not
replace incomplete platform synchronization implementations.

### Post-rebase targeted validation (2026-10-11)

The selected final scope was the modified JVM tests and Desktop UI journeys:

| Run | Found / started | Passed | Failed | Skipped / aborted | Build time |
| --- | --- | --- | --- | --- | --- |
| JVM integration and filter state | 31 / 31 | 31 | 0 | 0 / 0 | 18s |
| Desktop settings | 3 / 3 | 2 | 1 | 0 / 0 | 26s |
| Desktop Internal filter | 1 / 1 | 1 | 0 | 0 / 0 | 17s |

All three commands stored the configuration cache. Desktop target execution
was 15s for settings and 8s for the Internal filter. The settings failure is
`userCanChangeThemeAndKeepItWhenReopeningSettings`: selecting `Light` returns to
`Auto` after reopening. The installed Equinox Compose 1.2.0 implementation of
`initTheme` assigns `Auto` to the runtime theme. The assertion remains failed;
this test change does not patch that dependency.

XML, HTML reports, runner/Gradle logs and the commands/counts in `validation.json`
are retained separately under
`shared/build/parikshan/validation/post-rebase-2026-10-11`. Android host/device,
iOS and Wasm registrations were updated but were not executed in this final
scope. The older cross-target results below do not validate these additions.

### Frontend E2E with Parikshan

UI journeys live in `shared/src/commonTest/kotlin/com/tecknobit/lsync/e2e`.
`SyncNavigationE2ETest` opens history, enters a new synchronization, checks the
source and destination selectors, and returns to history. Shared user actions
and the assertion timeout live in `LSyncE2ESupport.kt`.

`SettingsE2ETest` opens the settings dialog, verifies its sections and the
overwrite/deletion preference labels, closes it and returns to history. It uses
Parikshan's public selectors and runs with an English locale.
`SyncTypeFilterE2ETest` selects `Internal` through the history filter menu and
returns the filter to `All`. These journeys use the packaged application and
public UI semantics. These initial journeys do not cover toggle interactions or Internal history
detail rendering. The JSON matrix described below adds real synchronization and
Internal detail coverage on ready targets; toggle interactions still need
exported control semantics.

`HistoryFiltersE2ETest` edits a populated search input by its current text, clears
the query, and checks that every device-type and time-range menu choice preserves
that query. It uses the native text-selector fix in Parikshan 0.0.11. Each test
clears its own search and restores the relevant filter to `All`.

`FolderSelectionE2ETest` uses Parikshan 0.0.11's `withFilePicker` and
`withFilePickerCancel` to select and replace source/destination folders through
the real UI. Cancelling the picker keeps both targets unselected and the sync
action disabled. The runner must reject a click on that disabled action.
Cancelling a later picker preserves both previously selected folders, and
selecting only the source must keep synchronization disabled.
Read-only fixture folders live in `shared/src/commonTest/resources/folders`;
Parikshan resolves and stages them. These journeys never start synchronization
and return to history in `finally`. ViewModel integration tests and the JSON
matrix below cover file counts, byte preservation and persistence.

Run the Desktop picker journeys with an English locale and isolated preferences:

```bash
JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US' \
./gradlew :shared:e2eTest --targets=desktop \
  --tests='com.tecknobit.lsync.e2e.FolderSelectionE2ETest' \
  -PlocalStoragePath=lsync-e2e-validation --no-daemon --console=plain
```

All UI journeys start in English; configure the selected device/browser locale
accordingly. All 12 journeys apply to Desktop, Android and iOS. The Web build
intentionally omits `NewSyncButton`, so its supported UI scope is the seven
settings and history-filter journeys, excluding folder selection and new-sync
navigation. Run the native UI journeys through Parikshan 0.0.11:

```bash
ORG_GRADLE_PROJECT_localStoragePath=lsync-e2e-validation \
JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Dorg.gradle.jvmargs=-Xmx3072m -Dkotlin.daemon.jvm.options=-Xmx3072m' \
./gradlew :shared:e2eTest --targets=desktop,android,ios \
  --tests='com.tecknobit.lsync.e2e.*' \
  --android-device="$ANDROID_TEST_SERIAL" --ios-device="$IOS_TEST_UDID" \
  -PlocalStoragePath=lsync-e2e-validation -Pandroid.useAndroidX=true \
  -Pkotlin.daemon.jvmargs=-Xmx3072m \
  --no-daemon --console=plain
```

For Web, use the same environment and Gradle properties with `--targets=wasm`
and select each of `SettingsE2ETest`, `HistoryFiltersE2ETest`, and
`SyncTypeFilterE2ETest` via its fully qualified `--tests` class name. Keep each
run's report before the next invocation overwrites it.

Set `ANDROID_TEST_SERIAL` from `adb devices -l` and `IOS_TEST_UDID` from
`xcrun simctl list devices available`. For a targeted iteration, select one
target with `--targets=<target>` and a UI test class with `--tests`.
Put the Android SDK's `platform-tools` and `emulator` directories on `PATH`.
The heap settings also reach Parikshan's nested Gradle builds; the default
512 MiB Kotlin heap was insufficient to link the Wasm application locally.
The storage-path environment variable reaches the nested iOS build as well.
Use dedicated devices with system onboarding dismissed and English selected for
the application, including any per-app language override. On macOS, the test
browser's preferred language can differ from the Java locale.
Parikshan owns application packaging, startup, execution, cleanup and the unified
report at `shared/build/reports/tests/e2eTest/index.html`.

The Desktop JAR signature exclusions and the Web/Karma SQL.js asset configuration
are still required. Parikshan 0.0.11 does not replace those packaging settings.
Its file-picker handling and disabled-control checks require no application
hooks or custom picker automation.

Targeted Desktop validation of the 0.0.11 upgrade (2026-11-02):

| Journey class | Passed | Failed | Skipped / aborted |
| --- | --- | --- | --- |
| Folder selection, reselection and cancellation | 3 | 0 | 0 / 0 |
| Settings and language restoration | 2 | 1 | 0 / 0 |
| New synchronization navigation | 1 | 0 | 0 / 0 |

The remaining failure is the existing theme persistence defect: selecting
`Dark` returns to `Auto` after reopening settings. The assertion is retained.
All fixture files retained their original SHA-256 hashes after the picker runs.
These checks used the packaged Desktop app and Parikshan's normal runner and
cleanup; production sources were not changed. At this targeted checkpoint,
Web, Android and iOS had not yet been executed; the subsequent full-suite results
follow below. Commands, logs and available report snapshots are in
`shared/build/parikshan/validation/parikshan-0.0.11`.

### Native suite correction (2026-11-02)

The synchronization assertions now follow the agreed overwrite and deletion
semantics: identical existing files count as overwritten, and removed
directories count alongside removed files. Contents, source preservation,
stale-directory retention, counter reset and persisted results remain asserted.
The first-sync history lookup now scans all pages, as the other sync cases do.

The Android host suite owns the 18 cases that do not require AndroidKeyStore.
All 34 contracts remain exercised on Android device, including the 16
keystore-dependent cases removed from the duplicate host registration.

With the corrected iOS device metadata implementation, the initial standalone
iOS test run exposed missing bundle-version metadata. Adding an Info.plist to
the test executable resolved that harness failure: all seven synchronization
cases now pass with KInfo and the real database.

| Target | Executed | Passed | Failed |
| --- | --- | --- | --- |
| JVM | 34 | 32 | 2 |
| Android host (Robolectric) | 18 | 18 | 0 |
| Android device (API 37 emulator) | 34 | 32 | 2 |
| iOS Simulator (iPhone 17, iOS 26.5) | 34 | 32 | 2 |

The remaining failures on JVM, Android device and iOS are exclusively the
existing Dark/Light current-user theme assertions. They remain failed; no
dependency patch or changed theme expectation is applied. Android device totals
combine the 25 integration cases and nine filter-state cases from separate
invocations. Web and UI journeys were not rerun in this correction round.

Logs, final XML reports and counts are retained under
`shared/build/parikshan/validation/native-fixes-2026-11-02`.

### Earlier full-suite validation (2026-11-02)

The full validation exercises the 34 integration/state contracts on every
registered native target. Counts below are executions, not distinct contracts:

| Target | Executed | Passed | Failed |
| --- | --- | --- | --- |
| JVM | 34 | 27 | 7 |
| Android host (Robolectric) | 34 | 18 | 16 |
| Android device (API 37 emulator) | 34 | 27 | 7 |
| iOS Simulator (iPhone 17, iOS 26.5) | 34 | 25 | 9 |
| Wasm / ChromeHeadless | 34 | 17 | 17 |

The two current-user theme assertions fail on JVM, Android device, iOS and Wasm;
the stored-theme reconstruction assertion passes on those targets. JVM and
Android device also retain the five synchronization-counter failures. iOS adds
two failures to find the expected saved synchronization. Wasm reports
asynchronous SQLDelight query failures, incomplete synchronization behavior and
failure to reconstruct the saved overwrite preference.

Android host's 16 failures are blocked by `AndroidKeyStore not found` during
KMPrefs/Kassaforte initialization; the affected behavior is not reached there.
Android device supplies the real-platform verification for those contracts.
No fake keystore, dependency patch or production change was introduced.

The UI gate uses the packaged applications and Parikshan's existing runner:

| Target | Completed applicable journeys | Passed | Failed | Blocked / unavailable |
| --- | --- | --- | --- | --- |
| Desktop | 12 | 11 | 1 | — |
| Android | 12 | 8 | 4 | — |
| iOS | 9 | 8 | 1 | 3 search/filter journeys blocked by the driver |
| Web (Wasm) | 7 | 0 | 7 | 5 new-sync/picker journeys unavailable in the product |

- Desktop and the clean iOS settings run fail only when reopening the chosen
  theme: `Dark` becomes `Auto`.
- Android also fails the three journeys that select a folder: after the built-in
  picker returns, the app shows `Sync failed` instead of the selected folder.
  Initial cancellation and disabled-control rejection pass. These failures are
  retained as picker integration failures, not converted into success assertions.
- iOS's complete shared-session attempt was stopped after the bridge stopped
  responding following search input. Thread dumps show repeated HTTP read
  timeouts in `IosRemoteDriver`; later assertions were not reliable. Fresh runs
  establish all four picker cases and four of the five settings/navigation/type
  filter cases. The three search/filter cases remain blocked, not passed.
- Web history remains loading and filter menus remain visible after selection.
  At 1280×900, the settings dialog's language/theme values are visible in the
  screenshot but absent from the driver's selectable text; clicking `Close`
  also leaves the dialog visible. The settings fixture now asserts that exactly
  one selected value is exposed, attempts cleanup even when initial inspection
  fails, and preserves the original failure if cleanup fails too. The final
  cleanup refinement was checked on Desktop and Web. The initial broad Web run also
  attempted the five unsupported new-sync/picker cases; those are excluded from
  the applicable-journey counts above, not silently reported as passes.

The first cross-target attempt exposed residual device/browser languages and an
Android stylus-onboarding overlay. Those environment issues were isolated before
the final runs. Original simulator/browser language preferences and the Android
stylus setting were restored, owned picker folders were removed, and devices
started for validation were shut down. Host fixture SHA-256 hashes are unchanged.
No video recording was requested; available failure screenshots are preserved.

Commands, XML/HTML reports, runner logs and available screenshots are retained
under `shared/build/parikshan/validation/full-suite-2026-11-02`. Native Wasm and
Android device required separate integration and filter-state invocations to
verify all 34 discovered cases. A successful command that discovers only a
subset is not counted as a full-suite pass.


Earlier UI execution of the navigation journey on all four targets:

| Target | Found / started | Passed | Failed | Skipped / aborted | Target time |
| --- | --- | --- | --- | --- | --- |
| Desktop | 1 / 1 | 1 | 0 | 0 / 0 | 8s |
| Android | 1 / 1 | 1 | 0 | 0 / 0 | 38s |
| iOS | 1 / 1 | 1 | 0 | 0 / 0 | 1m 41s |
| Web (Wasm) | 1 / 1 | 0 | 1 | 0 / 0 | 42s |

The complete run took 1m 57s, exited with code 1, and stored the configuration
cache. The targeted Desktop iteration passed in 1m 35s. Logs, XML results and
an HTML report snapshot are retained under
`shared/build/parikshan/validation/adapted-first-wave`.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).

### JSON synchronization matrix

`shared/src/commonTest/resources/sync/matrix.json` is the shared test-data source
for the 16 synchronization scenarios. Each scenario has four explicit outcomes
for `overwrite` / `deleteStale`: **64 logical cases per application target**.
The schema and decoder live in `commonTest`; JUnit parameterization lives in
`jvmTest` because Parikshan hosts its Desktop, Android, iOS and Web drivers in a
JVM process. This does not make mobile runs JVM integration tests: UI actions
operate the packaged application on the selected device/browser.

The matrix uses synthetic UTF-8 and binary content, relative paths and generated
payloads. The large-file case generates 4 MiB at runtime; the many-file case uses
64 files. No personal folders, documents, usernames or device IDs are fixtures.
The `contents` dictionary defines text or hexadecimal bytes, with an optional
repeat count. Each scenario declares its source/destination trees and the exact
expected tree and counters for every preference pair. `directories` represents
empty directories; parents of files are implicit. In conflict expectations,
`entry-*` means exactly one generated sibling, without duplicating the
application's hash algorithm. Removed directories count towards removals, and
overwrite replaces identical files as well as changed files.

`SyncMatrixE2ETest` selects both folders through the built-in picker, starts a
real synchronization, verifies the resulting file tree and SHA-256 contents,
opens the new history entry and checks its source/destination paths. It also
checks the persisted counters against the JSON oracle. Preferences are fixture
setup followed by an application relaunch; this does **not** cover changing the
two toggles through Settings. Their missing exported semantics remain a separate
UI coverage gap.

Each invocation owns temporary folders, its staged iOS copies and its own
history records. Cleanup restores stored preferences and removes only records
identified by that invocation's unique folder paths. The original source bytes
and directory structure must remain unchanged. The equal-size/equal-time case
sets and checks timestamps again after mobile staging. A class readiness check
runs before dependent cases: a failed prerequisite is a failing JUnit container,
not a green or skipped matrix. Android can select populated folders with
Parikshan 0.0.12, but a one-file readiness copy fails with `Sync failed`:
the runner's `ParikshanFileProvider` does not implement document creation, so
`DocumentsContract.createDocument` receives a null result. This was reproduced
on 2026-11-20 after verifying the staged source bytes through the provider.
The ten Android UI journeys passed in that run; the 64 matrix cases did not run.
Web lacks the new-sync UI and usable filesystem staging. Their
matrix executions remain blocked, and their storage adapters require readiness
work after these prerequisites are available. No application or dependency fix
is included here.

Run locally and in CI with the same Gradle task. Use one target per CI job
(`--targets=desktop`, `android`, `ios` or `wasm`) with its own checkout and
device/display session. The CI job does not need to parse the JSON. On a macOS runner with Android SDK tools on
`PATH`, a configured Android device and iOS simulator, and English application
locales, the combined local validation command is:

```bash
ORG_GRADLE_PROJECT_localStoragePath=lsync-matrix-ci \
JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Dorg.gradle.jvmargs=-Xmx3072m -Dkotlin.daemon.jvm.options=-Xmx3072m -Dparikshan.wasm.headless=true -Dparikshan.wasm.viewportWidth=1280 -Dparikshan.wasm.viewportHeight=900' \
./gradlew :shared:e2eTest --targets=desktop,android,ios,wasm \
  --tests='com.tecknobit.lsync.e2e.SyncMatrixE2ETest' \
  --android-device="$ANDROID_TEST_SERIAL" --ios-device="$IOS_TEST_UDID" \
  -PlocalStoragePath=lsync-matrix-ci -Pandroid.useAndroidX=true \
  -Pkotlin.daemon.jvmargs=-Xmx3072m --no-daemon --console=plain
```

Use a unique `lsync-matrix-<run>` preference namespace for concurrent jobs, and
separate checkouts/devices as required by the existing runner. iOS fixture setup
uses `simctl` and `defaults` to set and restore the test app's language and
preferences. Do not enable JUnit parallel execution within this class: the
application has one active UI session. For a narrow iteration only, set
`LSYNC_MATRIX_SCENARIO=04_file_modificati`; leave it unset in the complete gate.

#### Desktop in the background on macOS

Keep the application window open behind the active application. Minimizing it
lowers Compose's lifecycle to `CREATED`, which suspends the screen's
`collectAsStateWithLifecycle` collectors. Lack of focus alone permits `STARTED`.

Parikshan 0.0.12 forces `parikshan.background=true` in its Desktop launch command
and uses that flag to enable **always-on-top**. For this version, use the existing
focus-prevention setting separately, and configure AWT as a macOS UI element:

```bash
matrix_namespace="lsync-matrix-desktop-$(uuidgen)"
env -u LSYNC_MATRIX_SCENARIO \
  ORG_GRADLE_PROJECT_localStoragePath="$matrix_namespace" \
  JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Dparikshan.background=true -Dparikshan.desktop.focus=false -Dapple.awt.takeFocusOnShow=false -Dapple.awt.UIElement=true' \
  _JAVA_OPTIONS='-Dparikshan.background=false' \
  ./gradlew :shared:e2eTest --targets=desktop \
    --tests=com.tecknobit.lsync.e2e.SyncMatrixE2ETest \
    -PlocalStoragePath="$matrix_namespace" -Pandroid.useAndroidX=true \
    -Pkotlin.daemon.jvmargs=-Xmx3072m -Dorg.gradle.jvmargs=-Xmx3072m \
    -Pbackground=true --no-daemon --console=plain --stacktrace
```

`_JAVA_OPTIONS` takes precedence over the child JVM's command-line properties
on the tested Azul/OpenJDK 21 runtime. The effective `parikshan.background=false`
disables the runner's always-on-top policy; `parikshan.desktop.focus=false` and
`apple.awt.UIElement=true` keep the app from activating in front. Scope these
environment variables to this Desktop command, including its relaunches. No
application code, library artifact, test assertion, retry or delay is changed.
For a narrow iteration, replace `-u LSYNC_MATRIX_SCENARIO` with
`LSYNC_MATRIX_SCENARIO=01_file_nuovi`. Other operating systems/JVM implementations
have not been validated with this configuration.

Local validation on 2026-11-20: the new-file tracer passed **4/4**, followed by
the complete Desktop matrix at **64/64** (zero failures, skips or aborts;
8m 13s including the build). Native window observations at roughly 100 ms
intervals recorded all 67 application launches behind the active application,
at normal window level. All 128 synchronization/history clicks occurred at
`STARTED`; no `ON_RESUME` was logged. This validates the configuration on this
host, without proving what lowered the lifecycle in the earlier failing run.
Logs, XML, window observations and exact commands are retained under the ignored
`shared/build/desktop-background-diagnosis/` directory.

Collect `shared/build/test-results/e2eTest/**/*.xml` as JUnit results and
`shared/build/reports/tests/e2eTest/` plus `shared/build/parikshan/` as diagnostic
artifacts, including on failure. These generated files are not committed.
Failures must retain the Gradle nonzero exit status. Reports/screenshots can
still contain runtime host names and paths, so synthetic fixture data alone is
not anonymization of every diagnostic artifact. No CI workflow was added, and a
clean hosted-CI execution has not yet been demonstrated.

Local matrix validation on 2026-11-02:

| Target | Complete matrix run | Narrow follow-up |
| --- | --- | --- |
| Desktop | 63/64 passed; large-file case with both flags enabled timed out waiting for completion | All four large-file combinations passed |
| iOS | 63/64 passed; many-file case with only stale deletion enabled produced an unexpected filename and missed an expected file | All four many-file combinations passed |
| Android | App/driver startup failed before the matrix | After a cold emulator start, picker readiness failed with `Sync failed`; no matrix cases executed |
| Web (Wasm) | Readiness stopped on browser language before the matrix | Headless readiness reached the English history screen and failed on the missing `Add` control; no matrix cases executed |

The two Desktop/iOS failures are intermittent and remain unresolved; passing
narrow follow-ups do not turn the complete run into 64/64. The modified-file
tracer also passed all four preference combinations on both targets. Android and
Web report a JUnit container failure for their prerequisite; that synthetic
report entry is not an executed matrix case. Their adapters remain incomplete,
so registration on all four targets does not imply complete executable coverage.
This is a CI-compatible interface with a RED gate, not a validated green gate.

Commands and preserved full/narrow XML reports are under the ignored
`shared/build/parikshan/validation/sync-matrix/` directory. Cleanup verified no
remaining matrix history records or staged folders on Desktop/iOS and restored
the simulator app's original language. The existing 12 UI journeys were not
rerun as a full suite in this matrix round; their earlier results remain above.

The compile check also exposed two non-Web FileKit calls in the existing shared
integration tests. Those assertions now use the common directory-list API with
the same expectations. Test sources compile for JVM, Android host/device, iOS
device/simulator and Wasm. The seven synchronization integration cases pass on
JVM and fail on Web because files remain unchanged or progress stays at zero;
these runtime failures remain RED. The broader JVM regression is still 32/34,
with the two previously known current-user theme failures.
