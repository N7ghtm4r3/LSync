---
title: "Pipeline Grill Log"
surface: project
permission: project
---

# Pipeline requirements

## Scope and precision inputs

Opened 2026-11-12 by explicit invocation of requirements-grill for implementation.
This invocation authorizes durable discovery documents. Production, build,
test and CI configuration remain unchanged until implementation is requested.
No publication, repository settings change or secret provisioning is authorized.

Prior conversation establishes the following target direction, not verified
implementation:
- Keep orchestration inside GitHub Actions, without Tramline or Codemagic.
- Run tests before releasing; preserve a failed gate as a failure.
- Build native Desktop packages with Gradle and publish through JReleaser.
- Use Gradle Play Publisher for Android.
- User explicitly selected OpenBakery Gradle Xcode Plugin for iOS.
- Publish the Wasm application through GitHub Pages.
- The pipeline diagram ends at publication/upload jobs; Apple review is external.
- Prefer a small coherent configuration and simple horizontal Mermaid views.

Source statements include: "a sto punto usiamo xcodegradle plugin e via",
"per il web invece pubblicarlo nelle gh pages?", and "solo la pipeline non passi esterni".
OpenBakery selection does not establish Gradle 9.7.1 compatibility or automated
App Store review submission. Its inspected appstoreUpload invokes altool upload.

## First-round proposals — not accepted answers

### Q1: Avvio della release
Prerequisites: none
Altitude: L1
Question: Should release start manually on a trusted revision, or automatically
when a version tag is pushed?
Recommendation: manual intent for the first implementation, without an automatic
release on every ordinary push. Tag-triggered release is the alternative.
Code consequence: release workflow event and allowed source revision policy.

### Q2: Canale Android iniziale
Prerequisites: none
Altitude: L1
Question: Should the initial Android publisher target internal testing or production?
Recommendation: internal testing, to validate distribution before public rollout.
Alternative: production from the first enabled release.
Code consequence: Play Publisher track and release status contract.

### Q3: Fallimento di un target
Prerequisites: none
Altitude: L1
Question: If one required target fails tests or packaging, must all destinations
wait, or may successful targets publish independently?
Recommendation: require all selected targets to pass validation and packaging
before starting any publication. This is not an atomic transaction across stores:
publication failures can still leave partial success and require recovery.
Alternative: independent per-target gates and partial releases.
Code consequence: dependency graph and aggregate release gate.

## Round history

- Grounding opened; no implementation decisions from the first round accepted yet.
- The interrupted prior turn created no grill artifacts and asked no round.

## R1 checkpoint — accepted user decisions

User: "vorrei avere due strade develop produce rc e main stable invece ma vorrei in automatico al push sui branch indicati 2 la due dovrebbe risposndere alla 1 3 confermo"

- Q1 accepted: every push to develop automatically starts an RC pipeline; every push to main starts a stable pipeline. Manual/tag-only proposals rejected.
- Q2 accepted: Android distribution follows the RC/stable branch policy. Exact RC Play track remains a next-level contract, not inferred as accepted.
- Q3 accepted: all required targets must pass tests and packaging before any publication begins. This does not make subsequent remote publications atomic.

### Domain modeling
Branch determines release channel. RC and stable are distinct distribution intents; neither yet determines a unique version. A release attempt owns several artifacts and publication results. Accepted invariant: the aggregate validation/packaging gate precedes the first publication.

### Flow lenses
1. Entry: covered, develop/main push confirmed; PR validation contract remains Q8.
2. Critical path: covered, tests and packaging precede every publisher (Q3).
3. Authority: unknown version authority and allocation; Q4.
4. Side effects: separate remote destinations, non-atomic; Q6.
5. Concurrency: unknown ordering of concurrent branch pushes; Q6 after identity Q4.
6. Retry: unknown reuse of release identity and artifacts; Q6.
7. Partial failure: unknown resume semantics after one upload succeeds; Q6.
8. Durability: unknown artifact retention and recovery ownership; Q6.
9. Lifecycle: unknown RC/stable endpoint separation, especially Pages; Q7.
10. Completion: upload versus public availability distinguished for iOS; exact success contracts Q7.

Candidate gaps: lenses 3/5/6, current independent 1.0.0 platform versions plus automatic pushes risk duplicate identities, L2 Q4/Q6; lenses 4/7/8, independent publishers risk duplicate or incomplete retries, L2 Q6; lenses 9/10, a single Pages destination can overwrite stable with RC and iOS upload does not establish public availability, L2 Q7. Validation and runner contracts remain L2 Q8/Q5 from repository grounding.

