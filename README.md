# Motion Cursor

> **Tilt to move. One button to control.**
>
> An open-source, zero-tracking Android `AccessibilityService` overlay that turns your phone's rotation sensor and **Volume Down** button into a hands-free, one-handed floating cursor with a 9-action radial menu.

<p align="center">
  <img src="screenshorts/s1.jpg" width="190" alt="Motion Cursor Splash Screen" />
  <img src="screenshorts/s2.jpg" width="190" alt="Main Dashboard and Tracking Field Preview" />
  <img src="screenshorts/s6.jpg" width="190" alt="Interactive Radial Menu Map in Help Guide" />
  <img src="screenshorts/s8.jpg" width="190" alt="Live Floating Cursor and Radial Menu Overlay" />
</p>

---

## Why Motion Cursor?

* **Use Phones with Damaged Touchscreens:** Continue tapping, swiping, scrolling, and navigating Android even if parts of your screen have dead zones, cracks, or ghost touches.
* **True One-Handed Ergonomics:** Hold your device comfortably in one hand, steer the cursor with subtle wrist tilt, and trigger clicks or system navigation using only **Volume Down**.
* **Accessible & Hands-Reduced Control:** Reduces thumb stretching across tall displays and offers an alternative single-button pointing workflow.
* **Offline, Private & Root-Free:** Uses standard Android Accessibility gesture APIs (`canPerformGestures`, `canRequestFilterKeyEvents`, `TYPE_ACCESSIBILITY_OVERLAY`) with **no internet permission**, **no screen content reading** (`canRetrieveWindowContent="false"`), and **no analytics**.

---

## Screenshots

### App Interface & Setup

| Splash Screen | Tracking Preview & Status | Calibration Sliders | Privacy Disclosure |
| :---: | :---: | :---: | :---: |
| <img src="screenshorts/s1.jpg" width="190" alt="Splash Screen" /> | <img src="screenshorts/s2.jpg" width="190" alt="Main Dashboard and Tracking Preview" /> | <img src="screenshorts/s3.jpg" width="190" alt="Speed, Smoothness, and Cursor Size Sliders" /> | <img src="screenshorts/s4.jpg" width="190" alt="Accessibility Service Disclosure Dialog" /> |
| Retro HUD launch screen | Live `X`/`Y` tilt readout, service status, and cursor preview stage | Tune cursor speed, smoothing, and size (`dp`) in real time | Transparent disclosure shown before opening Android Accessibility settings |

### In-App Guide & Live Overlay

| Core Controls Guide | Interactive Radial Map | All 9 Menu Actions | Live Overlay on Home Screen |
| :---: | :---: | :---: | :---: |
| <img src="screenshorts/s5.jpg" width="190" alt="How To Use Core Controls" /> | <img src="screenshorts/s6.jpg" width="190" alt="Interactive Radial Menu Map and Scroll Mode Tip" /> | <img src="screenshorts/s7.jpg" width="190" alt="Complete 9-Action Reference List" /> | <img src="screenshorts/s8.jpg" width="190" alt="Live 9-Slice Radial Menu Overlay" /> |
| Step-by-step tilt and Volume Down controls | Tap any slice in the guide to inspect its action, plus tilt-scroll tips | Full reference list for every radial menu action | Floating cursor and 9-slice radial menu overlaid on the Android system UI |

---

## How to Use

### 1. Enable the Accessibility Service
1. Open **MotionCursor**.
2. Tap **ENABLE** on the **Accessibility Service** card and review the **Accessibility Service Disclosure** dialog.
3. Tap **NEXT** to open Android's Accessibility Settings and enable **MotionCursor**.
4. Once active, an orange floating cursor appears over your screen.

### 2. Core Controls

| Input | State | Action |
| --- | --- | --- |
| **Tilt Phone** | Normal mode | Moves the floating orange cursor relative to your neutral holding angle |
| **Short Press `Volume Down`** | Normal mode | Dispatches a tap/click (`50 ms`) at the cursor's current center coordinates |
| **Long Press `Volume Down` (`500 ms`)** | Normal mode | Opens the **9-Slice Radial Menu** centered on the cursor |
| **Tilt Phone** | Radial menu open | Highlights one of the 9 menu slices based on tilt direction |
| **Short Press `Volume Down`** | Radial menu open | Executes the currently highlighted radial menu action |
| **Long Press `Volume Down` (`500 ms`)** | Radial menu open | Closes the radial menu without running an action |
| **Tilt Forward / Backward** | Scroll mode active | Scrolls continuously top-to-bottom (forward) or bottom-to-top (backward) |
| **Short Press `Volume Down`** | Scroll mode active | Exits **Scroll Mode** and returns to normal cursor movement |
| **Short Press `Volume Down`** | Cursor hidden | Acts as a normal **Volume Down** media volume button |
| **Long Press `Volume Down` (`500 ms`)** | Cursor hidden | Restores the floating cursor at the center of the screen |

---

## Radial Menu Reference (9 Actions)

Long-press **Volume Down** to open the circular menu, tilt toward the slice you want, and short-press **Volume Down** to trigger it:

