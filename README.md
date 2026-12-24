# mFSTRIM
A real, non-root fstrim utility for Android phones, tablets and TVs.

## How does it work?
Android keeps a hidden setting, `fstrim_mandatory_interval`. At startup it compares that value with the age of the last trim, and [runs one](https://cs.android.com/android/platform/superproject/+/master:frameworks/base/services/core/java/com/android/server/pm/FreeStorageHelper.java) if the last is too old. mFSTRIM lets you choose the interval. It never trims immediately: the change takes effect at the next startup.

## Setup
Changing the setting needs a permission that Android only grants over ADB or with root. Turn on USB debugging and run:

```
adb shell pm grant com.draco.mfstrim android.permission.WRITE_SECURE_SETTINGS
```

If your device is rooted, tap **Grant with root** in the app instead.

The system setting stays as you left it if you uninstall the app. Choose **System default** first if you want it cleared.

## Building
Requires JDK 17 or later and Android SDK 37.

```
./gradlew testDebugUnitTest assembleDebug
```

Every push also builds a debug APK, attached to the run under the repository's **Actions** tab.

## License
[BSD 2-Clause](LICENSE)
