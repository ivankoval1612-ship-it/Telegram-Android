#!/bin/sh
# Tests for the mod logic that does not need Android.
set -e
cd "$(dirname "$0")/.."
out=$(mktemp -d)
M=TMessagesProj/src/main/java/org/telegram/mod
javac --release 17 -d "$out" $M/folders/FolderTree.java $M/notifications/QuietWindow.java mod-tests/ModLogicTest.java
java -cp "$out" ModLogicTest
rm -rf "$out"
