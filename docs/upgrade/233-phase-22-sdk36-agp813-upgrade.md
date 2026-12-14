# 233 — Phase 22: Android 16 (SDK 36) & AGP 8.13 Platform Upgrade

## 1. Charter
Raise compile/target from Android 15 (API 35) to Android 16 (API 36) on the latest stable
AGP 8.x line, migrate the one deprecated activity-result call site, remove the dead
`GoogleMap` shim, and close out the Phase 21 residual list (`232` §6 items 1, 2, 4, 5
partially, and the javac deprecation note in item 3). Candidate: `3.2.0-rc1` (versionCode 6).
Min SDK stays API 24. Note: Phase 21 changes were still uncommitted when Phase 22 started;
both phases sit in the same working tree.

## 2. Toolchain Selection Evidence (observed Dec 2026)
- Google Maven `com.android.tools.build:gradle` metadata: latest stable 8.x = **8.13.2**;
  stable 9.x up to 9.5.3 exists but requires Gradle 9.1+ (9.5→Gradle 9.6.0).
- Official AGP compatibility (developer.android.com): AGP 8.13 → min Gradle 8.13,
  maximum supported API 36.1, default SDK Build-Tools 35.0.0, JDK 17.
  API 36 requires AGP ≥ 8.9.1; choosing 8.13.2 (latest 8.x) over a bare 8.9.1 bump.
- Gradle 8.14.3 distribution verified reachable (HTTP 200) and paired with AGP 8.13.x
  in ecosystem guidance; chosen over bare-minimum 8.13.
- Kotlin support table (developer.android.com/build/kotlin-support): Kotlin 2.3 →
  AGP 8.2.2–8.13 (R8 8.13.19, bundled with AGP 8.13.2). Kotlin 2.4 needs R8 9.1.29
  (AGP 9 line) — rejected for this phase. Maven Central latest stable Kotlin = 2.5.0;
  **2.3.21** selected as the documented AGP-8.13 pairing. Zero `.kt` sources in the app,
  so KGP risk is limited to plugin application (verified by green build).
- **AGP 9.5 / Gradle 9 / API 37 deferred to Phase 23** as its own migration
  (built-in Kotlin and DSL-removal surface should not be conflated with the SDK 36 move).

## 3. Changes Delivered
| Area | Change |
|---|---|
| SDK platform | Installed `platforms;android-36` (build-tools stays 35.0.0, AGP 8.13 default). |
| `gradle/libs.versions.toml` | AGP 8.9.0→**8.13.2**, Kotlin 2.1.0→**2.3.21**. All library versions unchanged (Phase 21 set already compiles against 36; no forced library floor triggered). |
| Gradle wrapper | Distribution 8.12→**8.14.3**; wrapper regenerated (`gradlew wrapper --gradle-version 8.14.3`): jar 59,203→43,764 bytes, scripts refreshed. Post-regen `gradlew --version` = Gradle 8.14.3, and full build re-run green. (One transient `'ASE_NAMECLASSPATHAPP_HOME*'` cmd error during regen was the running batch script being rewritten mid-execution; regenerated `gradlew.bat` is uniform CRLF and verified working.) |
| `app/build.gradle.kts` | `compileSdk`/`targetSdk` 35→36, versionCode 5→6, `3.1.0-rc1`→`3.2.0-rc1`. Build-tools not pinned (AGP default 35.0.0). |
| Predictive back | `android:enableOnBackInvokedCallback="true"` on `<application>` (default-on at target 36; made explicit). Verified zero `onBackPressed`/`OnBackPressedCallback` overrides in sources, so framework predictive pop applies unchanged. |
| Dead shim removal | Deleted `GoogleMap.java` (forwarding shim to `MapActivity`, never set a content view, unreachable callbacks), `activity_google_map.xml`, and its manifest entry. Pre-removal grep: no `GoogleMap.class` intents, no `ActivityGoogleMapBinding` refs (GMS `com.google.android.gms.maps.GoogleMap` type in `MapActivity` is unrelated and retained). |
| Deprecated API migration | `CreateReliefRequestActivity`: `startActivityForResult`/`onActivityResult` (the sole javac deprecation note) → `ActivityResultLauncher<Intent>` with `StartActivityForResult` contract, registered as a field initializer; identical extras (`LATITUDE`/`LONGITUDE`/`ADDRESS`), `RESULT_OK` gate, and UI updates preserved. `MapActivity` producer side (`setResult`) unchanged. |
| CI | setup-android packages → `platforms;android-36 build-tools;35.0.0 platform-tools`. |
| Docs/invariants | `AGENTS.md`, README stack/prerequisites/status, roadmap Phase 22 section (this doc). |

