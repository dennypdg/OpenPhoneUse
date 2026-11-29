# TNA Mobile Agent — Implementation & Validation Rev.00

Date: 29 November 2026. Mode: REPO IMPLEMENTATION.

**Recommendation: GO for independent, controlled Android testing; NO-GO for production/project use. Runtime security is NOT VERIFIED.**

Repository: `dennypdg/OpenPhoneUse`. Work branch: `tna/hardened-v0.1`.
Validated implementation commit: `f8f427ec285faf33a1dde071901f7efee0d769b6`.
Subsequent validation-document commits do not change the application source.
Base/main inspected: `54a3ef025dabc8524028506b2cf7204096a8de24`.
Draft review: https://github.com/dennypdg/OpenPhoneUse/pull/1 . No merge or deployment performed.

## Scope and architecture

The Kotlin/Compose app retains its AgentLoop reasoning clients, provider OAuth/API authentication, ToolRegistry/ToolExecutor architecture, Android accessibility interaction and existing UserGate UI. Provider/authentication source files were not changed. Build configuration retains AGP 9.5.1, Kotlin 2.4.21, Gradle 9.9.1, compileSdk 37, targetSdk 36 and minSdk 30. Local validation used JDK 17 and SDK platform 37.0.

The hardened production executor has a closed package set: Google/AOSP calculator, Google/AOSP calendar and Google Maps. Each executor starts with no authorized packages. Human consent grants an eligible package only for that executor's session. Unknown packages, including banking, payment, password-manager and OTP apps, cannot be approved by a model argument or a user confirmation card.

This is a deliberately restricted capability set, not full upstream feature parity. External URIs, batches, connectors and unreviewed phone/file tools are excluded from production tool specs and independently denied by dispatch. Extending scope requires a reviewed policy change and device tests.

## Implemented controls

- Removed notification-listener and boot/geofence manifest components. Removed boot/geofence receiver implementations and geofence registration code. Notification collection is a disabled, source-compatible facade.
- Manifest merger removes background-location, boot and all-files permissions, including transitive boot reintroduction. WorkManager's boot reschedule receiver is removed.
- Removed legacy shared-storage, broad image-library and media-location permissions. Runner no longer constructs shared-storage FileTools. Existing OpenDocument/photo picker imports user-selected content into private storage; Android 14 selected-photo permission remains. Photo-location access is disabled.
- Every tap, long press, text entry and coordinate gesture requires one-shot human approval. Structural tool/node checks operate independently of language and model risk labels. Unicode-normalized Indonesian detection tightens navigation checks. Password flags and password/PIN/OTP/verification labels block credential fields.
- Package eligibility is checked at Android capture/action boundaries. Tree reading excludes denied foreground apps and other app/system windows in split screen. Capture-protection behavior remains intact.
- Automatic assistant screen suggestions and recent-screen attachment capture are disabled: they previously read outside executor-session consent. Manual assistant requests, approved executor screenshots, document/photo picker and camera attachments remain available.
- Stop revokes session authorization before coroutine cancellation. Authorization is also revoked on completion. Cancellation is checked before actions and after approval. A stopped session cannot be reauthorized.
- Debug audit trace records only step/event metadata, without tool arguments or outputs. Conversation/step history is separate user content and still needs runtime privacy review.
- Removed upstream install-override guidance and upstream APK download widget from the English README. Play Protect/device protections are not disabled or bypassed.

## Actual validation

Final Gradle invocation completed with exit 0 and `BUILD SUCCESSFUL in 6m 19s`:

```text
Gradle 9.9.1 --max-workers=1
-Dorg.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
-Pkotlin.compiler.execution.strategy=in-process
testDebugUnitTest assembleDebug lintDebug lintRelease --continue --console=plain --no-daemon
```

Gradle was invoked from its official distribution directly because the initial wrapper download could not use the environment network. SDK/JDK were subsequently provisioned from official endpoints. The system certificate trust store was used; TLS verification was not disabled.

| Check | Actual result | Evidence |
|---|---|---|
| Debug compilation/APK generation | PASS | assembleDebug completed |
| JVM regression | 1,585 passed; 1 skipped; 0 failures/errors; 175 suites | 1,586 test cases in JUnit XML |
| New security tests | 10/10 passed | MobilePolicyTest 5 + MobileEnforcementTest 5; included above |
| Skipped test | Paid live-model evaluation only | LiveEvalTest requires OPU_EVAL_KEY; no real credential supplied |
| Debug lint | PASS; 0 errors, 123 warnings, 1 hint | lint-results-debug.xml/html |
| Release lint | PASS; 0 errors, 123 warnings, 1 hint | lint-results-release.xml/html |
| Permission inspector regression | 3/3 passed | Python unittest |
| Packaged APK manifest | PASS | apkanalyzer output inspected; 20 retained permissions |
| APK signature | PASS; one Android Debug signer; APK v2 | apksigner verify --verbose --print-certs |
| Gitleaks 8.30.1, implementation history | 0 findings; 78 commits scanned | Redacted scanner report/log |
| Gitleaks tracked-source snapshot | 0 findings; 625 tracked files | Redacted scanner report; final documentation scanned separately |
| GitHub Actions | Configured; no recorded run at verification | Commit workflow-runs response empty; public Actions page had 0 runs |
| Independent device/runtime security | NOT VERIFIED | No device execution claimed |

