# Motion Cursor

> **Tilt to move. One button to control.**
> An open-source Android `AccessibilityService` overlay that turns your phone's rotation sensor and **Volume Down** button into a hands-free, one-handed cursor.

## Screenshots

| `s1` | `s2` | `s3` | `s4` |
| --- | --- | --- | --- |
|  |  |  |  |

| `s5` | `s6` | `s7` | `s8` |
| --- | --- | --- | --- |
|  |  |  |  |

---

## Why Motion Cursor? (Use Cases)

* **Damaged or Partially Working Touchscreens:** Keep using your phone to tap, swipe, scroll, and navigate even if dead zones or ghost touches make normal glass input unreliable.
* **True One-Handed Ergonomics:** Hold the device naturally, steer with subtle tilt, and trigger clicks or the radial menu with a single physical button (**Volume Down**) instead of stretching across tall screens.
* **Accessibility & Hands-Free Control:** Helpful for users who prefer reduced finger travel or want an alternative pointing workflow.
* **Novel Interaction:** A retro-HUD way to experiment with sensor-driven desktop-style cursor control on Android.

---

## How It Works

1. **Tilt to Move (`MainActivity`):** Reads `Sensor.TYPE_GAME_ROTATION_VECTOR` (falling back to `Sensor.TYPE_ROTATION_VECTOR`), computes relative orientation from your initial holding angle, applies a dead zone, smoothing, and speed mapping, and updates the cursor position.
2. **Overlay & Radial Menu (`FloatingCrusorManager`):** Renders a `TYPE_ACCESSIBILITY_OVERLAY` cursor and a 9-slice circular radial menu via `Canvas` in package `india.hack.in.motioncursor`.
3. **Volume Down Controls (`MotionCrusorAccessibilityService`):**
* **Short press Volume Down:** Clicks at the cursor's current coordinates.
* **Long press Volume Down:** Opens or closes the radial menu—or restores the cursor if it was hidden.



### Calibration & Saved Settings (`UserSavedSettings`)

| Setting | Stored Key | Range | Behavior |
| --- | --- | --- | --- |
| **Speed** | `speed` | `0.3f` – `0.9f` | In the UI slider, **higher = faster**; internally mapped so lower values correspond to tighter max-angle sensitivity. |
| **Smoothness** | `smooth` | `0.05f` – `0.4f` | Low-pass filter factor for damping tilt jitter. |
| **Cursor Size** | `cursor_size` | `11` – `69` dp | Controls both the live preview puck in `MotionCursorScreen` and the overlay cursor size. |

---

## Radial Menu Reference (9 Actions)

| # | Action | What It Does |
| --- | --- | --- |
| 1 | **Reset** | Recalculates your current phone holding position as neutral and snaps the cursor to the center. |
| 2 | **Swipe Up** | Performs an upward swipe starting from the cursor's current position. |
| 3 | **Swipe Down** | Performs a downward swipe starting from the cursor's current position. |
| 4 | **Hide** | Hides the cursor overlay and returns **Volume Down** to normal volume control. Long-press **Volume Down** to show it again. |
| 5 | **Notify** | Opens the Android notification shade. |
| 6 | **Home** | Returns to the Android home screen. |
| 7 | **Recents** | Opens the Recent Apps / Overview switcher. |
| 8 | **Back** | Triggers the system Back action. |
| 9 | **Scroll** | Enables tilt-scroll mode: tilt **backward** to scroll bottom-to-top, tilt **forward (upward)** to scroll top-to-bottom. |

---

## Privacy & Accessibility Disclosure

* **Overlay & Key Filtering Only:** Uses Android's `AccessibilityService` to render the floating cursor/radial menu and intercept **Volume Down** for clicks, swipes, and menu actions.
* **No Autonomous Control:** The app does not act on its own—every movement and action is triggered manually by your tilt and button presses.
* **Zero Tracking / Offline:** Does not monitor or record your screen, does not collect personal data, and uses no backend servers or analytics.
* **Open Source:** Inspect and verify the implementation at [github.com/DeveloperNaveen369](https://github.com/DeveloperNaveen369/).

---



