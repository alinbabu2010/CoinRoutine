# CoinRoutine

A **Kotlin Multiplatform** cryptocurrency portfolio management app built with **Compose
Multiplatform**, targeting Android and iOS.

## Features

- **Biometric Authentication** — Fingerprint/Face ID login on both Android and iOS
- **Coin Discovery** — Browse real-time cryptocurrency prices with 24-hour change percentages and
  sparkline charts
- **Portfolio Management** — Track your holdings, total value, cash balance, and performance (
  profit/loss)
- **Buy & Sell** — Purchase coins with available cash balance; sell holdings back to cash
- **Persistent Storage** — Portfolio and balance data stored locally with Room

## Tech Stack

| Category             | Library / Framework                |
|----------------------|------------------------------------|
| Multiplatform        | Kotlin Multiplatform (2.3.21)      |
| UI                   | Compose Multiplatform (1.10.3)     |
| Networking           | Ktor Client (3.4.3)                |
| Local Database       | Room (2.8.4) + SQLite (2.6.2)      |
| Dependency Injection | Koin (4.2.1)                       |
| Image Loading        | Coil (3.4.0)                       |
| Serialization        | Kotlinx Serialization (1.11.0)     |
| Date/Time            | Kotlinx DateTime (0.7.1)           |
| Authentication       | AndroidX Biometric (1.4.0-alpha02) |

## Architecture

Clean Architecture with MVVM and Repository pattern:

```
UI (Compose Screens)
    ↓
ViewModels (StateFlow)
    ↓
Use Cases (Business Logic)
    ↓
Repositories (Data Abstraction)
    ↓
Data Sources (Ktor API + Room DB)
```

Platform-specific code (biometric auth, HTTP engines) is handled via Kotlin `expect`/`actual`
declarations.

## Project Structure

```
composeApp/src/
├── commonMain/       # Shared code (UI, ViewModels, Use Cases, Repositories)
│   └── kotlin/com/compose/coinroutine/
│       ├── biometric/    # Biometric auth screen & expect/actual interface
│       ├── coins/        # Coin discovery feature
│       ├── portfolio/    # Portfolio management feature
│       ├── trade/        # Buy & Sell features
│       └── core/         # Navigation, networking, theme, utilities
├── androidMain/      # Android-specific implementations
└── iosMain/          # iOS-specific implementations
androidApp/           # Android entry point (Activity + Application)
iosApp/               # iOS Xcode project
```

## API

Uses the [Coinranking API](https://developers.coinranking.com/api) for live cryptocurrency data.

Add your API key to `local.properties`:

```properties
API_KEY=your_coinranking_api_key_here
```

## Getting Started

### Android

Run from Android Studio or via terminal:

```shell
# macOS/Linux
./gradlew :composeApp:assembleDebug

# Windows
.\gradlew.bat :composeApp:assembleDebug
```

### iOS

Open `/iosApp` in Xcode and run, or use the run configuration in Android Studio / Fleet with the
Kotlin Multiplatform plugin.

## Screens

| Screen         | Description                                                                  |
|----------------|------------------------------------------------------------------------------|
| **Biometric**  | Authentication gate — app entry point                                        |
| **Portfolio**  | Dashboard showing total value, cash balance, and holdings                    |
| **Coins List** | Browse coins with live prices and 24h change; long-press for sparkline chart |
| **Buy**        | Enter quantity to purchase with balance validation                           |
| **Sell**       | Sell owned holdings back to cash balance                                     |