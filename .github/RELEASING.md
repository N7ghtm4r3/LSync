# CI and releases

`ci.yml` checks pull requests to `develop` and `main` with JVM tests, Android
host tests and a debug Android build. It has no signing or publication secrets.

`release.yml` is the sole push entrypoint and mobile build counter. It calls
`release-staging.yml` for `develop` and `release-prod.yml` for `main`; both use
`release-common.yml`. Keep this entrypoint when editing the pipeline, so its
`github.run_number` remains the shared Android `versionCode` / iOS build number.

| Branch | Axion version | Android | iOS | Web | Desktop |
| --- | --- | --- | --- | --- | --- |
| `develop` | `1.0.0-rc.1`, `rc.2`, … | Play internal | TestFlight upload | Vercel Preview, staging domain | GitHub prerelease |
| `main` | `1.0.0`, then patch cycles | Play production | App Store Connect upload | Vercel Production, public domain | GitHub release |

iOS uses `Apple-Actions/upload-testflight-build` and waits for processing in
both channels. It does not submit an App Store review or make the app publicly
available. Desktop packages are Linux DEB, Windows MSI and Apple Silicon macOS
DMG; desktop signing/notarization is outside this implementation.

## Execution and identity

Axion prepares the version and tag locally. All required native/integration/UI
tests must pass, then all six platform packages must build. A native JReleaser
dry run follows. Only then does Axion publish the tag. All four destination jobs
depend on `prepare` and `tag`, and can run in parallel:

`Axion tag → [Play | Apple upload/processing | Vercel | JReleaser release/assets]`

Tests and packaging use matrices; destination publication jobs are independent.
A failed publisher does not block or cancel its siblings, but the overall run
fails. The GitHub release is the Desktop destination and can become visible
before other destinations finish; the workflow run records overall success.
A failing test blocks both release channels. Existing failing product assertions
are retained.
Web integration tests and the four Web UI classes have separate matrix jobs and
report artifacts. GitHub owns their scheduling and failure collection; there is
no shell loop or report copying. Each Web job builds on its own hosted runner.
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

The `release-identity` artifact freezes SHA, version, tag, changelog baseline and
run ID before testing. Every artifact is retained for **7 days**. Downloaded
packages come from this run only, with native digest mismatch errors enabled.
Only distributables, identity and test reports are uploaded, never signing
files, workspaces or Gradle caches. Android publication consumes the stored AAB
using GPP's `--artifact-dir`; Apple consumes the stored IPA.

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

## Queue and recovery

The common concurrency group uses GitHub's native `queue: max`: one active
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

Create environments `release-staging` and `release-prod`, with deployment branch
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
the initial Axion version and shared run counter before enabling publication.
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
| Branch → package → publisher | Exact source SHA, all-tests/package barrier, same-run artifacts, verified digest, frozen version/tag; no rebuild during publication |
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