Expand: Q1 branch/event outcome complete; version allocation is L2. Q2 channel follows Q1, exact endpoints L2. Q3 gate scope accepted, publication recovery L2. No additional L1 question.
Level derivation: Q4, Q5, Q7, Q8 ready at L2; Q6 waits for Q4. Plugin compatibility remains a research fact, not a question for the user to certify.

## R2 proposals — not accepted

- Q4 Version authority: recommend automatic patch increments for stable and unique RC versions, consistent with release on every push. Alternative: version stored in repository and explicitly bumped before each stable push. Numeric platform mapping remains L3.
- Q5 Packaging boundary: recommend three desktop OS packages, macOS Apple Silicon only initially, signed mobile packages; alternative add Intel Mac and desktop signing/notarization now. Current desktop config defines formats, not an accepted architecture/signing matrix.
- Q7 Destinations: propose RC Android internal, iOS TestFlight upload, desktop GitHub prerelease, Web /rc/; stable Android production, iOS App Store Connect upload, desktop GitHub Release, Web root. Alternative Web stable-only, RC downloadable artifact. iOS upload does not submit to review; this boundary must be clear before implementation.
- Q8 Test contract: recommend fast validation on PR and full required suite on both release branches. Alternative same full suite for PR too. Existing documented failing cases stay failures, never skipped to publish.

## AGV revision — R2 remains open

User explicitly requested revisiting the flow with agv-architect-pipeline and showing the revised graph. No previous unanswered R2 proposal is accepted by this request.

Axion now owns version calculation and Git tags under the invoked specialization. Supersedes the generic workflow counter/automatic arithmetic proposal. One LSync app release identity across platform artifacts is proposed, not separate Maven publication units. Vanniktech is not needed unless publishing a library becomes scope.

Evidence refreshed: local and remote tag lists empty; GitHub release list empty; HEAD f9cafc26e4e4ca1e1b9539edc4bfb8ee0bd93f34. Platform configured base versions 1.0.0; store publication history unknown. Axion absent from current catalog. Official Axion version/task/CI references inspected; exact plugin version compatibility not exercised.

Q4 revised proposal: initial intended RC 1.0.0-rc.1, later RC increments, stable 1.0.0; next patch cycle 1.0.1-rc.1 then 1.0.1. This is a proposed policy, conditional on store history and native Axion branch configuration, not an observed calculation. Build SNAPSHOT values must never reach release artifacts. Platform numeric version mapping remains unresolved.
Q9 new L2 publisher ownership question: use gh for GitHub release creation and attaching native desktop packages instead of JReleaser, or retain JReleaser as previously chosen? Recommend gh only for the narrow GitHub asset requirement. Neither choice accepted yet.
Q5/Q7/Q8 remain unanswered and are restated. Q6 remains dependent on Q4.

Simplify design pass: one version authority, native platform builds, direct publication jobs; no custom Gradle tasks/scripts, no Maven publishing added. GitHub release follows required store uploads and Web deploy. Prefer same built artifacts, exact commit and digests for transfer. Local preparation before packaging, remote tag after global gate. Concurrent releases sharing tags must serialize; native concurrency semantics still need validation. No custom retry engine; failed partial publication requires state reconciliation before native resume.

Domain model: release intent channel unchanged; local release tag differs from remote tag and GitHub Release. GitHub Release summarizes completed required pipeline publications, not Apple public approval.
Flow lenses: 1 entry unchanged; 2 gate then remote tag then publishers then GitHub Release; 3 Axion authority accepted via skill invocation, exact policy Q4; 4 side effects non-atomic Q6; 5 serialization unknown details Q6; 6 retry same identity Q6; 7 prior uploads survive failure Q6; 8 artifact durability Q6; 9 RC/stable destination split Q7; 10 final GitHub success cannot imply App Store approval Q7. Expand: AGV adds Q9 at L2; no L1 answers changed. Level derivation not due, L2 open.

Architecture-only security review: CONDITIONALLY SAFE. Proposed PR validation has no publish secrets or write authority. Release jobs consume only same-run artifacts from trusted branch SHA with digest verification. PR caches/artifacts must not feed release; privileged caches disabled unless safe reuse proven. Hosted ephemeral runners proposed. Checkout persistence off, actions SHA-pinned. Credential trace: store credentials to publisher steps; signing inputs to packaging steps/temporary keychains; Git token to tag/release steps; Pages OIDC to deploy step. No secrets in outputs/artifacts/caches. Remote branch protections, credential scopes, signing cleanup, exact plugin paths and settings unknown. No implemented workflow exists, so no file/line vulnerability claim or patch. Required implementation validation: static workflow/shell checks, provenance/permissions/cache trace and native task compatibility. No builds, tests, publications or settings changes executed.

