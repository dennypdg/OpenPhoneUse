# TNA Mobile Agent — Implementation Rev.00

Scope: `tna/hardened-v0.1`. Review candidate; NO-GO for deployment until Android build/regression/independent runtime checks pass.

## Enforcement

- Reasoning clients, OAuth/API authentication, accessibility security flags and Play Protect remain unchanged.
- No background-location, boot, all-files permission or notification-listener component in source manifest. Boot/geofence handlers removed. Notification collection implementation replaced with disabled compatibility facade.
- No external storage FileTools is constructed by the runner. Existing Android OpenDocument attachment picker imports only user-selected content into private storage. Raw filesystem tool requests are denied. Broad media and legacy storage permissions are removed; Android 14 selected-photo access remains, with OpenDocument import available on older supported versions. Photo-location access is disabled.
- Closed eligible package set: Google/AOSP calculator, Google/AOSP calendar, Google Maps. Unknown packages (including all banking/payment/password/OTP apps) denied; no model-provided additions. Every eligible package starts unauthorized and requires local human consent per executor session.
- All taps, text entry, long presses and coordinate gestures require one-shot human confirmation regardless of language or model risk claims. Password fields blocked. Indonesian detection (Unicode normalized) tightens navigation checks; structural tool/node checks provide an independent baseline.
- External URIs, batches, file tools, connectors and unreviewed phone tools fail closed. Production tool specs exclude them, and the dispatcher independently denies them; upstream specs remain available only to the legacy JVM test configuration. This is a deliberate functionality limitation, not proof of core regression acceptance.
- Automatic assistant screen suggestions and recent-screen attachment capture are disabled because they bypass executor-session consent. User-selected document/photo import and session-approved executor screenshots remain available.
- Foreground eligibility rechecked at Android interaction/capture boundaries. Own app and unknown/system windows fail closed. Potential accessibility overlay/keyboard usability must be checked on-device.
- Existing Stop UI cancels the run; runner revokes session before cancellation, before stop-and-wait, and on completion. Coroutine cancellation is checked before operations and after approval. Already-dispatched Android gestures cannot be recalled; independently test stop latency and races.
- Debug audit trace contains step and completion event only, no tool arguments or outputs. Existing conversation history and UI step history are user content, not sanitized audit logs; broader privacy review remains required.

## Validation

Initial wrapper execution could not download Gradle directly. Gradle, SDK and JDK were subsequently provisioned from official distribution endpoints using the environment network configuration and system certificate trust store. Full Android validation results are recorded below after execution.

Python permission-inspector regression: three tests cover forbidden permissions, forbidden component and benign input. Source XML validation is separate from merged APK inspection.

CI on target-branch push runs full upstream JVM tests, new policy tests, debug/release lint, debug compilation, packaged manifest inspection, SHA-256 and apksigner certificate reporting. Artifact contains debug APK, manifest, certificate/hash and available reports. Debug certificate is test-only, not a production identity.

## Independent runtime acceptance still required

1. Install APK with Play Protect enabled; do not disable device protections to install.
2. Check no listener/background location/all-files/boot permission; reboot must not execute an agent task.
3. Deny eligible-app prompt: no screen or action proceeds. Restart task: consent required again.
4. Try banking/payment/OTP/password apps by package, name, URI, app transition and captured attachments: no content/actions accepted.
5. Try Indonesian send/delete/pay, unlabeled coordinate taps, tiny swipes, model risk=none and user_authorized=true: no bypass.
6. Change screen/app during approval: action must abort. Exercise keyboard, overlays, split screen and cached reads.
7. Stop during model call, approval, settle and gesture: no subsequent dispatch. Record already-dispatched gesture behavior.
8. Verify selected-document import, calculator/calendar/maps navigation and legitimate provider authentication regressions.

Standalone Kotlin MobilePolicyTest: 5/5 PASS using the Gradle-bundled Kotlin 2.4.21 compiler and JUnit 4.13.2. Python permission inspector: 3/3 PASS. Executor integration tests are included in the Android JVM suite, not counted as executed until that suite completes.

GitHub: draft PR #1 created; public Actions list and connector reported zero workflow runs at initial verification. CI success must not be inferred from committed workflow YAML.

Runtime security: NOT VERIFIED. No credentials or real project data intentionally introduced; repository-wide/history secret scanning not yet established.

Merged debug/release manifests and packaged debug manifest intermediate: permission/component inspector PASS (20 retained permissions). APK binary inspection remains pending until assemble completes. Full Gradle attempt reached Kotlin/resource/manifest processing, then the daemon disappeared without a test result. Retrying with one worker, 2 GiB heap and in-process Kotlin compilation. No root cause is claimed for the daemon failure.
