# Local setup checks

- Match the installed SDK to the compile level in [the app module](../../app/build.gradle.kts).
- Copy [the local template](../../local.properties.example) to the root as `local.properties`. Keep the SDK path and Maps key local.
- Verify the Firebase target before using the app. Use synthetic test accounts for both roles and simulated coordinates.
- Run `gradlew.bat testDebugUnitTest assembleDebug` on Windows or `./gradlew testDebugUnitTest assembleDebug` on macOS and Linux.
- Check the request flow with test data and verify the map when location access is declined.

The [database structure](../../DATABASE_STRUCTURE.md) and [rules](../../database.rules.json) describe the data that the client expects.
