# Alto Home launcher — online APK build

This project can be built on GitHub Actions without installing Android Studio or the Android SDK on your Windows PC.

## Build the APK using GitHub (browser only)

1. Create or sign in to a free account at https://github.com.
2. Create a new repository. A simple name is `Alto-Home-Launcher`. For easiest setup, choose **Public** (the source contains no credentials or private keys).
3. On the new repository page, choose **Add file → Upload files**.
4. Extract this ZIP on your PC. Open the extracted `Alto_Home_Online_Build` folder, select all its contents **including the hidden `.github` folder**, and upload them to the repository. If Windows does not show `.github`, enable **View → Show → Hidden items** in File Explorer.
5. Commit the uploaded files to the `main` branch.
6. Open the repository's **Actions** tab. Select **Build Alto Home APK** and, if prompted, enable GitHub Actions. The first push to `main` should also start the workflow automatically.
7. Wait for the run to show a green check mark. Open that run and scroll to **Artifacts**.
8. Download **Alto-Home-APK**. Extract the downloaded artifact ZIP; inside is `app-debug.apk`.
9. Copy `app-debug.apk` to your USB drive, connect it to the car head unit, and open it with the head unit's file manager to install. Android may ask you to allow installation from that file manager; only enable it for the installer you are using.
10. After installation, open **Settings → Default apps → Home app** and select **Alto Home**. Keep the original Theme launcher available so you can switch back if needed.

## Build configuration

The workflow uses Java 17 and Gradle 8.9, then runs `gradle assembleDebug`. The APK is uploaded as a GitHub Actions artifact for 14 days.

## Important limitations

This is a starter implementation, not a tested release APK. The head unit's vendor radio, Bluetooth, CAN and steering-wheel integrations are not known and are not controlled by this sample. The clock uses Android system time. The welcome chime is synthesized tones, not a recorded sound. The launcher must be tested on the head unit before relying on it. Android normally opens the selected HOME app when Home is pressed, but cold-boot behavior can vary with vendor firmware.
