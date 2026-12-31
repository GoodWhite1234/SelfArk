#!/bin/sh
set -eu
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -encoding UTF-8 -Xlint:all,-options -Werror -d "$out" *.java
java -cp "$out" selfark.ArkTest
java -cp "$out" selfark.MemoryToolsTest
java -cp "$out" selfark.MobileTest
python3 restart.py "$out"
java -cp "$out" selfark.ArchiveTest
java -cp "$out" selfark.LanguageTest
java -cp "$out" selfark.RestoreBoundaryTest
java -cp "$out" selfark.ProfileTest
java -cp "$out" selfark.StartupTest
java -cp "$out" selfark.LayerTest
java -cp "$out" selfark.ProfileTagsTest
java -cp "$out" selfark.LayerJournalTest
