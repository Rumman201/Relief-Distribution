# 235 — Phase 24: Library Major Bumps & Unused-Resource Hygiene

## 1. Charter
Clear the 11 lint `GradleDependency` notices from Phase 23 by moving every flagged library
to its lint-suggested latest version, then delete the 26 lint-`UnusedResources` entries after
independent exact-reference audit. Candidate: `3.4.0-rc1` (versionCode 8). Toolchain unchanged
(AGP 9.5.3 / Gradle 9.6.0 / SDK 37). Phases 21–24 remain uncommitted in one working tree.

## 2. Recon Evidence
- Baseline (Phase 23 tree): `testDebugUnitTest assembleDebug` BUILD SUCCESSFUL exit 0.
- API-usage audit in `app/src/main`: Firebase Auth/Database used only via stable surface
  (`getInstance`, `getReference`, `signOut`, listeners); Maps via `CameraUpdateFactory`,
  `LatLng`, `Marker`, `MarkerOptions`; **play-services-auth has zero code usage** (no
  `com.google.android.gms.auth` imports — dependency retained, bump is compile-safe;
  removal candidate noted in §6). No `Resources.getIdentifier` dynamic lookups anywhere
  (sole `getIdentifier` hit is a domain getter in `CapAlertPayload`).
- One process error, self-caught: the first catalog block-edit dropped the
  `playServicesLocation` version line; Gradle 9's catalog validation failed in 898ms with
  `Undefined version reference` before any task ran. Line restored at its pre-existing
  value 21.4.0 (lint flags no newer version for play-services-location) and the build
  proceeded. No other file was touched by the bad edit.

## 3. Library Bumps Delivered (`gradle/libs.versions.toml`)
| Artifact | Before | After |
|---|---|---|
| Firebase BOM (managed analytics) | 33.12.0 | **35.3.0** |
| firebase-auth (explicit pin) | 23.1.0 | **25.0.0** |
| firebase-database (explicit pin) | 21.0.0 | **23.0.1** |
| play-services-auth | 21.4.0 | **22.0.0** |
| play-services-maps | 19.1.0 | **20.1.0** |
| appcompat | 1.7.1 | **1.8.0** |
| material | 1.13.0 | **1.14.0** |
| activity | 1.10.0 | **1.13.0** |
| lifecycle (viewmodel+livedata) | 2.9.1 | **2.11.1** |
| constraintlayout | 2.2.1 | **2.2.2** |
| play-services-location | 21.4.0 | 21.4.0 (unchanged — no newer flagged) |

Explicit firebase-auth/database pins retained above BOM management (pre-existing pattern);
BOM 35.3.0 governs firebase-analytics. No source changes were required — all majors are
API-compatible with the app's usage surface (compile + 202 tests green, first post-fix build).

Side effect: new Firebase/DataStore deps ship `libdatastore_shared_counter.so` (4 ABIs) in
the APK — previously the APK had zero native libs. Debug APK grew 10,905,795 → 12,230,942
bytes (+12%). See §6 release-packaging candidate.

## 4. Unused-Resource Deletion (26/26 verified)
Independent exact-token grep (`@drawable/<name>`, `R.drawable.<name>`, `@color/<name>`,
`R.color.<name>`, `@dimen/<name>`, `R.dimen.<name>` across all of `app/src`) confirmed zero
references for every lint-flagged resource. Apparent substring hits were false positives on
inspection: `border` → XML comment + `selectableItemBackgroundBorderless`;
`ic_inventory` → live resource is `ic_inventory_empty`; `ic_requests` → `ic_requests_empty`;
`gray` → `Color.GRAY`/substring noise; `material_blue_grey_50` referenced only by the itself-unused
`notification_item_background` drawable (transitively dead). `values-night/` contains only
`themes.xml` (no color/dimen overrides to orphan).

Deleted: 15 drawable files (`bg_status_{approved,cancelled,completed,pending,rejected}`,
`border`, `button_background`, `ic_add_request`, `ic_inventory`, `ic_my_requests`,
`ic_requests`, `map_icon`, `notification_item_background`, `search_icon`, `world_map1.jpg`)
and 11 value entries (colors: `gray`, `material_blue_grey_50`, `primary_variant`,
`primary_light`, `secondary_container`, `border_subtle`, `emergency_red_container`,
`scrim_dark`; dimens: `spacing_xxs`, `spacing_xxl`, `badge_corner_radius`).
App version: versionCode 7→8, `3.3.0-rc1`→`3.4.0-rc1`.

## 5. Verification Evidence (observed, this session)
Command: `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --console=plain`
- Run 1 (catalog edit, missing version line): FAILED in 898ms, `Undefined version reference 'playServicesLocation'` — catalog validation, no tasks executed (see §2).
- Run 2 (all bumps): **BUILD SUCCESSFUL, exit 0** (1m 4s). Run 3 (after resource deletions): **BUILD SUCCESSFUL, exit 0** (11s).
- Unit tests: **202 tests / 37 suites, 0 failures, 0 errors, 0 skipped**.
- Lint: **0 errors, 278 warnings** (was 317). `GradleDependency` 11→**0**, `UnusedResources` 26→**0**. Remaining top categories: HardcodedText ×161, SetTextI18n ×30, ContentDescription ×13, Overdraw ×13.
- APK: `app-debug.apk`, 12,230,942 bytes, SHA-256 `C3222181545F085279C83EF9ECCE62E2C1D20AD3D573539F455F58E64CB4B306`.
- `aapt2 dump badging`: `versionCode='8' versionName='3.4.0-rc1'`, compile/targetSdk 37, minSdk 24.
- 16 KB alignment (now load-bearing with the new `.so`): `libdatastore_shared_counter.so` OK for arm64-v8a, armeabi-v7a, x86, x86_64; `zipalign -c -P 16 -v 4` → *Verification successful*, exit 0.
- Instrumented/on-device QA: **Not Measured**.

## 6. Residuals / Phase 25 Candidates
1. **HardcodedText ×161 + SetTextI18n ×30**: extract layout/code literals to `strings.xml`
   (largest remaining lint category; dedup-aware mechanical transform + per-layout review).
2. **Release packaging / APK size**: debug APK +12% from new deps; release `isMinifyEnabled=false`
   still — evaluate R8 shrink + ABI splits for the 4-ABI native lib.
3. **Unused dependency removal audit**: play-services-auth (zero code usage) and
   firebase-analytics (no direct API use) — removability study incl. manifest-merger surface.
4. ContentDescription ×13, Overdraw ×13 accessibility/layout batch.
5. On-device instrumented run + visual QA (Not Measured since Phase 21).
6. Commit Phases 21–24 working-tree changes.

## 7. Completion Gate
All 11 flagged libraries at lint-suggested latest (GradleDependency 0), 26/26 unused
resources deleted after exact-token audit (UnusedResources 0), 202/202 tests passing,
lint 0 errors, APK attested at SDK 37, native-lib 16 KB alignment verified. Phase 24 complete.
