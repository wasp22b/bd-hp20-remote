#!/bin/bash
set -e
SDK=$HOME/Android/Sdk
BT=$SDK/build-tools/34.0.0
PJ=~/workspace/bd-hp20-remote-minimal
OUT=$PJ/out
rm -rf $OUT && mkdir -p $OUT/classes $OUT/dex
# Icons are stored as base64 in icons/ (GitHub push here cannot upload binary PNGs).
# Decode them into res/ if missing.
for d in mipmap-xxxhdpi mipmap-xxhdpi mipmap-xhdpi mipmap-hdpi mipmap-mdpi; do
  if [ ! -f "$PJ/res/$d/ic_launcher.png" ] && [ -f "$PJ/icons/${d}_ic_launcher.png.b64" ]; then
    mkdir -p "$PJ/res/$d"
    base64 -d "$PJ/icons/${d}_ic_launcher.png.b64" > "$PJ/res/$d/ic_launcher.png"
  fi
done
echo "javac..."
javac -source 8 -target 8 -cp $SDK/platforms/android-34/android.jar -d $OUT/classes $PJ/src/com/sanu/bdhp20remote/MainActivity.java
echo "d8..."
$BT/d8 --min-api 24 --lib $SDK/platforms/android-34/android.jar --output $OUT/dex $OUT/classes/com/sanu/bdhp20remote/*.class
echo "aapt2 compile..."
$BT/aapt2 compile --dir $PJ/res -o $OUT/compiled.zip
echo "aapt2 link..."
$BT/aapt2 link -o $OUT/unsigned.apk --manifest $PJ/AndroidManifest.xml -I $SDK/platforms/android-34/android.jar -R $OUT/compiled.zip --auto-add-overlay
echo "add dex..."
cd $OUT && cp unsigned.apk app.apk && zip -j app.apk dex/classes.dex
echo "zipalign..."
$BT/zipalign -f 4 app.apk aligned.apk
if [ ! -f $PJ/debug.keystore ]; then
  keytool -genkeypair -v -keystore $PJ/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
echo "apksigner..."
$BT/apksigner sign --ks $PJ/debug.keystore --ks-pass pass:android --key-pass pass:android --out ~/workspace/BD-HP20-Remote.apk aligned.apk
$BT/apksigner verify ~/workspace/BD-HP20-Remote.apk
ls -lh ~/workspace/BD-HP20-Remote.apk
echo "APK READY"