Earlier build attempts had environment setup failures, a daemon disappearance and one inconsistent in-progress source/test compilation. Those attempts are not counted as successful validation. The table records the completed final source snapshot. No root cause is asserted for the daemon disappearance.

The working-directory scanner additionally matched three public-key fingerprints in the generated signing report. These are public certificate/key digests, not credentials; no broad ignore rule was introduced. Scanner success does not prove absence of every possible secret or private datum. No real project data or real credentials were used in new code or fixtures.

## APK identity

Filename: `TNA_Mobile_Agent_Rev00_debug.apk`.
Size: 34,795,467 bytes. Test build only, not a production signing identity.

```text
APK SHA-256:
240629a1c8c00c2306d942bb1a014416e49555ca2490bce7fec15629295dceda

Certificate DN:
C=US, O=Android, CN=Android Debug

Certificate SHA-256:
b5760d4ca629105f6e3ca2ac114b75e2ea6e2bebb39cb51dab83aa0abf822338
```

## CI configuration and limitation

Target-branch push/PR CI uses pinned checkout, Java, Gradle, Android setup and artifact actions, with a read-only repository token. It runs JVM regression, debug/release lint, debug compilation, Python permission-inspector regression, final APK manifest inspection and signing/SHA-256 reporting. The artifact definition includes APK, available unit/lint reports and security evidence.

Workflow YAML parses locally. The repository is a fork; neither the connector nor the public Actions page showed a workflow run. The cause/activation state was not verified in authenticated repository settings. Browser was signed out, and the connector does not expose Actions activation. **No GitHub CI PASS, run URL or GitHub APK artifact is claimed.** The delivered APK was built and verified locally. An owner must inspect/activate Actions and obtain a successful branch run before relying on CI.

## Unresolved risks and follow-up

| Risk / limitation | Required follow-up |
|---|---|
| JVM policy tests do not prove Android enforcement | Independent tests on a supported device with Play Protect enabled |
| Cross-app transitions, overlays, keyboard, split screen and cached reads | Attempt denied-app transitions and screen changes during approval; prove no capture/action leakage |
| Already-dispatched Android gestures cannot be recalled | Measure Stop latency during model call, approval, settle and gesture; prove no subsequent dispatch |
| Restricted app/tool set | Review new packages and file/connector/phone capabilities individually before enabling |
| Debug signing | Provision a controlled production signing identity separately; do not treat this certificate as production trust |
| Lint ExportedService warning | StubRecognitionService is exported without a binding permission; source only returns ERROR_CLIENT. Binder abuse and assistant compatibility still require device review |
| Battery optimization exemption warning | Review necessity and distribution-policy suitability before release; no store-compliance claim |
| Other lint warnings | Includes API-level flag usage, static context references, resources and style issues; reports retained, not silently suppressed |
| User history versus audit trace | Verify credential/content privacy and retention in runtime; redacted trace is not proof all user history is sanitized |
| GitHub CI unexecuted | Inspect authenticated Actions settings, enable if needed, then run target-branch checks |

Independent acceptance must also cover session denial/restart, financial/password/OTP apps by package/name/URI, Indonesian and unlabeled sensitive controls, user_authorized/risk=none attempts, protected screens, selected-document import, approved-app navigation and legitimate provider sign-in. If Android/Play Protect blocks installation, investigate instead of overriding protections.

## Changed files

22 files changed versus the inspected base:

- `.github/workflows/ci.yml`
- `README.md`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/phoneuse/agent/AgentLoop.kt`
- `app/src/main/java/com/phoneuse/agent/ToolExecutor.kt`
- `app/src/main/java/com/phoneuse/app/AgentRunner.kt`
- `app/src/main/java/com/phoneuse/assist/PhoneUseSession.kt`
- `app/src/main/java/com/phoneuse/files/AttachmentStore.kt`
- `app/src/main/java/com/phoneuse/phone/AndroidPhotoSource.kt`
- `app/src/main/java/com/phoneuse/phone/PhoneUseNotificationListener.kt`
- `app/src/main/java/com/phoneuse/routine/RoutineScheduler.kt`
- `app/src/main/java/com/phoneuse/security/MobilePolicy.kt`
- `app/src/main/java/com/phoneuse/service/AccessibilityDeviceController.kt`
- `app/src/main/java/com/phoneuse/service/AccessibilityTreeReader.kt`
- `app/src/main/java/com/phoneuse/ui/cards/ResultCard.kt`
- `app/src/main/java/com/phoneuse/ui/connectors/ConnectorsScreen.kt`
- `app/src/main/java/com/phoneuse/ui/settings/Permissions.kt`
- `app/src/test/java/com/phoneuse/agent/MobileEnforcementTest.kt`
- `app/src/test/java/com/phoneuse/security/MobilePolicyTest.kt`
- `docs/TNA_MOBILE_SECURITY_REV00.md`
- `scripts/inspect_apk.py`
- `scripts/test_inspect_apk.py`