| # | Action | Description |
| :---: | --- | --- |
| 1 | **Reset** | Recalibrates your current phone holding angle as neutral and snaps the cursor back to screen center. |
| 2 | **Swipe Up** | Performs an upward swipe gesture (`300 * density` px) starting from the cursor's current position. |
| 3 | **Swipe Down** | Performs a downward swipe gesture (`300 * density` px) starting from the cursor's current position. |
| 4 | **Hide** | Hides the cursor overlay (persisted across restarts) and restores normal **Volume Down** behavior until you long-press **Volume Down** again. |
| 5 | **Notify** | Pulls down and opens the Android notification panel (`GLOBAL_ACTION_NOTIFICATIONS`). |
| 6 | **Home** | Returns directly to the Android home screen (`GLOBAL_ACTION_HOME`). |
| 7 | **Recents** | Opens the Android Recent Apps / Overview switcher (`GLOBAL_ACTION_RECENTS`). |
| 8 | **Back** | Triggers the system Back action (`GLOBAL_ACTION_BACK`). |
| 9 | **Scroll** | Toggles hands-free **Tilt Scroll Mode** (`scrollThreshold = 0.18f`, `250 ms` cooldown). Tilt backward to scroll bottom → top, tilt forward to scroll top → bottom, and short-press **Volume Down** to exit. |

---

## Calibration Settings

All calibration preferences are saved locally in `SharedPreferences` (`usersettings` via `UserSavedSettings`) and take effect immediately on both the in-app **Tracking Field/Preview** and the live overlay:

| Setting | Key | UI / Stored Range | Default | Behavior |
| --- | --- | --- | --- | --- |
| **Speed** | `speed` | `0.30` – `0.90` | `0.75f` stored (`0.45` UI) | Higher UI values map to a smaller `maxAngle`, so smaller tilts move the cursor across the screen faster. |
| **Smoothness** | `smooth` | `0.05` – `0.40` | `0.15f` | Exponential low-pass filter factor applied to `X`/`Y` tilt updates to damp hand jitter. |
| **Cursor Size** | `cursor_size` | `11` – `69` dp | `22` dp | Controls the diameter of both the in-app preview puck and the system-wide overlay cursor. |

---

## Architecture & Project Structure

Built with **Kotlin** and **Jetpack Compose (Material 3)**, targeting Android 9.0+ (`minSdk = 28`, `targetSdk = 37`).

```text
app/src/main/
├── AndroidManifest.xml
├── res/xml/motion_crusor_accessibility.xml     # AccessibilityService capabilities & key filtering config
└── java/india/hack/in/motioncursor/
    ├── MainActivity.kt                         # Splash screen, live tilt preview, calibration UI, privacy dialog
    ├── HelpActivity.kt                         # Interactive 9-slice radial menu map & user guide
    ├── MotionCrusorAccessibilityService.kt     # Rotation sensor math, Volume Down interception, gesture dispatch
    ├── FloatingCrusorManager.kt                # WindowManager TYPE_ACCESSIBILITY_OVERLAY cursor & Canvas radial menu
    ├── UserSavedSettings.kt                    # SharedPreferences persistence for speed, smoothness, and cursor size
    └── ui/theme/                               # Material 3 theme, colors, and typography
```

### Sensor & Gesture Pipeline
1. **Orientation Tracking:** `MotionCrusorAccessibilityService` registers `Sensor.TYPE_GAME_ROTATION_VECTOR` (falling back to `Sensor.TYPE_ROTATION_VECTOR`) at `SENSOR_DELAY_GAME`.
2. **Gimbal-Safe Tilt Math:** Converts the rotation vector into a 3×3 matrix and extracts pitch (`atan2(-r[7], r[8])`) and roll (`atan2(-r[6], abs(r[8]))` with an upright guard when `horizontal <= 0.15f`) to prevent 180° flips when tilted past vertical.
3. **Dead Zone & Smoothing:** Applies angle wrapping (`[-π, π]`), a `0.06 rad` dead zone, speed normalization, and low-pass smoothing before updating cursor coordinates or radial wedge selection.
4. **Gesture Injection:** Uses `AccessibilityService.dispatchGesture()` for taps, directional swipes, and continuous tilt-scrolling, and `performGlobalAction()` for **Home**, **Back**, **Recents**, and **Notifications**.

---

## Building from Source

### Prerequisites
* **Android Studio** (supporting AGP `9.4.1` and Kotlin `2.2.10`)
* **JDK 11**
* **Android SDK** with `compileSdk = 37` and a physical Android device with rotation/gyroscope sensors (`minSdk = 28`)

### Build Commands

```bash
# Clone the repository
git clone https://github.com/DeveloperNaveen369/MotionCursor.git
cd MotionCursor

# Build a debug APK
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

> **Note:** An emulator without virtual gyroscope/rotation sensor support will not move the tilt cursor; testing on a physical Android device is recommended.

---

## Privacy & Permissions

MotionCursor is designed to be transparent and verifiable:
* **No Internet Access:** Does not declare `android.permission.INTERNET` and makes zero network requests.
* **No Window Content Inspection:** Configured with `android:canRetrieveWindowContent="false"`, so it never reads text, passwords, or UI trees from other apps.
* **Manual Input Only:** Every cursor movement, tap, swipe, scroll, and system action is triggered strictly by your physical tilt and **Volume Down** presses.
