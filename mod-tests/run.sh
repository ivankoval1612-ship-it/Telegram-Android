#!/bin/sh
# Tests for the mod logic that does not need Android.
set -e
cd "$(dirname "$0")/.."
out=$(mktemp -d)
M=TMessagesProj/src/main/java/org/telegram/mod
javac --release 17 -d "$out" $M/folders/FolderTree.java $M/notifications/QuietWindow.java $M/notifications/KeywordFilter.java \
  $M/search/SettingsSearch.java $M/commands/CommandParser.java $M/animations/AnimationList.java $M/bookmarks/BookmarkList.java mod-tests/ModLogicTest.java
java -cp "$out" ModLogicTest
javac --release 17 -d "$out" $M/backup/BackupCrypto.java mod-tests/BackupCryptoTest.java
java -cp "$out" org.telegram.mod.backup.BackupCryptoTest
rm -rf "$out"
