# Android home-screen widget

Shows soil moisture, temperature, humidity, VPD and the last watering from the camera hub. Two designs:
a green one and a black, white and red one ("Nothing" style). Android 8.0 or newer, English and German.

- Tap the widget to open the dashboard
- Tap the time in the top right corner to refresh; Android also refreshes it every 30 minutes
- If the hub cannot be reached, the last values stay visible and the reason is shown

The widget reads `http://<hub>/data`, so the phone must be in the same network as the hub.

## Build and install

You need JDK 17 and the Android SDK, or simply Android Studio.

1. Set the hub's address in `local.properties` in this folder (git ignores this file):

   ```properties
   sdk.dir=/path/to/Android/Sdk
   hub.url=http://192.168.1.50
   ```

   Without `hub.url` the widget uses `http://greenguardian.local`, which not every phone can resolve.
   An IP address is more reliable; give the hub a fixed one in your router.

2. Build it, and install it on a phone with USB debugging enabled:

   ```bash
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. Long-press the home screen, choose *Widgets* and pick *Green Guardian*.
