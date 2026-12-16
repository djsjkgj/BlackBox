# Repository Guidelines

## Project Structure & Module Organization
- `app/`: Android host UI, Kotlin/Java sources in `src/main/java`, layouts and translations in `src/main/res`.
- `Bcore/`: virtualization engine; Java services and hooks, AIDL interfaces, bundled assets, and JNI/C++ code under `src/main/`.
- `Bcore/black-fake`, `black-hook`, and `pine-*`: framework stubs and hooking/Xposed support libraries.
- `android-mirror/`: Android framework reflection bindings and the existing example unit test.
- `assets/`: README images and animations, not application resources.

## Build, Test, and Development Commands
Use the checked-in Gradle wrapper from the repository root (`./gradlew` on Unix):

```powershell
.\gradlew.bat :app:assembleBlackBox64Debug
.\gradlew.bat :app:installBlackBox64Debug
.\gradlew.bat :app:lintBlackBox64Debug
.\gradlew.bat :android-mirror:testDebugUnitTest
```

These build a debug APK, install it on a connected device, run Android lint, and run mirror-module unit tests respectively. Use `BlackBox32` instead of `BlackBox64` for ARMv7 devices/apps; Beta flavors also exist. Launch the installed host from the device launcher.

Use JDK 11 with Gradle 6.7.1. Override the machine-specific `org.gradle.java.home` in `gradle.properties` locally. Configure the SDK in `local.properties`; install SDK/build-tools versions declared by each module, plus NDK and CMake for native builds.

## Coding Style & Naming Conventions
Follow neighboring Java, Kotlin, and C++ code: four-space indentation, same-line opening braces, `PascalCase` classes, and `camelCase` methods/variables. Preserve existing `m`/`s` field prefixes where used. Android resources use `snake_case`. Keep framework compatibility changes localized to the relevant mirror, proxy, or native hook. No dedicated formatter is configured; use IDE formatting without unrelated reformatting. Lint checks are configured but non-blocking.

## Testing Guidelines
The existing `ExampleUnitTest` uses JUnit 4, but no explicit JUnit dependency or coverage gate is configured. Add appropriate test dependencies when expanding tests. Put host-side tests in `<module>/src/test/java`, named `*Test`; device tests belong in `src/androidTest/java`. Manually verify installation, launch, and affected behavior on the relevant Android version and ABI; record device details and Logcat evidence.

## Commit & Pull Request Guidelines
History uses concise, descriptive Chinese change summaries, sometimes including release versions; Conventional Commits are not required. Chinese or English is welcome. Keep commits focused. PRs should explain the change, link relevant issues, list tested Android versions/ABIs and commands, and include screenshots for UI changes or logs for runtime fixes.

## Security & Configuration
Never commit `keystore.properties`, signing keys, passwords, or local SDK paths. Preserve third-party license notices and avoid modifying vendored libraries unnecessarily.