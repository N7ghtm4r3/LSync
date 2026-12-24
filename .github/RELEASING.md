# CI and releases

`ci.yml` checks pull requests to `develop` and `main` with JVM tests, Android
host tests and a debug Android build. It has no signing or publication secrets.

`release-staging.yml` starts only on pushes to `develop`; `release-prod.yml`
starts only on pushes to `main`. Each creates its own channel's run and calls
`release-common.yml` directly. The common workflow owns the shared job graph;
the entry workflows own branch selection and the shared release queue.
The common workflow calls `test-android.yml` once under the `Android` job.
That reusable workflow owns Android runner preparation, the five-job test
matrix, emulator execution and report collection for both release channels.
It receives the frozen version and build number explicitly, has only
`contents: read`, and receives no signing or publication secrets.
Likewise, `test-wasm.yml` owns the five Web test jobs under the `Wasm` job,
with the same explicit identity inputs and read-only permissions. Both groups
keep their tests parallel while grouping them by platform in the run navigation.

The local `setup-gradle` composite action shares Java 21 and cache-disabled
Gradle setup between PR CI and release jobs. Checkout, permissions, environments,
and release gates stay visible in the workflows. Jobs that need only Java keep
their direct setup step.

| Branch | Axion version | Android | iOS | Web | Desktop |
| --- | --- | --- | --- | --- | --- |
| `develop` | `1.0.0-rc.1`, `rc.2`, … | Play internal | TestFlight upload | Vercel Preview, staging domain | GitHub prerelease |
| `main` | `1.0.0`, then patch cycles | Play production | App Store Connect upload | Vercel Production, public domain | GitHub release |

iOS uses `Apple-Actions/upload-testflight-build` and waits for processing in
both channels. It does not submit an App Store review or make the app publicly
available. Desktop packages are Linux DEB, Windows MSI and Apple Silicon macOS
DMG; desktop signing/notarization is outside this implementation.

iOS packaging and publication are off in both channels until the Apple secrets
exist. Set the repository variable `IOS_RELEASE_ENABLED` to `true` to enable
them; it must be a repository variable, because job conditions cannot read
environment variables. While it is off, `Test ios` runs in staging only.

## Execution and identity

Axion prepares the version and tag locally. Required tests and packages must
pass; the iOS jobs and Web test steps remain non-blocking. A native JReleaser
dry run follows. Only then does Axion publish the tag. All destination jobs
depend on `prepare` and `tag`, and can run in parallel; `Publish iOS` also
depends on `package_ios`:

`Axion tag → [Play | Apple upload/processing | Vercel | JReleaser release/assets]`

Tests and packaging use matrices; destination publication jobs are independent.
A failed publisher does not block or cancel its siblings, but the overall run
fails. The GitHub release is the Desktop destination and can become visible
before other destinations finish; the workflow run records overall success.
A failing required test blocks both release channels. Existing product assertions
and the explicitly non-blocking iOS/Web checks are retained.
Web integration tests and the four Web UI classes have separate matrix jobs and
report artifacts within `test-wasm.yml`. GitHub owns their scheduling and failure
collection; there is no shell loop or report copying. Each Web job builds on its
own hosted runner. Test-step failures remain non-blocking; setup and report-upload
failures retain their existing blocking behavior.

Android has five required jobs in both channels: one base job for host tests,
device tests and the five non-matrix UI classes, plus four matrix jobs covering
scenarios 01–04, 05–08, 09–12 and 13–16. Each scenario retains all four
overwrite/delete-stale combinations, for 64 matrix cases in total. Each job has
its own runner and emulator; GitHub can schedule the five jobs in parallel.
Packaging waits for all required test jobs, and a failure does not cancel sibling
jobs. Both packaging and tag publication explicitly depend on `test_android`,
`test_wasm` and `test_desktop`. They must not depend on `test_ios`: when no macOS
runner is available GitHub cancels that job, `continue-on-error` does not cover
cancellation, and every dependent job is skipped. The macOS DMG still needs a
macOS runner and remains required. The reusable workflow groups
Android jobs in the run navigation without combining their runners or emulators.

