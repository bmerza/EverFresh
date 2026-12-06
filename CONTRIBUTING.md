# Contributing to EverFresh

Thanks for your interest in contributing.

## Before you start

- Keep changes focused and easy to review.
- For larger changes, open an issue first to discuss the approach.
- This app uses Android Device Owner / Device Admin APIs. Be careful not to introduce behavior that makes the device hard to recover.

## Development setup

1. Clone the repository.
2. Open the project in Android Studio, or use the command line.
3. Make sure an Android SDK and Java runtime are available.

Build:

```bash
./gradlew :app:assembleDebug
```

If needed, use Android Studio's bundled JBR:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug
```

## Testing

- Run unit tests when applicable:
  ```bash
  ./gradlew test
  ```
- For device-owner behavior, test on a **dedicated managed/provisioned test device**.
- Do not test Device Owner provisioning on a personal device with important accounts/data.

## Pull requests

- Describe the problem and the solution clearly.
- Include screenshots for UI changes.
- Note any device/Android version used for testing.
- Keep documentation in English.

## Code style

- Follow the existing project structure and naming.
- Prefer small, readable Java/Android code consistent with the current codebase.
- Avoid adding unnecessary dependencies.
