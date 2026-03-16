# 🏋️‍♂️ RepCounterKMP (Workout Rep Counter)

🚀 **RepCounterKMP** is a cross-platform solution for tracking workout repetitions using wearable sensors (Android Wear OS and Apple Watch) and synchronizing data to mobile devices (Android and iOS). It leverages **Kotlin Multiplatform (KMP)** to share core business logic across all four platforms.

## 🏗️ Architecture Overview

The project follows a modular architecture where the "brain" (rep-counting logic) is written once in Kotlin and consumed by native UI layers.

### 1. 🗺️ High-Level Design (HLD)

```text
      |            SHARED MODULE              |
      | (RepCounter Logic, FakeMotionSource)  |
      +---------------------------------------+
                ^                   ^
                |                   |
      +---------v---------+       +-v---------+
      |   ANDROID STACK   |       |  iOS STACK  |
      +---------+---------+       +-----+-----+
      | Mobile  | Wear OS |       | iPhone| Apple Watch |
      +---------+---------+       +-----+-----+
          |          |                |          |
          +--Sync----+                +--Sync----+
         (DataLayer)                 (WCSession)
```

#### 🎯 Core Components:
- **📦 Shared Module (Kotlin):** Centralized logic for processing raw sensor data into rep counts.
- **🤖 Android & Wear App:** Native Android apps using Jetpack Compose and Wear Compose.
- **🍎 iOS & Watch App:** Native Apple apps using SwiftUI and watchOS.

---

### 2. 🔍 Low-Level Design (LLD)

#### 🧠 A. Shared Module Logic (`:shared`)
The core algorithm resides in `RepCounter.kt`. It uses a **Threshold-with-Hysteresis** peak detection algorithm:
- **📈 Upper Threshold (12.0 m/s²):** Detects the "peak" of a movement (e.g., the top of a sit-up).
- **📉 Lower Threshold (10.0 m/s²):** A "hysteresis" buffer that prevents double-counting by requiring the movement to reset before the next rep can be counted.
- **⏱️ Min Interval (400ms):** Debouncing logic to ignore high-frequency noise.

#### 🧬 B. Sensor Integration
- **⌚ Android (Wear OS):** Uses `SensorManager` with `TYPE_ACCELEROMETER` at `SENSOR_DELAY_GAME` (~50Hz).
- **⌚ iOS (Apple Watch):** Uses `CMMotionManager` sampling at 50Hz. Raw G-force data is converted to m/s² (`magnitude * 9.8`) for consistency with the shared Kotlin logic.

#### 📡 C. Communication Mechanism
**🤖 Android <-> Wear OS:**
- Uses **Google Play Services Wearable Data Layer**.
- The watch "puts" data to a `DataMap` at the path `/reps`.
- The phone runs a `WearableListenerService` to receive background updates.

**🍎 iOS <-> watchOS:**
- Uses **WatchConnectivity (WCSession)**.
- The watch uses `sendMessage` to push dictionary updates to the paired iPhone.
- Both apps implement `WCSessionDelegate` to maintain an active Bluetooth/Wi-Fi tunnel.

#### 🧪 D. Debug Mode (Cross-Platform Testing)
A `FakeMotionSource` class in the shared module generates a mathematical sine-wave representing a perfect rep. This allows developers to test the entire synchronization pipe (Watch -> Phone -> UI) without physical movement.

---

## 📦 Modules

- **🧩 :shared**: Kotlin Multiplatform module containing `RepCounter`, `MotionSource`, and `FakeMotionSource`.
- **📱 :androidApp**: Android phone app (Jetpack Compose).
- **⌚ :wearApp**: Wear OS app (Compose for Wear OS).
- **📱 :iosApp**: iOS SwiftUI app.
- **⌚ :watchApp**: watchOS SwiftUI app (Companion to `iosApp`).

## 🛠️ Setup & Running

### 🤖 Android
1. Open in Android Studio.
2. Run `:androidApp` on a phone.
3. Run `:wearApp` on a paired Wear OS device.
4. **🔌 Emulator Bridge:** If using emulators, run: `adb forward tcp:5601 tcp:5601`.

### 🍎 iOS
1. Open `iosApp/iosApp.xcodeproj` in Xcode.
2. **🏗️ Generate Framework:** `./gradlew :shared:assembleSharedDebugXCFramework`.
3. In Xcode, add `shared.xcframework` to "Frameworks, Libraries, and Embedded Content" for both `iosApp` and `watchApp` targets.
4. Run the `iosApp` target on an **iPhone + Apple Watch** destination.
