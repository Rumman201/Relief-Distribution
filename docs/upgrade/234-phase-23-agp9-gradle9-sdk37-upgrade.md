# 234 — Phase 23: AGP 9.5, Gradle 9.6 & Android 17 (SDK 37) Migration

## 1. Charter
Migrate from the AGP 8 line to **AGP 9.5** (built-in Kotlin, new DSL), **Gradle 9.6**,
and **Android 17 (API 37)** compile/target. Candidate: `3.3.0-rc1` (versionCode 7).
Min SDK stays API 24. Phases 21–23 remain uncommitted in one working tree (33+ paths).

## 2. Selection Evidence (observed Dec 2026)
- Google Maven AGP metadata: latest stable **9.5.3** (9.6.0 is alpha-only).
  Official compatibility table: AGP 9.5 → min Gradle **9.6.0**; API 37 requires AGP ≥ 9.1.1;
  AGP 9.5 supports up to API 37.2. Gradle 9.6.0 distribution verified reachable (HTTP 200).
- Official AGP 9.0 migration guide (developer.android.com/build/migrate-to-built-in-kotlin):
  built-in Kotlin is on by default; **applying `org.jetbrains.kotlin.android` is an error** —
  remove it from module, root, and version catalog. AGP 9.5 carries a runtime dependency on
  KGP 2.2.10 (built-in Kotlin version is AGP-managed; no KGP version declared by the project).
  `jvmTarget` under built-in Kotlin defaults to `compileOptions.targetCompatibility` (17 here).
- AGP 9 defaults flipped (`android.builtInKotlin`, `android.newDsl`, `android.uniquePackageNames`,
  `android.useAndroidx`: false→true). Project uses none of the legacy variant APIs, kapt, or
  `kotlinOptions` (Phase 21 already used the modern `kotlin.compilerOptions` — now also removed,
  see §3), so new-DSL exposure is nil.
- google-services plugin: latest stable **4.6.0** (project was on 4.4.3); AGP-dependent plugins
  require latest versions for AGP 9 — bumped in lockstep.
- SDK packages: `platforms;android-37.0` + `build-tools;36.0.0` installed via sdkmanager.
  (37.1/37.2 platforms also exist; 37.0 chosen — compileSdk granularity matches 35/36 pattern.)

## 3. Changes Delivered
| Area | Change |
|---|---|
| AGP / Gradle | AGP 8.13.2→**9.5.3**; Gradle 8.14.3→**9.6.0**; wrapper regenerated (jar+scripts; `gradlew --version` = 9.6.0, exit 0; one transient cmd glitch during regen = running batch rewritten mid-execution, final scripts uniform CRLF and verified). |
| Built-in Kotlin migration | Removed `kotlin-android` plugin from app module, root build file, and version catalog; removed `kotlin` version (2.3.21) and the Phase 21 `kotlin { compilerOptions { jvmTarget } }` block — built-in Kotlin defaults jvmTarget to Java 17 `compileOptions`, and the app has 0 `.kt` sources. `compileDebugKotlin NO-SOURCE` confirms built-in Kotlin active. |
| google-services | 4.4.3→**4.6.0** in version catalog. |
| SDK platform | `compileSdk`/`targetSdk` 36→37; versionCode 6→7; `3.3.0-rc1`; manifest `tools:targetApi` 36→37; CI setup-android → `platforms;android-37.0 build-tools;36.0.0`. |
| gradle.properties cleanup | Removed `android.useAndroidX=true` and `android.nonTransitiveRClass=true` (legacy spellings; AGP 9 defaults both behaviors on). Verified: green build before and after removal — properties were inert under AGP 9.5. |
| Library versions | Unchanged (all Phase 21/22-pinned AndroidX/Firebase/Play Services versions compile against SDK 37; CheckAarMetadata passes). Outdated-library notices deferred (§6). |

