#!/usr/bin/env bash
# Build engine BlackBox (Bcore AAR + black-reflection JAR) untuk build lokal.
# Dipakai CI juga secara manual — workflow memanggil langkah yang sama.
# Syarat: JDK 21, Android SDK 35 + NDK 29.0.13846066, git, python3.
#
#   ./tools/build-bcore.sh
#
# Hasil: app/libs/bcore-release.aar + app/libs/black-reflection.jar
# (keduanya TIDAK di-commit — lihat .gitignore).
set -euo pipefail
cd "$(dirname "$0")/.."

NBB_PIN="89b59836c66f173756a4ae258cf379a957649820"
WORKDIR="${NBB_WORKDIR:-/tmp/newblackbox-multiclone}"

if [ ! -d "$WORKDIR/.git" ]; then
  git clone https://github.com/ALEX5402/NewBlackbox.git "$WORKDIR"
fi
cd "$WORKDIR"
git fetch --quiet origin
git checkout --quiet "$NBB_PIN"
cd "$OLDPWD"

python3 tools/patch-bcore-split.py "$WORKDIR"

cd "$WORKDIR"
chmod +x gradlew
./gradlew :Bcore:assembleRelease --console=plain
./gradlew :black-reflection:jar --console=plain
cd "$OLDPWD"

mkdir -p app/libs
cp "$WORKDIR/Bcore/build/outputs/aar/Bcore-release.aar" app/libs/bcore-release.aar
cp "$WORKDIR/black-reflection/build/libs/black-reflection.jar" app/libs/black-reflection.jar
ls -la app/libs/
echo "Engine siap di app/libs/ — lanjutkan: ./gradlew assembleDebug"
