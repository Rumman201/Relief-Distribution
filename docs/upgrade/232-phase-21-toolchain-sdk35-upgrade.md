# 232 — Phase 21: Toolchain & Android 15 (SDK 35) Platform Upgrade

## 1. Charter
Complete the toolchain modernization found in-progress in the working tree and raise the
platform target from Android 14 (API 34) to Android 15 (API 35). Minimum SDK stays API 24.
Candidate: `3.1.0-rc1` (versionCode 5).

## 2. Baseline Evidence (before Phase 21 changes)
- Uncommitted bump present: Gradle 8.9→8.12, AGP 8.7.3→8.9.0, Kotlin 1.9.23→2.1.0,
  Firebase BOM 33.8.0→33.12.0, AndroidX Activity 1.9.3→1.10.0, Lifecycle 2.8.7→2.9.1,
  Material 1.12.0→1.13.0, Play Services 21.3.0→21.4.0 / Maps 19.0.0→19.1.0
  (`gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`).
- Baseline run `testDebugUnitTest assembleDebug`: **FAILED (exit 1)** —
  `androidx.activity:activity:1.10.0 requires compile against version 35 or later;
  :app is currently compiled against android-34` (CheckAarMetadataTask).
  The bumped dependencies cannot build at compileSdk 34; SDK 35 is mandatory, not optional.
- Environment: OpenJDK 17.0.21, only `android-34` platform / build-tools 34.0.0 installed.
- Sources: 123 Java files, **0 Kotlin files** (Kotlin plugin applied but unused).
- No window-insets handling anywhere; theme set `statusBarColor`/`navigationBarColor`
  (ignored under enforced edge-to-edge at targetSdk 35).
- Dead template `MainActivity.java` + `activity_main.xml` ("Hello World!") still present,
  absent from the manifest — contradicting the Phase 2 elimination claim in
  `05-master-roadmap.md`. `GoogleMap.java` is a forwarding shim to `MapActivity`
  (no content view; left untouched, see §6).

## 3. Changes Delivered
| Area | Change |
|---|---|
| SDK platform | Installed `platforms;android-35` + `build-tools;35.0.0` via sdkmanager (licenses accepted). |
| `app/build.gradle.kts` | `compileSdk` 34→35, `targetSdk` 34→35, versionCode 4→5, versionName `3.0.0-rc1`→`3.1.0-rc1`; explicit Kotlin `jvmTarget = JVM_17` (`kotlin { compilerOptions }`, Kotlin 2.1 form). |
| Edge-to-edge | New `SystemBarInsets.apply(ComponentActivity, View)`: `EdgeToEdge.enable()` + system-bar insets added on top of each root view's existing padding. Wired into all 14 content activities before `setContentView`. |
| Theme | Removed `android:statusBarColor` / `android:navigationBarColor` (ignored at targetSdk 35); kept light-bar flags. |
| Manifest | `tools:targetApi` 31→35. |
| Dead code | Deleted template `MainActivity.java` and `activity_main.xml` (no manifest entry, no other references in `app/src`). |
| CI | `.github/workflows/android.yml`: added `android-actions/setup-android@v3` step installing `platforms;android-35 build-tools;35.0.0 platform-tools` (runner no longer relied on to pre-provide the platform). |
| Toolchain (pre-existing bump, now verified) | Gradle 8.12, AGP 8.9.0, Kotlin 2.1.0, Firebase BOM 33.12.0, Activity 1.10.0, Lifecycle 2.9.1, Material 1.13.0, AppCompat 1.7.1, ConstraintLayout 2.2.1, Play Services Auth/Location 21.4.0, Maps 19.1.0, GMS plugin 4.4.3, Mockito 5.17.0, Espresso 3.7.0, AndroidX Test JUnit 1.3.0. |

## 4. Verification Evidence (observed, this session)
Command: `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --console=plain`
First attempt failed fast on `EdgeToEdge.enable(Activity)` (requires `ComponentActivity`);
helper signature narrowed (all activities extend `AppCompatActivity`), re-run:

- **BUILD SUCCESSFUL, exit 0** (1m 26s, 50 actionable tasks).
- Unit tests: **202 tests / 37 suites, 0 failures, 0 errors, 0 skipped** (test-report XML sums) — identical count to the Phase 20 baseline, zero regressions.
- Lint: **0 errors**, 355 warnings (lintDebug exit 0; no EdgeToEdge/targetSdk-related issues reported).
- APK: `app-debug.apk`, 10,832,136 bytes, SHA-256
  `E2F28177F3EE5096FA3C992A8E69585C518383FF3E56C63531B35E3A899F85D2`.
- `aapt2 dump badging` confirms baked metadata: `versionCode='5' versionName='3.1.0-rc1'`,
  `compileSdkVersion='35'`, `targetSdkVersion:'35'`, `minSdkVersion:'24'`.
- Instrumented (device/emulator) tests: **Not Measured** — no device attached this session.

## 5. Compatibility Notes for Targeting API 35
- Enforced edge-to-edge: handled via `SystemBarInsets` on every screen (root padding =
  layout padding + system-bar insets, so `activity_create_relief_request` keeps its 16dp).
- No foreground services exist in the app (no `<service>` in manifest, no
  `startForeground` in sources), so API 35 FGS-type restrictions do not apply.
- No native `.so` shipped by app code; Play Services/Firebase AAR native parts are
  upstream's responsibility for the 16 KB page-size requirement (audit deferred, §6).
- `allowBackup=true` with both backup-rule files retained as-is (unchanged behavior).

## 6. Residuals / Phase 22 Candidates
1. Target SDK 36 (Android 16) — needs an AGP newer than 8.9.0 (8.9 is tested to compileSdk 35)
   plus Gradle wrapper-jar regeneration (distribution URL is 8.12; jar still 8.9-era and
   bootstraps correctly — verified by the green build).
2. Remove still-dead `GoogleMap` shim class + `activity_google_map.xml` (forwards to
   `MapActivity`; unreachable callbacks) — behavior-safe deletion candidate.
3. Lint warning burn-down (355 warnings under the new lint) and the javac
   "deprecated API" note (pre-existing; identify with `-Xlint:deprecation`).
4. Predictive-back (`android:enableOnBackInvokedCallback`) opt-in audit per activity.
5. 16 KB page-size alignment check of bundled AAR native libraries.
6. On-device edge-to-edge visual QA (status/nav bar overlap) — Not Measured in Phase 21.

## 7. Completion Gate
Toolchain bump verified green, SDK 35 platform/target delivered with edge-to-edge
compliance, 202/202 unit tests passing, lint 0 errors, APK attested. Phase 21 complete.
