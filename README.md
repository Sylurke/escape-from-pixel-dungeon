# Escape from Pixel Dungeon

An unofficial modification of [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) 4.0.4 by Evan Debenham, which is based on [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle) by Watabou. Neither of them makes or endorses this version. Please don't send them questions or bug reports about it.

Instead of one long descent there are raids from a camp: a random dungeon of 5 to 15 floors, sometimes a boss at the end, a return with the loot, and a camp that outlives the hero. The game is in English and Polish.

This version was changed in December 2026. The code was written with the help of an AI model (Claude). Shattered Pixel Dungeon itself is made without generative AI.

- Rules of raids and the camp: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/raid/`
- Texts: `core/src/main/assets/messages/custom/`
- Graphics are drawn by scripts in `tools/art/`
- [Privacy policy](PRIVACY.md)

## Building

Java 21 and, for Android, the Android SDK are needed.

    ./gradlew :android:assembleDebug                 a test version for Android
    ./gradlew :android:bundleRelease                 an unsigned bundle for Google Play
    NO_ANDROID=1 ./gradlew :desktop:release          a version for computers
    NO_ANDROID=1 ./gradlew :desktop:raidTest         a test of whole raids (needs a display)

The guides from Shattered Pixel Dungeon are in [docs](docs/getting-started.md).

## Licence

GNU General Public License, version 3 or later, as in the original: see [LICENSE.txt](LICENSE.txt). All the credits are also in the game, on the "About" page.
