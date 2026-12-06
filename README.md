# EverFresh

EverFresh is a simple Android app that schedules an automatic device reboot at a preset interval.

It is designed for **managed/provisioned Android devices** where the app can be set as **Device Owner**. On regular consumer (non-rooted) devices, Android does not allow apps to reboot the system.

![EverFresh main screen](docs/images/screenshot-main.png)

## Features

- Set a reboot interval in **minutes** or **hours**
- Enable/disable scheduled reboot
- Trigger a manual **Reboot now** action
- Activate Device Admin from within the app
- Shows Device Admin / Device Owner status
- Re-arms the schedule after device boot

## How it works

EverFresh stores the selected interval and enabled state in `SharedPreferences`. When scheduling is enabled, it sets an exact alarm with `AlarmManager`. When the alarm fires, `RebootReceiver` checks the saved state and Device Admin status, then requests a reboot through `DevicePolicyManager.reboot()`.

### Architecture

```mermaid
flowchart TD
    A[MainActivity\nUI: interval, enable, save, reboot now] -->|Save settings| B[Prefs\nSharedPreferences]
    A -->|Schedule / cancel| C[RebootScheduler\nAlarmManager exact alarm]
    A -->|Request admin| D[DevicePolicyManager\nACTION_ADD_DEVICE_ADMIN]

    C -->|PendingIntent\nACTION_REBOOT| E[RebootReceiver]
    F[Device boot completed] -->|BOOT_COMPLETED| E

    E -->|Read enabled + interval| B
    E -->|Reschedule next run| C
    E -->|Check admin/owner + reboot| G[DevicePolicyManager.reboot]
    G --> H[Android system reboot]

    I[AdminReceiver\nDeviceAdminReceiver] -.->|Admin enabled/disabled| A
```

### Reboot flow

```mermaid
sequenceDiagram
    participant U as User
    participant M as MainActivity
    participant P as Prefs
    participant S as RebootScheduler
    participant AM as AlarmManager
    participant R as RebootReceiver
    participant DPM as DevicePolicyManager

    U->>M: Set interval and tap "Save schedule"
    M->>P: Save enabled=true + interval
    M->>S: scheduleNext()
    S->>AM: setExactAndAllowWhileIdle(ACTION_REBOOT)

    AM-->>R: ACTION_REBOOT broadcast
    R->>P: Is scheduling enabled?
    R->>S: scheduleNext() (re-arm)
    R->>DPM: reboot(adminComponent)
    alt App is Device Owner
        DPM-->>U: Device reboots
    else Not Device Owner
        DPM-->>R: SecurityException
        R-->>R: Log failure (no reboot)
    end
```

## Important limitation

Android blocks programmatic reboots for normal apps.

- **Device Admin active:** required, but **not sufficient** by itself.
- **Device Owner:** required for `DevicePolicyManager.reboot()` to succeed.
- **Regular/non-rooted personal device:** the app UI and scheduling work, but the reboot action will be denied by the system.

This is expected Android security behavior.

## Requirements

- Android device (project currently configured for `minSdk 37`, `targetSdk 37` in this repository)
- Android Studio / Android SDK
- Java runtime for Gradle (Android Studio JBR works)

## Build

```bash
./gradlew :app:assembleDebug
```

If your system Java is not configured, you can use Android Studio's bundled JBR:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug
```

## Install on a device

```bash
./gradlew :app:installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Launch the app:

```bash
adb shell am start -n com.example.everfresh/.MainActivity
```

## Device Owner setup (for actual reboot)

1. Install the app on the device.
2. Open the app and enable **Device Admin**.
3. Provision the app as Device Owner (must be done on an eligible device, typically with no accounts added yet):

```bash
adb shell dpm set-device-owner com.example.everfresh/.AdminReceiver
```

4. Set the interval and enable scheduling.

> Note: `dpm set-device-owner` fails if accounts are already present on the device. Use a freshly provisioned/test device or remove accounts before provisioning (device-specific and potentially disruptive).

## Permissions

Declared in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml):

- `RECEIVE_BOOT_COMPLETED` - re-arm the schedule after reboot/boot.
- `SCHEDULE_EXACT_ALARM` - schedule precise reboot times (Android 12+ may require user approval in system settings).

## Project structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/everfresh/
│   ├── MainActivity.java        # UI and user actions
│   ├── Prefs.java               # SharedPreferences storage
│   ├── RebootScheduler.java     # AlarmManager scheduling
│   ├── RebootReceiver.java      # Reboot trigger / boot reschedule
│   └── AdminReceiver.java       # Device admin callbacks
└── res/
    ├── layout/activity_main.xml
    ├── values/strings.xml
    └── xml/device_admin_receiver.xml
```

## Testing notes

Manual test performed during development:

- APK installed successfully on a physical Android device via `adb`.
- Main activity launched successfully.
- Reboot broadcast was manually triggered; the receiver executed the reboot path.
- On a non-Device-Owner device, the system correctly denied reboot with `SecurityException: Calling identity is not authorized`.

This confirms the app flow works, and also confirms the platform restriction.

## Troubleshooting

- **"Reboot failed: the app must be set as Device Owner..."**
  - The app is not Device Owner. Device Admin alone is not enough.
- **`dpm set-device-owner` fails with "already some accounts on the device"**
  - Remove accounts / use a freshly provisioned device before setting Device Owner.
- **Schedule does not fire exactly on time**
  - Check exact alarm permission on Android 12+ (`Alarms & reminders`).
- **Schedule lost after reboot**
  - Ensure the app is installed for the user receiving boot broadcasts and that boot completed broadcast is delivered.

## Safety

Use this app carefully. Automatic reboot will interrupt active work and can cause data loss in other apps. Prefer using it only on dedicated managed devices (kiosks, test devices, signage, etc.).

## License

This project is licensed under the GNU General Public License v3.0 (GPL-3.0). See [LICENSE](LICENSE).