The existing `LSYNC_MATRIX_SCENARIO` filter accepts one scenario per invocation,
so each matrix job invokes Parikshan four times on its emulator. It preserves
each invocation's JUnit reports under a scenario-specific directory before the
next invocation can overwrite them. The job attempts all four scenarios and
fails if any invocation fails. Report artifacts identify `base` or the scenario
group and the run attempt, including reports collected after failure, with the
same seven-day retention. The base job uses Parikshan 0.0.13's class-pattern
matcher to select `FolderSelection`, `HistoryFilters`, `Settings`,
`SyncNavigation` and `SyncTypeFilter`; new non-matrix UI classes must be added to
that filter. Product assertions and fixture behavior are unchanged by this split.

The test matrix passes `localStoragePath=lsync-matrix-<run-id>-<attempt>` through
Gradle's project-property environment variable, matching the fixture's isolated
storage requirement. Each Android test job removes only the hosted Ubuntu image's
unused .NET (`/usr/share/dotnet`) and Haskell (`/usr/local/.ghcup`) toolchains,
logs disk space before and after cleanup, and requires at least 16 GiB free on
the home filesystem before emulator setup. This is a preflight budget for SDK
downloads, the AVD userdata partition and Gradle; actual peak usage still needs
hosted validation. Android SDK/NDK and Java stay installed. A runner below the
budget fails immediately with a storage error. Cleanup paths follow the runner
image's [.NET installer](https://github.com/actions/runner-images/blob/ubuntu24/20261122.23/images/ubuntu/scripts/build/install-dotnetcore-sdk.sh)
and [Haskell installer](https://github.com/actions/runner-images/blob/ubuntu24/20261122.23/images/ubuntu/scripts/build/install-haskell.sh).

The native dry run checks JReleaser configuration and artifacts; it cannot
guarantee that subsequent store uploads or the Vercel deploy will succeed or
roll them back.

Axion owns semantic versions and `v` tags. Main promotes an RC without changing
its numeric base; an already stable version increments the patch. Develop
increments RCs, or starts the next patch RC after a stable tag. As with normal
Axion history-based versioning, merge main back into develop after production
so the stable tag is reachable; squashing away the tagged history breaks that
relationship. The initial version is `1.0.0`. Native desktop/iOS version fields
use the numeric base, while Android and release notes retain the RC suffix.

After `createRelease`, Git's native `for-each-ref` reads the channel tag pointing
at the checked-out commit. No Gradle log parsing or second version invocation is
needed. Axion still calculates the version: Git only reads its result. Axion
1.21.4's `release` output was checked with `localOnly` and `forceSnapshot`; it
returned the next `-SNAPSHOT` version, so it cannot identify this prepared release.
The same Git channel filters reject superseded retries. Malformed tags in this
release namespace fail closed rather than being treated as valid releases.

The `release-identity` artifact freezes SHA, version, changelog baseline, branch,
run ID and mobile build number before testing; the tag is `v` plus that version.
Every artifact is retained for **7 days**. Downloaded
packages come from this run only, with native digest mismatch errors enabled.
Only distributables, identity and test reports are uploaded, never signing
files, workspaces or Gradle caches. Android publication consumes the stored AAB
using GPP's `--artifact-dir`; Apple consumes the stored IPA.

Mobile build numbers are UTC Unix seconds allocated once in `prepare`, after
the run has acquired the shared release queue. Both channels use the same time
source for Android `versionCode` and iOS `CURRENT_PROJECT_VERSION`. The number
is stored in `release.json` and passed through the `prepare` output to Gradle
jobs; retries read it from the original artifact instead of consulting the clock.
It is independent of semantic versioning and of the two workflow counters:
[`github.run_number` is scoped to a particular workflow](https://docs.github.com/en/actions/reference/workflows-and-actions/variables).

The allocated and recovered number must be an integer in `1..2100000000`,
matching [Google Play's version-code limit](https://developer.android.com/studio/publish/versioning).
Unix seconds reach that limit in July 2036; numbering must be migrated before
then. Until that migration, the range check stops an unsupported value before
packaging or remote tag publication. This scheme relies on the hosted runner's
UTC clock and the shared queue; retain both when changing the entrypoints.

JReleaser generates the changelog from Git history using its conventional-commits
preset, including uncategorized commits. RCs compare to the previous RC in the
same cycle, or the previous stable for the first RC. Stable releases compare to
the previous stable; the first release includes the available initial history.
The baseline is frozen with the identity. No `CHANGELOG.md` commit is generated.
The remaining glue freezes that identity, selects the agreed changelog range,
checks incomplete production runs and tag ownership, and supplies native signing
commands with their input files. JReleaser's automatic previous-tag selection
does not express the stable-to-stable / same-cycle-RC policy; GitHub concurrency
does not block a new production run after an earlier partial publication.
Apple's `plutil` creates the Xcode export plist from JSON; no Python helper is used.

## Temporary workarounds

The pipeline reaches its intended state when every row below is removed:

| Workaround | How to remove it | When |
| --- | --- | --- |
| iOS packaging and publication are off | Set the repository variable `IOS_RELEASE_ENABLED` to `true` | The Apple secrets and variables exist in `staging` and `prod` |
| iOS job failures are ignored | Remove `continue-on-error` from `test_ios`, `package_ios` and `ios` in `release-common.yml` | iOS publishes reliably |
| Web test failures are ignored and their jobs stay green | Remove both `continue-on-error` lines from `test-wasm.yml` | The Web tests pass; as of 2026-12-24 all five jobs hide a failing test step |

Keep `test_ios` out of the `needs` of the other platforms even then: that
separation is intentional, not a workaround. Reverting the commit that introduced
it would also restore the blocking behavior described above.

## Queue and recovery

Both entry workflows use the same `lsync-release` concurrency group and GitHub's
native `queue: max`: one active
release, up to 100 pending runs, with no automatic cancellation of older work.
GitHub orders queued runs by arrival at the concurrency group, not strictly by
push time. See [GitHub concurrency semantics](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/control-workflow-concurrency).

Use **Re-run failed jobs** on the original run while its artifacts are retained.
Successful package jobs stay untouched. A full rerun cannot overwrite immutable
`package-*` artifacts. Missing/expired artifacts stop recovery; they never cause
a publisher to rebuild or renumber a package. Publishers verify tag ownership
and reject retries superseded by a newer tag on the same channel.

An incomplete production run that reached `Publish tag` blocks subsequent
production attempts. Failures before that boundary can be fixed by a new push.
The barrier checks main-branch push runs from both `release-prod.yml` and the
retired `release.yml`, excluding the current run. It checks job state across
all attempts, without comparing counters from different workflows. Thus a
partial production publication remains visible across the entrypoint migration.
With `IOS_RELEASE_ENABLED` on, an iOS job cancelled for lack of a runner also
leaves a production run incomplete; re-run its failed jobs before the next one.
Failed RCs allow later RCs. Do not delete workflow runs/tags to bypass the
production barrier. If a store accepted an upload but its job failed, reconcile
the destination before retrying: native duplicate/conflict errors remain errors.
There is no automatic rollback, duplicate-acceptance heuristic or custom resume
engine. Recovery beyond the retention window requires explicit reconciliation.

## Web on Vercel

Gradle still produces `package-web`. The Web publisher downloads that same-run
artifact directly into `.vercel/output/static`, writes the minimal Build Output
API `config.json`, and calls Vercel CLI 65.17.0 with `deploy --prebuilt`. There is
no second application build. The CLI waits for deployment completion; failures
remain failures. Retry uses the original artifact and existing tag guards.

One GitHub-linked Vercel project serves both channels: `develop` targets Preview
and `main` targets Production. Configure a fixed staging domain on Preview's
`develop` branch and the public domain on Production. Both serve their own root;
there is no combined site or `rc/` folder. Explicit GitHub branch metadata selects
the Preview branch domain even though the workflow checks out a detached SHA.
`vercel.json` disables Vercel's Git-triggered auto-deployments, so publication
starts only from this workflow after the release gate.

See the native [Build Output API](https://vercel.com/docs/build-output-api),
[CLI deployment options](https://vercel.com/docs/cli/deploy), and
[Git deployment configuration](https://vercel.com/docs/project-configuration/git-configuration).

## Activation configuration

Create environments `staging` and `prod`, with deployment branch
rules matching `develop` and `main` respectively. Protect the source branches and
workflow changes; only trusted reviewed code should reach these branches.

Configure the following in each release environment, reusing the same app/signing
identity across channels unless the store applications are intentionally separate:

| Kind | Names |
| --- | --- |
| Android signing secrets | `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` |
| Play service-account JSON secret | `ANDROID_PUBLISHER_CREDENTIALS` |
| iOS signing secrets | `IOS_CERTIFICATE_BASE64`, `IOS_CERTIFICATE_PASSWORD` |
| App Store Connect private-key secret | `APPSTORE_API_PRIVATE_KEY` |
| iOS/App Store Connect variables | `IOS_TEAM_ID`, `IOS_BUNDLE_ID`, `IOS_PROFILE_NAME`, `APPSTORE_ISSUER_ID`, `APPSTORE_API_KEY_ID` |
| Vercel deployment secret | `VERCEL_TOKEN` |
| Vercel project variables | `VERCEL_ORG_ID`, `VERCEL_PROJECT_ID` |

Use the same Vercel team/project IDs in both release environments, with deployment
tokens scoped to the intended project. Missing IDs or token fail before invoking
the deploy. The token is provided only through the deploy step's environment;
the CLI reads `VERCEL_TOKEN` natively. No token is passed in command arguments,
and no Vercel environment variables are downloaded into the workspace.

Initialize the Vercel project with an intentional production deployment before
enabling staging releases. Vercel treats a new project's
[first deployment as Production](https://vercel.com/docs/deployments/environments#first-deployment),
even when Preview is requested. Configure the Git association and domains before
activation; project initialization and remote configuration are not performed by
this repository change. Any future channel-specific client configuration must be
provided to the Gradle build: uploading a prebuilt bundle cannot change values
already compiled into it.

Use an Apple Distribution certificate and matching App Store provisioning
profile. Store applications, access grants and required first-upload/metadata
setup must already exist. Check existing store version/build history against
the initial Axion version and the allocated mobile build number before enabling
publication. The timestamp scheme advances beyond the retired workflow's small
run counter; manually published store history still requires verification.
GitHub tag/release operations use the scoped `GITHUB_TOKEN`; no GitHub PAT is needed.
This change does not create accounts, secrets, environment rules or remote releases.

## Verification and security review

Local verification covers Gradle configuration/task discovery, native Axion RC
promotion and hotfix cycles in a disposable repository, JReleaser's native dry
run with fixture packages, GPP's prebuilt publication task graph, Xcode scheme
discovery, YAML/Bash validation, changelog baselines and recovery guards.
The native-primitives refactor additionally exercises six real Axion/Git version
cases in a detached disposable checkout, four current/superseded retry cases,
ten production-recovery cases with simulated paginated API responses, and the
actual `plutil` export data. These checks do not upload to a destination.
`actionlint` 1.7.12 requires ignoring only its outdated schema error for the
documented `concurrency.queue` field. No other lint errors are suppressed.

The separate-entrypoint change passes that workflow lint and Bash syntax checks
for 30 inline command blocks. A parsed comparison expands the setup composite
and confirms unchanged CI commands, release matrices, job dependencies,
permissions, environments, error tolerance, and publication steps. Disposable
fixtures exercise 21 identity/allocation/retry cases and 16 production-recovery
cases, including legacy workflow history, reset workflow counters, pagination,
and API failures. These checks use no signing credentials and do not run Gradle,
upload packages, or start a GitHub workflow. The composite introduces no new
credential or storage boundary; existing remote-protection assumptions remain.

The five-job Android split passes workflow lint and syntax checks for 32 Bash
blocks. A parsed comparison confirms that other targets, permissions, release
identity, packaging and publisher gates are unchanged. All 16 scenario IDs and
64 combinations are assigned once; the installed Parikshan 0.0.13 matcher selects
the five base UI classes and excludes `SyncMatrixE2ETest`. Thirteen disposable
command-flow checks cover successful groups, failures at each scenario position,
missing reports, multiple failures and base-job failures. They replace Gradle
with a stub to verify orchestration and report preservation; they do not prove
the Android suites pass or measure hosted runtime. No remote run was started.
The split adds only read-only test jobs on ephemeral runners. Scenario reports
are diagnostic artifacts, never inputs to packaging or publication; no signing
or publisher credential is introduced into the test jobs.

The Android reusable-workflow extraction passes the same workflow lint and
syntax checks for 31 inline Bash blocks. A parsed comparison checks all five
Android entries, their exact commands, emulator options, report paths and
retention, the frozen identity inputs, and the explicit packaging/tag barriers.
The other seven test jobs and both channel entrypoints are preserved. Android
receives a read-only token and no forwarded secrets; its reports remain
diagnostic-only artifacts. The extraction has not been run on GitHub.

The runner-prerequisite fix passes workflow lint and Bash syntax checks. A real
`:shared:generateBuildKonfig` invocation with the workflow's project-property
environment variable generates the expected `lsync-matrix-<run-id>-<attempt>`
value. Eight disposable shell cases exercise the storage step below, at and
above its budget, plus cleanup and disk-query failures; cleanup and disk reports
are intercepted, so they do not measure reclaimed space on a hosted runner.
A parsed workflow comparison confirms all other steps, gates and permissions
are unchanged. Emulator boot and the complete platform suites require a fresh
hosted run; no new GitHub run or publication was started for these checks.
The cleanup uses fixed paths on the ephemeral Android runner, accepts no
repository-derived deletion path, and adds no credential or artifact transfer.

The Vercel change passes workflow lint, Bash syntax and JSON validation. A parsed
workflow comparison confirms that every non-Web job and all four parallel
publisher dependencies are unchanged. Vercel CLI 65.17.0 installs with lifecycle
scripts disabled and exposes the deployment flags used here; no authenticated
Vercel deployment was performed locally.

The local fast-CI command builds the Android debug APK and passes Android host
tests, but JVM tests retain two existing Dark/Light theme failures (32/34 pass).
Hosted platform suites, signed store packages and real uploads/deployment still
need validation with the activation configuration; this is not a claim of a
green release run.

Security verdict: **CONDITIONALLY SAFE**, subject to those remote protections
and credential scopes, which were not changed or proven here.

| Boundary | Controls |
| --- | --- |
| PR → validation | Read-only token, no release secrets, ephemeral hosted runner; no PR artifacts/caches consumed by release |
| Branch → package → publisher | Exact source SHA, required-test/package barrier, same-run artifacts, verified digest, frozen version/tag/build number; no rebuild during publication |
| Signing | Android keystore in runner temp with restrictive permissions and exit cleanup; Apple temporary keychain with action cleanup; credentials only on signing steps |
| Store publication | Play JSON / Apple API key only on their publisher steps; Gradle executes trusted branch build logic with the Play credential |
| Git/release | Write permissions only on corresponding jobs; checkout credential persistence disabled |
| Web deployment | Read-only GitHub token; same-run Web artifact with digest verification; `VERCEL_TOKEN` only on the deploy step; no Pages or OIDC permission |
| Storage/toolchain | Artifact allowlists and seven-day retention, Gradle/setup caches disabled, full action SHA pins and fixed plugin/CLI versions |

Signing material and publisher configuration execute on trusted ephemeral runners.
Pinned actions remain trusted code; the native JReleaser action downloads its
fixed CLI version over HTTPS without an additional workflow-owned checksum gate.
The Web job installs the fixed Vercel CLI using the hosted runner's Node/npm,
with npm lifecycle scripts disabled and no shared npm/CLI cache. Its local CLI
state stays on the ephemeral runner and is never uploaded as an artifact.
Artifact retention/integrity does not make independent store operations atomic.