## R2 partial response — confirmations and clarification

User: "1 confermo 2 jreleaser come cambierebbe 3 ok, per web non ho capito rc? 4 confermo 5 non ho capito"
- Q4 L2 accepted: proposed Axion progression 1.0.0-rc.N to 1.0.0, next patch cycle 1.0.1-rc.N to 1.0.1. Store history and native implementation verification remain factual prerequisites before rollout.
- Q5 L2 accepted: initial Windows/Linux/macOS Apple Silicon scope; Intel and desktop signing/notarization not added in initial scope.
- Q7 partial: Android internal/production and iOS upload boundary accepted; Web RC URL explicitly not understood, remains unanswered.
- Q9 unanswered: asks explanation of retaining JReleaser, not acceptance of gh replacement.
- Q8 unanswered: asks explanation of PR versus release test scope.

Domain modeling: RC means release candidate, a preview of the upcoming stable app; Web RC would be an independently reachable preview of develop. PR checks precede merge; branch release checks precede publication.
Flow lenses: entry/critical paths unchanged; authority Q4 accepted but numeric platform mapping unresolved; transaction/concurrency/retry/partial failure/durability remain Q6; lifecycle Web endpoint remains Q7; completion test coverage remains Q8. Official JReleaser GitHub reference confirms skipTag for externally created tags and asset/release publication. Axion remains sole tag owner if JReleaser retained.
Expand: Q4 opens native platform metadata mapping and retry/concurrency Q6; Q5 opens runner selection and signing boundary details, deferred to L3 after remaining L2 contracts. No new same-level question beyond existing Q6. Level derivation remains pending remaining branch L2 decisions; current turn clarifies unanswered R2 questions rather than opening another round.

## R2 clarification — concrete flow and staging

User asks for concrete show-me, whether Web can use a staging domain, and whether PR CI and release tests are separate. No new final answers inferred.
Proposed two workflows: PR validation with fast Gradle tests/compilation; push release with full agreed test suite and packaging before aggregate gate. Same reusable validation may avoid duplicated configuration; no promotion of PR artifacts into privileged release. JReleaser option visualized as final GitHub release/assets owner using Axion tag, not a competing version authority.
Official GitHub docs confirm one Pages project site per repository and custom subdomain support. Separate staging domain therefore proposed via a separate Pages deployment repository; source stays in LSync. Cross-repository deployment authorization and transport remain unresolved. Existing /rc/ alternative requires preserving both trees in each site deployment, not two independent deploy-pages uploads. Q7 remains unanswered pending staging topology choice; Q8/Q9 remain open. Diagram represents proposals, not deployed workflows.

## R2 partial response — CI accepted

User: "3 possiamo al posto di fare rc fare io.fff.staging etc oppure no= 5 va bene 1 suggerisci di avere jrlease oppure gh?"
Q8 accepted L2: fast PR CI, full required tests and packaging before branch release publication. Exact task inventory remains L3.
Q7 remains open: asks whether custom staging hostname can replace /rc/. Explain hostname does not alter Axion RC version channel; proposed hostname must belong to a controlled DNS domain. Separate Pages deployment requirement remains.
Q9 remains open: asks recommendation. Recommend gh for current GitHub-only desktop file uploads, release notes and existing Axion tag; JReleaser useful if broader packaging/distribution becomes required. Prior JReleaser selection remains until explicit replacement accepted.
Domain-modeling: staging is deployment destination; RC is version channel. They are independent.
Flow lenses: entry and critical path Q8 now settled; exact tests need native task mapping; ownership remains Axion; remote effects/retry/concurrency/durability Q6 unchanged; destination lifecycle Q7 unresolved; completion Q9 unresolved.
Expand: Q8 opens L3 exact PR/full-suite task inventory and shared validation configuration. No new L2 follow-up. Level derivation: validation L2 settled; task inventory fact grounding required before L3 round. No implementation or publication.

## R2 completed checkpoint and R3 frontier

Q7 L2 accepted from "no allora fare folder rc e accettao?": one Pages site, develop at /rc/, main at /. Each deployment must preserve the other channel; separate staging repository proposal dropped.
Q9 L2 accepted from preference for JReleaser followed by "ok continuamo il grilling": retain JReleaser as GitHub release/desktop asset publisher; Axion owns version/tag. gh replacement dropped.

