# TNA Mobile Agent — Implementation Rev.00

Scope: `tna/hardened-v0.1`. Review candidate; NO-GO for deployment until Android build/regression/independent runtime checks pass.

## Enforcement

- Reasoning clients, OAuth/API authentication, accessibility security flags and Play Protect remain unchanged.
- No background-location, boot, all-files permission or notification-listener component in source manifest. Boot/geofence handlers removed. Notification collection implementation replaced with disabled compatibility facade.
- No external storage FileTools is constructed by the runner. Existing Android OpenDocument attachment picker imports only user-selected content into private storage. Raw filesystem tool requests are denied. Bulk shared-library photo access remains a legacy capability in source and needs further reduction; it is not offered by the hardened dispatcher.
- Closed eligible package set: Google/AOSP calculator, Google/AOSP calendar, Google Maps. Unknown packages (including all banking/payment/password/OTP apps) denied; no model-provided additions. Every eligible package starts unauthorized and requires local human consent per executor session.
- All taps, text entry, long presses and coordinate gestures require one-shot human confirmation regardless of language or model risk claims. Password fields blocked. Indonesian detection (Unicode normalized) tightens navigation checks; structural tool/node checks provide an independent baseline.
- External URIs, batches, file tools, connectors and unreviewed phone tools fail closed. They remain in upstream tool specs for compatibility but cannot dispatch in production. This is a deliberate functionality limitation, not proof of core regression acceptance.
- Foreground eligibility rechecked at Android interaction/capture boundaries, including assistant/attachment callers. Own app and unknown/system windows fail closed. Potential accessibility overlay/keyboard usability must be checked on-device.
- Existing Stop UI cancels the run; runner revokes session before cancellation, before stop-and-wait, and on completion. Coroutine cancellation is checked before operations and after approval. Already-dispatched Android gestures cannot be recalled; independently test stop latency and races.
- Debug audit trace contains step and completion event only, no tool arguments or outputs. Existing conversation history and UI step history are user content, not sanitized audit logs; broader privacy review remains required.

## Validation

Local Gradle build/test/lint attempted; blocked before Gradle installation by unavailable network to services.gradle.org. No Android SDK or cached Gradle is installed here. This is BLOCKED, not PASS.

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

Runtime security: NOT VERIFIED. No credentials or real project data intentionally introduced; repository-wide/history secret scanning not yet established.