## 4. Verification Evidence (observed, this session)
Command: `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --console=plain`
- Run 1 (SDK 36 + AGP 8.13.2 + Gradle 8.14.3 + Kotlin 2.3.21 + shim removal): **BUILD SUCCESSFUL, exit 0** (3m 25s incl. first-time downloads); sole javac note named `CreateReliefRequestActivity` deprecated API.
- Run 2 (after ActivityResult migration): **BUILD SUCCESSFUL, exit 0**; deprecation note gone.
- Run 3 (after wrapper regeneration): **BUILD SUCCESSFUL, exit 0** (up-to-date tasks; wrapper scripts do not affect task inputs).
- Unit tests: **202 tests / 37 suites, 0 failures, 0 errors, 0 skipped** — unchanged from Phase 20/21 baselines.
- Lint: **0 errors, 318 warnings** (down from 355 at Phase 21 under AGP 8.9 lint; remaining warnings pre-existing classes, zero errors).
- APK: `app-debug.apk`, 10,947,764 bytes, SHA-256 `57FA43A881280A3F64BF031A965C52ACCAE4E7AEFCA1BF3362B5336FF74A97D2`.
- `aapt2 dump badging`: `versionCode='6' versionName='3.2.0-rc1' platformBuildVersionCode='36' compileSdkVersion='36'`, `targetSdkVersion:'36'`, `minSdkVersion:'24'`.
- 16 KB page size: APK contains **zero `.so` entries** (app ships no native code; Play Services/Firebase are runtime GMS components); `zipalign -c -P 16` → *Verification succesful*, exit 0.
- Instrumented (device/emulator) tests and on-device visual QA: **Not Measured** (no device attached).

## 5. Android 16 (API 36) Behavior Audit for This App
- Predictive back: default-enabled at target 36; no custom back handling exists to break. Explicit manifest opt-in added.
- Edge-to-edge: already compliant since Phase 21 (`SystemBarInsets` on all 14 activities).
- Large-screen orientation/resizability restrictions removed at target 36: manifest declares no `screenOrientation` locks; ScrollView/NestedScrollView form layouts remain usable on large screens (visual QA Not Measured).
- No foreground services, no `BroadcastReceiver` dynamic-registration surface changes needed; no health/photo-picker permissions requested.
- Safer-intents/intent-redirection hardening: app intents are explicit (in-app activities) except the `tel:999` dialer intent (`ACTION_DIAL`, unchanged since Phase 1 invariant).

## 6. Residuals / Phase 23 Candidates
1. **AGP 9.5.3 + Gradle 9.6 + API 37** migration (built-in Kotlin; remove `kotlin-android`
   plugin application if/when no `.kt` sources exist; DSL removal audit).
2. Lint warning burn-down: 318 warnings (categorize and fix in batches; 0 errors today).
3. First Kotlin source adoption decision (currently 0 `.kt` files; KGP 2.3.21 applied unused).
4. On-device/emulator instrumented run + edge-to-edge/predictive-back visual QA (Not Measured since Phase 21).
5. Commit Phase 21 + 22 working-tree changes (both currently uncommitted).

## 7. Completion Gate
SDK 36 platform/target delivered on AGP 8.13.2/Gradle 8.14.3/Kotlin 2.3.21, wrapper
regenerated and verified, deprecated activity-result API eliminated, dead shim removed,
202/202 unit tests passing, lint 0 errors, APK attested, 16 KB alignment verified.
Phase 22 complete.
