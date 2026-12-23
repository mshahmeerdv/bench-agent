# Bench Agent — the Device Owner helper for the Android Fleet Controller

Not a product. Scaffolding: exists only to turn USB debugging on from the QR
provisioning flow so the controller (android-fleet-controller) can take over.
A factory reset removes it (see ANDROID-CONTROLLER.md Part F.2).

## What it does

1. QR provisioning installs it as Device Owner (the QR payload names
   `com.exactsolutions.benchagent/com.exactsolutions.benchagent.AgentAdminReceiver`).
2. On provisioning complete it flips, via DevicePolicyManager.setGlobalSetting:
   - `DEVELOPMENT_SETTINGS_ENABLED = 1` (developer mode)
   - `ADB_ENABLED = 1` (USB debugging — the reason this app exists)
   - `STAY_ON_WHILE_PLUGGED_IN = 7` (never sleep while cabled)
3. MainActivity is a status screen: Device Owner?, settings actually flipped?,
   `Build.getSerial()` (works for Device Owner — the Part A.9 prize), retry button,
   remove-owner button.

Zero dependencies, no internet permission, no network code, min SDK 24.

## Build

    keytool -genkeypair -v -keystore bench-agent.jks -alias bench -keyalg RSA -keysize 2048 -validity 10000
    # wire the keystore into app/build.gradle.kts signingConfig, then:
    ./gradlew assembleRelease

## QR payload (after building — recompute checksum, it must match the SIGNED apk)

    openssl dgst -sha256 -binary app-release.apk | base64

```json
{"android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME":"com.exactsolutions.benchagent/com.exactsolutions.benchagent.AgentAdminReceiver","android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_DOWNLOAD_LOCATION":"<https url of the apk>","android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_CHECKSUM":"<base64 sha256>","android.app.extra.PROVISIONING_WIFI_SSID":"<ssid>","android.app.extra.PROVISIONING_WIFI_PASSWORD":"<password>","android.app.extra.PROVISIONING_WIFI_SECURITY_TYPE":"WPA","android.app.extra.PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED":true}
```

## The unknown this app tests (Part F.2 #3)

Whether OEM ROMs (ColorOS 11 / EMUI 8) honor a Device Owner's `ADB_ENABLED`
call. If MainActivity shows `Device Owner: YES` but `adb_enabled: 0` after
Retry, the answer is no and Part F's manual-first-touch decision is final.

Note: the per-PC "Allow USB debugging?" RSA prompt still appears once when
the controller first connects — no API can pre-authorize it.
