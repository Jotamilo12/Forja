# Forja

Forja is a step counter for Android. I made it with Pixel phones in mind. It uses the phone's own step sensor, so it barely touches the battery, and all your data stays on the phone.

Current version: **3.29**. The APK is in this folder (`Forja-v3.29.apk`).

## What it does

- Counts your steps all day, even with the screen off.
- Reports by day (hour by hour), week, month and year, with distance, calories and time.
- If you went for a walk without your phone, you can add it by hand from Reports. Pick the day, tap the hour and type the distance or the steps. It spreads them over the hours for you, and you can delete it if you got it wrong.
- A goal in steps or distance, daily or as an average over the week, month or year. The average starts on the first day you have steps, so the days before you installed Forja don't count against you. You get confetti when you reach it.
- Save a backup of everything to a file from Settings, and bring it back on the same phone or a new one.
- A "For you" tab with tips based on your profile, like how many steps to aim for and when to sleep and wake up based on sunrise where you live. That's calculated on the phone, no internet.
- A journey card with milestones, like a marathon or a trip around the world.
- 3 home screen widgets.
- Spanish and English, light and dark theme.
- No internet, no accounts, no ads.
- It starts again by itself when the phone turns on or the app is updated.

## Install

Copy the APK to your phone and open it. Android will ask you to allow installs from that app. The first time, fill in your profile and allow the physical activity and notifications permissions when it asks.

To update, install the new APK on top of the old one. Don't uninstall first or you lose your history. If you need to uninstall or change phones, go to Settings, tap Export and save the file somewhere outside the phone. Then use Import on the new install.

The backup has your steps, walks, sleep, weight, calories, old workouts and profile. It also has your approximate location if you gave it, so keep it private. Importing replaces what the app has at that moment. Forja checks the whole file first, and if something is wrong it leaves your data as it was.

## How the counting works

The step sensor is a counter inside the phone that keeps going even when the app isn't running. Forja saves the last number it read and stores the difference in the hour the sensor says it happened. If the app was stopped for a while, all the steps from that gap end up together in one hour.

Forja keeps a quiet notification so Android doesn't kill it. You can mute it by long pressing it.

## Things to keep in mind

- The package is still `com.jotam.mispasos`, from the very first version. The release key and its passwords stay on my computer, they're not on GitHub on purpose. Don't lose or change them, or updates won't install over the app people already have, so keep a backup of them somewhere safe.
- Forja used to have a gym section (it was called Forja Gym for a while). I took it out in 3.27. The old workout data is still saved, just hidden. The code is still in `ui/gym/` and it's turned off with `workoutEnabled = false` in `app/build.gradle.kts`. The drawings stay in the project but they don't go in the APK. The exercise figures were designed in [proto/figuras-v3](proto/figuras-v3/README.md).

## Building it

My own scripts to build and publish are in the `Herramientas` folder. They stay on my computer, they're not on GitHub. After a real change I double click `Herramientas\compilar-y-publicar.cmd`. It bumps the version, builds, runs the checks, saves the new APK in this folder and uploads it to the Forja folder in Google Drive. Changes to the docs don't need a new build.

If you just want to try something, open this folder in Android Studio and hit Run. The build files go to `%USERPROFILE%\MisPasos-build`, outside OneDrive, so OneDrive doesn't lock files in the middle of a build.

## Tech

- Kotlin and Jetpack Compose (Material 3)
- Room (SQLite) for the hourly history
- A foreground service of type `health` (Android 14+)
- Android 8.0 or newer, targets Android 15

The code is in `app/src/main/java/com/jotam/mispasos/`:

- `data/` the step database, settings and backups
- `service/` the service that listens to the sensor, and the one that starts it on boot
- `util/Sun.kt` sunrise and sunset, offline
- `widget/` the 3 widgets
- `ui/` the screens, charts and theme

## Credits

- Exercise drawings in `app/src/main/assets/exfig/`: [Everkinetic](https://everkinetic.com), [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- Muscle figure in `app/src/main/assets/musfig/`: from the [wger](https://github.com/wger-project/wger) project, based on the muscle charts on Wikimedia Commons, CC BY-SA.

Both belong to the gym section, so right now they're only here in the project. If I turn the gym back on, the app shows these credits in Settings again.

---

Made by Camilo Calderón · [Instagram @jotamilo12](https://www.instagram.com/jotamilo12)
