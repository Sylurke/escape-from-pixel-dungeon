#!/usr/bin/env bash
# Installs an APK on an emulated phone, plays a little and fails if the game crashes.
# Usage: phone-test.sh game.apk package.name
set -eu
APK=$1 PACKAGE=$2 OUT=phone-test IMAGE="system-images;android-35;google_apis;x86_64"
SDK=${ANDROID_HOME:-$ANDROID_SDK_ROOT}
export PATH="$SDK/cmdline-tools/latest/bin:$SDK/platform-tools:$SDK/emulator:$PATH"
#the tools don't agree on where phones are kept unless they are told
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$OUT" "$ANDROID_AVD_HOME"

sudo chmod 666 /dev/kvm
yes | sdkmanager --licenses > /dev/null || true
sdkmanager --install "$IMAGE" emulator platform-tools > /dev/null
echo no | avdmanager create avd --force -n phone -k "$IMAGE" -d pixel_6
emulator -accel-check || true
emulator -avd phone -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -memory 3072 > "$OUT/emulator.log" 2>&1 &
timeout 400 adb wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 2; done' || { echo "The phone didn't start:"; tail -40 "$OUT/emulator.log"; exit 1; }
sleep 15

shot(){ adb exec-out screencap -p > "$OUT/$1.png"; }
alive(){
	if ! adb shell pidof "$PACKAGE" > /dev/null; then
		echo "The game isn't running after: $1"
		adb logcat -d > "$OUT/logcat.txt"
		grep -A40 -E "FATAL EXCEPTION|AndroidRuntime" "$OUT/logcat.txt" | head -80
		exit 1
	fi
}
tap(){ adb shell input tap "$1" "$2"; sleep "${3:-3}"; }

adb install "$APK"
adb logcat -c
adb shell cmd immersive_mode_confirmations none 2> /dev/null || true
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell am start -W -n "$PACKAGE/com.shatteredpixel.shatteredpixeldungeon.android.AndroidLauncher"
sleep 25
shot 1-start; alive start

# the places are in a 1080x2400 picture: into the camp, a class, a raid, a few steps and the backpack
i=2
for spot in ${SPOTS:-540,2060 540,100 540,1708 475,1170 540,1321 800,2325 540,1347 540,1280 540,1680 540,1680 540,1200 540,1000 300,1200 800,1300 540,1500 950,2330 540,1100}; do
	tap "${spot%,*}" "${spot#*,}" 5
	shot "$i-tap"; alive "tap $i"
	i=$((i+1))
done

# leaving and coming back, then a cold start
adb shell input keyevent HOME; sleep 3
adb shell am start -W -n "$PACKAGE/com.shatteredpixel.shatteredpixeldungeon.android.AndroidLauncher"; sleep 5
shot "$i-back"; alive "coming back"
adb shell am force-stop "$PACKAGE"
adb shell am start -W -n "$PACKAGE/com.shatteredpixel.shatteredpixeldungeon.android.AndroidLauncher"; sleep 15
shot "$((i+1))-again"; alive "second start"

adb logcat -d > "$OUT/logcat.txt"
if grep -E "FATAL EXCEPTION" "$OUT/logcat.txt"; then exit 1; fi
echo "THE GAME RUNS ON A PHONE"