Domain modeling: Web channel is a subtree of one deployed site. A publication attempt can be partially successful; aggregate gate is pre-publication validation, not remote rollback.
Flow lenses: 1 entry confirmed branch pushes/PRs; 2 gate and publisher order retained; 3 version authority Axion, Pages last-good channel state needs durable ownership; 4 independent remote side effects Q6; 5 two pushes and Pages overwrites Q12; 6 retry identity Q6; 7 successful uploads survive failure Q6; 8 artifact lifetime Q10; 9 Pages preserves sibling channel Q12; 10 completion report and release notes Q11. Missing concrete native transport/storage support remains implementation grounding, never inferred from tool choice.
Expand: Q7 adds shared-site concurrency Q12; Q9 adds release-note policy Q11; Q6 artifact handoff split into Q10 to ask one decision at a time. No changed L1 decision.
Level derivation: L2 recovery, artifact, notes and concurrency contracts remain open. L3 native version mapping, exact test tasks, plugin compatibility, signing and Pages storage/transport will follow; not asked in this round.

R3 proposals (all L2, not accepted):
- Q6 partial publication: stop, keep successful destinations, inspect state and resume missing operations on same identity using native supported checks; if state ambiguous, require reconciliation. Alternative abandon attempt and use a new version.
- Q10 artifact contract: publish the already tested/built packages and reuse them on retry while retained; alternative rebuild same source/version with explicit weaker byte-identity guarantee. Expired artifacts must not silently trigger replacement.
- Q11 notes source: automatic notes from repository changes/PRs; alternative curated versioned release notes required before publication.
- Q12 concurrent pushes: preserve every requested branch release, serialize shared version/tag/Pages mutations without canceling publication; alternative coalesce pending work to latest push. Native queue capability must be verified before promising every push is retained.

## R3 partial reply

User: "1 non ce una sorta di dry run per pbblocare 2 che intendi 3 come intendi pero ottenere le note 4 tutti in seq"
Q12 accepted L2: preserve every push and release sequentially, not latest-only cancellation. Native queue support and shared Pages/version state implementation remain to verify.
Q6 unanswered: asks about dry run/preflight. Explain preventive checks reduce failures but cannot guarantee atomic cross-store publication or prevent later network/server failures. Do not infer acceptance of recovery policy.
Q10 unanswered: explain archive once, upload same AAB/IPA/desktop files, reuse exact bytes on retry rather than run packaging again.
Q11 unanswered: clarify proposal is GitHub generated release notes invoked/configured via JReleaser, based on merged PRs/contributors/compare link; not inferred code summaries and not automatically store-localized notes. Direct commits may not provide descriptive PR entries.
Domain model: preflight is validation before remote effects; retry follows actual partial effects. Package reuse refers to the same bytes and source/version.
Flow lenses: concurrency now outcome-settled Q12; authority/side effects/retry/recovery still Q6, durability Q10, observable notes Q11. Entry and gate unchanged. Expand: sequential native queue and version allocation need L3 grounding; no new L2 answer inferred. R3 clarification continues.

## R3 partial reply — native preflight and artifact security

User prefers native dry run, accepts package reuse subject to security and asks whether it resolves partial failure; asks for changelog mechanism.
Q6 partial: native dry-run/preflight selected; no custom cross-store dry-run engine. Residual remote partial failures remain possible; recovery policy not accepted merely by dry-run preference.
Q10 accepted intent with security constraint: reuse packaged artifacts; require trusted branch producer, exact run/artifact identity and digest verification, explicit allowlist of distributable files, no signing keys/credentials or whole workspace, bounded retention and access according to repository visibility. A digest does not itself establish producer trust. Native download integrity mismatch warning must become a blocking condition in publication validation.
Q11 proposal, still unanswered: native JReleaser formatted changelog from Git history using conventional-commits preset; keep uncategorized commits visible. Use generated release body without automatic commit/push of CHANGELOG.md. Proposed RC compares previous RC, stable compares previous stable so final release includes entire cycle. Exact baseline selection remains explicit policy to confirm.
Domain-modeling: artifact integrity/identity enables same-file retry but is not atomic publication; dry run prevents only detectable preflight defects.
Flow lenses: source trust and storage Q10 explicit; remote side effects/recovery Q6 unresolved; changelog completeness and comparison base Q11 unresolved; concurrency Q12 accepted. Expand: artifact access/retention/identity checks require L3 design; changelog proposal does not alter Axion increment policy. No implementation.

## R3 changelog confirmation

