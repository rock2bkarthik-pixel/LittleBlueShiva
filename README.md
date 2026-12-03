# Little Blue Shiva — Android Live Wallpaper starter project

A native Android `WallpaperService` project for the Samsung Galaxy S26 Ultra. It includes the generated 3D-style Shiva artwork and a custom Canvas renderer with:

- Accelerometer-based spatial/parallax movement
- Shake gesture to launch, spin and return a custom animated trishul with a blue energy impact ripple
- Swipe gesture to trigger a directional trishul flight
- Single tap aura pulse; double tap blink effect
- Floating particles and ambient blue glow
- A launcher screen that opens Android's live-wallpaper preview/apply flow

## Important build note

This workspace does not contain the Android SDK or Gradle, so an APK could not be compiled or device-tested here. This is the Android Studio source project, not a prebuilt APK. Android Studio with Android SDK Platform 35 and JDK 17 is required to sync and build it. The first Gradle sync needs internet access to download Android Gradle Plugin 8.7.3.

## Build on your computer

1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Extract this ZIP.
3. In Android Studio choose **Open** and select the `LittleBlueShiva` folder.
4. Allow Gradle sync to finish. If prompted, use JDK 17.
5. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. Install the generated debug APK on the S26 Ultra.
7. Open **Little Blue Shiva** → **Preview & set live wallpaper** → choose Home screen, Lock screen, or both if One UI offers that option.

## Device gestures

- Tilt: move the phone gently to see parallax.
- Shake: use a short, gentle shake to trigger the trishul animation. A cooldown prevents repeated triggers.
- Swipe: swipe across the wallpaper preview/home screen to trigger the directional animation (Samsung/One UI may limit wallpaper touch delivery on some screens).
- Tap: tap once for an aura pulse; double tap for the blink effect.

## Good Lock finishing touches

After setting the wallpaper, use Theme Park to create a matching cyan/blue and saffron icon theme. Use Home Up to tune the home-screen grid and hide icon labels if desired. Use LockStar for a clean lock-screen clock placement. Wonderland can be used for additional Samsung-native depth effects, but avoid stacking another animated wallpaper over this live wallpaper.

## Current prototype limitations

- The wallpaper art is a single rendered background image; parallax is simulated by moving the scene, not by independently rendered 3D geometry.
- The trishul is drawn as a 2D vector animation over the artwork. The source artwork also contains its own resting trishul, so the flight effect is a stylized overlay rather than a physically separated 3D object.
- The blink is a brief eye-area overlay, not a facial rig or true character animation.
- Charging-specific animation, animated app icons, and full system-wide glossy UI theming are not included. Android live wallpapers cannot replace system app icons or all One UI surfaces; Theme Park/Good Lock handles those separately.
- The preview/apply flow and touch event behavior can vary by One UI beta build. Test on the device before daily use.
