# NutriSport

A shopping app for sport nutrition products, built with Kotlin Multiplatform and Compose Multiplatform for Android and iOS.

It includes Google sign-in, product browsing by category, product details, a cart and checkout, a user profile and an admin panel for managing products.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.4.21, Kotlin Multiplatform |
| UI | Compose Multiplatform 1.12.1, Material 3 |
| Navigation | Navigation 3 (multiplatform) |
| State | ViewModel, Coroutines and Flow |
| Dependency injection | Koin 4.2.2 |
| Backend | Firebase Firestore and Storage (GitLive SDK) |
| Authentication | Google sign-in with KMPAuth and Firebase |
| Networking | Ktor 3.6.0 |
| Serialization | kotlinx.serialization |
| Images | Coil 3 |
| Local storage | Multiplatform Settings, DataStore |
| Build | Gradle Kotlin DSL, version catalog, AGP 9.4.1, BuildConfig plugin |
| Android SDK | min 24, target 37 |

## Architecture

The project is split into modules by feature, with shared code in `core`. Most features are layered into `ui`, `domain` and `data`.

### Modules

Arrows mean "depends on".

```mermaid
flowchart TD
    androidApp["androidApp"] --> shared
    iosApp["iosApp (Xcode)"] --> shared

    shared --> features
    shared --> data
    shared --> systemDesign
    shared --> domain

    subgraph features["feature (no dependencies between features)"]
        auth
        home
        categories
        cart
        profile
        adminPanel
    end

    features --> data
    features --> systemDesign
    features --> domain

    subgraph core["core"]
        data
        systemDesign
        domain
    end

    data --> domain
    systemDesign --> domain
```

`domain` depends on no other module. The rules in `architectureTest/` fail if a feature depends on another feature, or `core` depends on a feature.

### Layers

```mermaid
flowchart LR
    UI["UI<br/>Compose screens"] -->|actions| VM["ViewModel"]
    VM -->|UI state| UI
    VM --> UC["Use cases<br/>(where needed)"]
    VM --> RI["Repository interface"]
    UC --> RI
    Impl["Repository implementation"] -.implements.-> RI
    Impl --> DS["Data source"]
    DS --> FB[("Firebase")]
```

### Project structure

```text
nutriSport/
├── androidApp/        Android entry point
├── iosApp/            iOS entry point (Xcode, SwiftUI)
├── shared/            App root, navigation, Koin modules, iOS framework
├── core/
│   ├── domain/        Entities, repository contracts, use cases
│   ├── data/          Firebase access, models, mappers, preferences
│   └── systemDesign/  Theme, reusable components, resources
└── feature/
    ├── auth/          Sign-in
    ├── home/          Product feed and product details
    ├── categories/    Browse by category
    ├── cart/          Cart and checkout
    ├── profile/       User profile
    └── adminPanel/    Product management
```

`build-logic/` holds the Gradle convention plugins, and `architectureTest/` the architecture rules.

## Getting started

### Local configuration

These are not committed, so add them before building:

- `local.properties`: `AUTH_WEB_CLIENT_ID=<your Google OAuth web client ID>`
- `androidApp/google-services.json`: download it from your Firebase project.
- iOS: add your own Firebase and Google sign-in configuration in Xcode.

### Running the apps

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open the [iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

- Android host tests: `./gradlew testAndroidHostTest`
- Architecture rules: `./gradlew :architectureTest:test`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`
