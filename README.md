# OrderFood

Kotlin + Jetpack Compose sample food ordering app.

## Current flow

- Browse a local sample menu
- Open food details
- Add food to the cart
- Increase or decrease cart quantities
- Confirm delivery information
- Submit an order
- View submitted orders
- Sign in/register with a local-only placeholder session

## Architecture

- UI: Jetpack Compose + Navigation Compose + Material 3
- State: MVVM with `OrderFoodViewModel`
- Local storage: Room for cart and orders
- Network skeleton: Retrofit + OkHttp in `data/remote`

## Run

Open this folder in Android Studio and sync Gradle, or run:

```powershell
.\gradlew.bat assembleDebug
```
