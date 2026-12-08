#!/usr/bin/env bash
# Использование: ./setup-tdlib.sh /путь/к/td-master/example/android/tdlib
set -e
SRC="${1:?укажите папку tdlib, собранную build-tdlib.sh}"
DST="$(cd "$(dirname "$0")" && pwd)/app/src/main"
mkdir -p "$DST/java/org/drinkless/tdlib" "$DST/jniLibs"
cp -v "$SRC"/java/org/drinkless/tdlib/*.java "$DST/java/org/drinkless/tdlib/"
cp -rv "$SRC"/libs/* "$DST/jniLibs/"
echo "Готово. Откройте проект в Android Studio."
