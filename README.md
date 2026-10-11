This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM).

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

The shared integration scenarios use real platform folders, the dashboard
ViewModel and the SQLDelight repository. Target test classes register the same
contracts on JVM, Android host/device, iOS Simulator and Wasm:

- Synchronization copies nested files, preserves matching files and records the
  result. Existing mirror scenarios explicitly enable overwrite and deletion.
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

Use the same class filters with `:shared:testAndroidHostTest`,
`:shared:iosSimulatorArm64Test` or `:shared:wasmJsBrowserTest`. Device tests use
`:shared:connectedAndroidDeviceTest` and the Android instrumentation class/package
filter. A native integration pass does not establish a UI journey pass.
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

`SettingsE2ETest` verifies the settings sections, changing language/theme,
reopening the dialog and restoring the initial selection after each journey.
`SyncTypeFilterE2ETest` selects `Internal` through the history filter menu and
returns the filter to `All`. These journeys use the packaged application and
public UI semantics. Toggle interactions and Internal history detail rendering
are not covered by these journeys: the former need exported control semantics,
and the latter need a supported fixture path into the running application.

Run all UI journeys on the real applications through Parikshan 0.0.10:

```bash
./gradlew :shared:e2eTest --targets=desktop,wasm,android,ios \
  --tests='com.tecknobit.lsync.e2e.*' \
  --android-device="$ANDROID_TEST_SERIAL" --ios-device="$IOS_TEST_UDID" \
  --no-daemon --console=plain
```

Set `ANDROID_TEST_SERIAL` from `adb devices -l` and `IOS_TEST_UDID` from
`xcrun simctl list devices available`. For a targeted iteration, select one
target with `--targets=<target>` and a UI test class with `--tests`.
Parikshan owns application packaging, startup, execution, cleanup and the unified
report at `shared/build/reports/tests/e2eTest/index.html`.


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