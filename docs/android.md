# Android: what was built, installed and verified

The Android arm is real: an APK was assembled from a focused closure, installed on a dedicated
emulator, launched, and the multiplatform code's own output was read back from the device.

## Layout

| Project | Plugin | Role |
| --- | --- | --- |
| `:android-app` | `dev.luisamartins.focus.android-app` -> `com.android.application` | standalone sample app |
| `:feature-000-*`, `:feature-001-*` | `dev.luisamartins.focus.kmp-module` | multiplatform modules that also declare the Android target |
| `:platform`, `:platform-core` | `dev.luisamartins.focus.kmp-module` | the shared hub, also Android-enabled |

The Android target of the multiplatform modules uses Google's dedicated
`com.android.kotlin.multiplatform.library` plugin, which is the route Kotlin 2.3+ points at; the
old `androidTarget` on `com.android.library` is deprecated. The app module is a plain
`com.android.application`, and AGP 9's built-in Kotlin support handles its Kotlin compilation
(applying `org.jetbrains.kotlin.android` on top of AGP 9 is rejected by AGP itself).

Android is enabled only on the modules that need it, through
`tools/generate_graph.py --android-features N`, because AGP's supported Gradle window is narrower
than Kotlin's (`docs/versions.md`).

## Environment used

Everything Android lives **outside** the repository, in an experiment-local SDK, so no shared SDK
was modified and no unrelated device could be reached:

* SDK root: experiment-local, containing `platform-tools`, `platforms;android-36`,
  `build-tools;36.0.0`, `emulator`, `system-images;android-36;aosp_atd;x86_64`;
* AVD: `focus-poc-avd`, created for this work, in an experiment-local `ANDROID_AVD_HOME`;
* emulator started headless on a fixed port with `-no-window -no-audio -no-boot-anim -no-snapshot`.

`scripts/android_check.sh` refuses to run unless `ANDROID_SERIAL` is set, the serial is an
`emulator-*` serial, and `adb emu avd name` reports exactly `focus-poc-avd`. Only the sample
package is installed, and it is uninstalled before each install so the check never reports a stale
result.

## Result

```
target: emulator-5556 (AVD focus-poc-avd)
== assemble (timed)
   apk: android-app/build/outputs/apk/debug/android-app-debug.apk (1179500 bytes) assemble_ms=13431
== install only this package (timed separately)
   install_ms=368
== verify the package is really installed
package:dev.luisamartins.focus.sample
    codePath=/data/app/~~tOXHQTU7Hl6AHz62WuOUsQ==/dev.luisamartins.focus.sample-DU-kkeY5AMNIKcYIuHAzsg==
    versionName=0.1.0
== launch and read what the multiplatform code printed on the device
I FocusSample: feature-000:api@android+platform@android/platform-core@android|impl@android|deps=
I FocusSample: feature-001:api@android+platform@android/platform-core@android|impl@android|deps=
android check OK (assemble_ms=13431 install_ms=368)
```

The logcat lines are the proof that matters: `api@android`, `impl@android` and
`platform@android/platform-core@android` are the Android `actual` implementations of `expect`
declarations in `commonMain`, including the transitively-reached hub, running in the app process on
the device. The build that produced this APK configured 7 of 515 projects.

Assemble and install are timed and reported separately; neither number is mixed into the
`benchmarks/` results.

## Caveats

* Timings come from a single run of each step on a headless `aosp_atd` emulator; they are not
  benchmark-grade and were not repeated n times.
* No instrumented (`connectedAndroidTest`) run: the check launches the activity and reads logcat
  instead, which is enough to prove the code executed on device but is not a test harness.
* No Apple targets (macOS required), and no release signing.