User "confermo" following explanation that JReleaser supplies the changelog mechanism.
Q11 L2 accepted: native JReleaser changelog generated from Git history with conventional-commits preset; Axion retains version/tag authority. No additional changelog tool. Proposed RC-versus-stable comparison baseline was not separately confirmed by this short reply; retain as pending detail, not accepted by inference.
Domain-modeling: changelog is generated release content, not version calculation. Flow lenses: completion content owner now JReleaser; Git history and comparison range must be verified. Remote partial-failure gap Q6 remains despite native dry runs and artifact reuse. Expand: native changelog configuration and exact comparison baseline require subsequent configuration decision; no invented implementation. R3 remains open for recovery clarification.

## R3 recovery accepted; remaining L2 follow-ups

User "si, altre domande?" confirms Q6: failed run, preserve exact packages/version, reconcile remote state and resume only missing publications; ambiguous state blocks resume. No unconditional idempotency claim for unverified publisher APIs.
Domain-modeling: failed release is incomplete until required destination states are verified; queued release is a distinct later intent.
Flow lenses: 1 entry unchanged; 2 failure can block subsequent releases Q13; 3 Axion identity unchanged; 4 successful external effects retained; 5 sequential queue accepted but failure policy Q13 open; 6 retries preserve identity; 7 resume only missing after reconciliation; 8 retention/storage implementation pending L3; 9 shared Pages channel state must persist; 10 changelog comparison baseline Q14 open.
Expand Q6: Q13 L2 asks whether later releases wait until failed release reconciled, or may overtake. Recommend wait, avoids later tags/packages racing unresolved previous identity. Q11 clarification Q14 L2 asks RC notes since previous RC in same cycle, stable notes since previous stable; first release uses available initial history, first RC in cycle uses previous stable. Recommend these ranges; alternative every release compares previous tag regardless of channel.
R4 frontier Q13/Q14, all L2. Remaining L3 evidence/decisions include plugin/runtime support, versionCode/build number mapping, native queue preserving every push, exact task suites, signing and Pages sibling preservation transport. These facts are agent-owned, not user quiz questions. No implementation or external mutations.

## R4 partial response — channel-specific failure queue

User: "1 tecnicamente si in prod, in staging pero e piu frequente che falliscano e non debbano essre blocat iono 2 fammi un esemoip"
Q13 L2 accepted: incomplete stable release blocks subsequent production releases; failed RC does not block later RC releases. Successful RC publications remain recorded; do not infer automatic rollback. Preserve serial mutation of shared Pages site and Git version state, without a failed stable permanently blocking RC scheduling.
Q14 unanswered: user requests concrete changelog example.
Domain modeling: channel-specific failure barrier differs from serialization of shared mutable resources. RC failure does not make its successfully published artifacts disappear.
Flow lenses: entry unchanged; critical path splits queue blocking by channel; authority and partial side effects unchanged; concurrency includes stale RC resume risk; retry/partial recovery must not overwrite newer /rc/ content or regress destination channels; durability unchanged; lifecycle and completion reflect published channel state. Expand: native recovery must reject stale channel promotion; precise implementation needs grounding. No automatic cancellation or version reset inferred.
Example proposed for Q14: stable 1.0.0; 1.0.1-rc.1 adds automatic sync; 1.0.1-rc.2 fixes offline login; stable 1.0.1 changelog includes both changes, while rc.2 includes only its new fix. No answer inferred from presentation.

## R4 decisions completed

User confirmed Q14 changelog example: RC compares prior RC in cycle, stable compares prior stable; first RC uses previous stable, first release available history.
User corrected workflow names to release-staging and release-prod and accepted explanation of local tag preparation, post-gate remote tag publication, and immutable commit/version/tag/packages across retries. New pushes represent new releases under Axion policy, subject to production incomplete-release barrier.
Proposed filenames accepted in conversation: ci.yml, release-staging.yml, release-prod.yml. This establishes workflow entrypoints, not verified native task implementation.
Domain-modeling: new release intent differs from retry; local tag differs from remote publication. Flow lenses reuse R4 evidence: channel queue policy settled; tag identity and notes range settled. Artifact integrity, native task behavior, monotonically increasing platform metadata, queue retention, Pages sibling preservation and stale retry checks remain technical grounding/L3 contracts. No further L1/L2 behavior question identified in this checkpoint; no claim of complete/closed grill.
Expand: exact native interfaces and unsupported-requirement alternatives depend on technical research; no new speculative product question. Next route: technical grounding before L3 design and final shared-understanding confirmation. No implementation authorized or executed.