## 4. Verification Evidence (observed, this session)
Command: `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --console=plain`
- Baseline (Phase 22 toolchain): BUILD SUCCESSFUL exit 0 (10s, up-to-date) before any Phase 23 edit.
- Run 1 (AGP 9.5.3 + Gradle 9.6.0 + SDK 37 + built-in Kotlin + gms 4.6.0): **BUILD SUCCESSFUL, exit 0** (5m 52s incl. downloads), 51 tasks executed — no DSL/plugin fallout; log free of DSL/property warnings.
- Run 2 (after gradle.properties cleanup): BUILD SUCCESSFUL exit 0. Run 3 (after wrapper regeneration): BUILD SUCCESSFUL exit 0, APK hash unchanged.
- Unit tests: **202 tests / 37 suites, 0 failures, 0 errors, 0 skipped** — baseline count preserved across Phases 20–23.
- Lint: **0 errors, 317 warnings** (AGP 9.5 lint; categories in §6). No target-37-specific errors.
- APK: `app-debug.apk`, 10,905,795 bytes, SHA-256 `278CA0CB4FD8E1A77D6E1527050C322C8328AEB9A26DB270B4CFC0F2047F1410`.
- `aapt2 dump badging`: `versionCode='7' versionName='3.3.0-rc1' platformBuildVersionCode='37' compileSdkVersion='37' targetSdkVersion:'37' minSdkVersion:'24'`.
- 16 KB alignment: `zipalign -c -P 16 -v 4` (build-tools 36) → *Verification successful*, exit 0. (BT36 zipalign still requires the positional `<align>` argument alongside `-P`.)
- Instrumented/on-device QA: **Not Measured** (no device attached; unchanged since Phase 21).

## 5. Android 17 (API 37) Behavior Audit for This App
Source: official *Behavior changes in Android 17* (fetched this session). Grep-verified
absences in `app/src/main`: RemoteViews/AppWidget, BluetoothSocket/NsdManager, System.load,
ContactsContract, Telephony.Sms/SmsRetriever, MessageQueue reflection/setAccessible,
setContentCaptureEnabled, MODE_BACKGROUND_ACTIVITY_START_ALLOWED — **zero matches**.
- **Not applicable**: RemoteViews memory ceiling (no widgets), lock-free MessageQueue +
  static-final reflection hardening (no reflection), ACCESS_LOCAL_NETWORK (no LAN discovery;
  permission deliberately NOT added per scoped-permissions invariant), SMS OTP 3-hour delay
  (no SMS reads), CP2 PII/SQL restrictions (no contacts access), Safer Native DCL (zero `.so`),
  background-audio hardening (no audio), BluetoothSocket read semantics (no sockets),
  ContentCapture deprecation (API never called).
- **Platform-defaulted, no code needed**: password masking for physical keyboards
  (`show_passwords_physical`, benefits Login/SignUp fields), CJKV IME accessibility events
  (standard TextViews), ECH for TLS (library/server-negotiated; optional `<domainEncryption>`
  config not required), Certificate Transparency default-on at target 37 (Firebase endpoints
  are CT-covered; existing `network_security_config.xml` unchanged), large-screen restriction
  opt-out removal (no orientation locks declared).
- **Watch item**: BAL hardening (`IntentSender`/granular modes) — app launches activities only
  from foreground UI click handlers; no change required now, lint will flag legacy patterns if added.

## 6. Residuals / Phase 24 Candidates
1. **Library major bumps** (lint `GradleDependency` x11, observed): Firebase BOM 33.12.0→35.3.0,
   firebase-auth 23.1.0→25.0.0, firebase-database 21.0.0→23.0.1, play-services-auth 21.4.0→22.0.0,
   play-services-maps 19.1.0→20.1.0, appcompat 1.7.1→1.8.0, material 1.13.0→1.14.0,
   activity 1.10.0→1.13.0, lifecycle 2.9.1→2.11.1, constraintlayout 2.2.1→2.2.2.
   (Major-version jumps need per-library API audit; BOM-managed versions may move together.)
2. **Lint burn-down**: 317 warnings — HardcodedText ×161, SetTextI18n ×30 (string-resource
   extraction workstream), UnusedResources ×26 (per-resource reference audit before deletion),
   Overdraw ×13, ContentDescription ×13, UseCompoundDrawables ×9, ButtonStyle ×9, IconLocation ×9.
3. First Kotlin source adoption under built-in Kotlin (KGP 2.2.10 AGP-managed; raise via a
   root-level Kotlin plugin declaration ≥2.2.10 if a newer compiler is ever required).
4. On-device instrumented run + visual QA for predictive back / edge-to-edge / API 37 defaults.
5. Commit Phases 21–23 working-tree changes.

## 7. Completion Gate
AGP 9.5.3 + Gradle 9.6.0 + SDK 37 delivered with built-in Kotlin migration complete, wrapper
regenerated and verified, 202/202 unit tests passing, lint 0 errors, APK attested, 16 KB
alignment verified, API 37 behavior audit dispositioned per-feature. Phase 23 complete.
