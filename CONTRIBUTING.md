# Contributing to Alchemy Timer

Thank you for your interest in contributing to **Alchemy Timer** (maintained by **CK8**).

## Building from Source

### Prerequisites
- **Java 11+** JDK (compiles to Java 11 bytecode via `options.release.set(11)`)
- **Gradle Wrapper** (included: `./gradlew` / `gradlew.bat`)

### Build & Run Unit Tests

On Linux / macOS:

```bash
./gradlew clean test build
```

On Windows PowerShell:

```powershell
.\gradlew.bat clean test build
```

## Running Locally & Testing with a Jagex Account

The official Jagex Launcher runs the signed production RuneLite binary without developer-mode sideloading. To test local changes safely with a **Jagex Account**, use RuneLite's officially supported developer-mode workflow:

1. Launch the local RuneLite development client with **Alchemy Timer** loaded:
   ```powershell
   .\gradlew.bat run
   ```
2. Open the built-in **Jagex Auth** panel in the RuneLite developer sidebar.
3. Click **Add Jagex Account** and complete the official Jagex login flow manually.
4. Select your character and click **Play Now**.
5. Open RuneLite **Configuration**, search for **Alchemy Timer**, and verify it is enabled.

> **Security Notice:** Never share or commit `.runelite/credentials.properties`, session tokens, or logs containing account data.

## Compatibility

- **RuneLite Version:** Built against RuneLite `latest.release` (`1.13.10`).
- **Java Bytecode Target:** Java 11 (`options.release.set(11)`).

## Guidelines

- Keep all changes strictly informational and compliant with Jagex's Third-Party Client Guidelines and RuneLite Plugin Hub standards.
- Include or update unit tests for any changes to cooldown tracking or cast detection logic.
