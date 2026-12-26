#!/usr/bin/env bash
# Logic tests that need no Minecraft: the pathfinder, the schematic reader and the color picker maths.
# They use tiny stand-ins for the few game classes involved. Needs a JDK and python3.   usage: tools/tests/run-tests.sh
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
root="$(cd "$here/../.." && pwd)"
src="$root/src/client/java/net/nexoria/client"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

echo "== pathfinder =="
mkdir -p "$work/pf/net/nexoria/client/core"
cp -r "$here/stubs/net/minecraft" "$work/pf/net/minecraft"
rm -rf "$work/pf/net/minecraft/util" "$work/pf/net/minecraft/world"
python3 - "$src/core/Pathfinder.java" "$work/pf/net/nexoria/client/core/Pathfinder.java" <<'PY'
import sys
s = open(sys.argv[1]).read()
s = s.replace('import net.minecraft.client.Minecraft;\n', '')
a = s.index('\t/** Path over the real world. */')
b = s.index('\t/**\n\t * @param goal')
open(sys.argv[2], 'w').write(s[:a] + s[b:])
PY
cp "$here/src/PathfinderTest.java" "$work/pf/"
javac -d "$work/pf/out" $(find "$work/pf" -name '*.java')
java -cp "$work/pf/out" PathfinderTest

echo "== schematic reader =="
mkdir -p "$work/sc/net/nexoria/client/core" "$work/sc/net/minecraft/world/level/block"
cp "$src/core/Schematic.java" "$work/sc/net/nexoria/client/core/"
cp "$here/stubs/schem/BlockLists.java" "$work/sc/net/nexoria/client/core/"
cp "$here/stubs/net/minecraft/world/level/block/Block.java" "$work/sc/net/minecraft/world/level/block/"
cp "$here/src/SchematicTest.java" "$here/src/SchematicRejectTest.java" "$work/sc/"
javac -d "$work/sc/out" $(find "$work/sc" -name '*.java')
python3 "$here/gen_schematics.py" "$work/files"
bad=0
for f in "$work"/files/*; do
  [ -f "$f" ] || continue
  case "$f" in *.expected) continue;; esac
  java -cp "$work/sc/out" SchematicTest "$f" | tail -n +2 | sed 's/^  //' | sort > "$work/got.txt"
  if diff -q "$work/got.txt" "$f.expected" > /dev/null; then echo "PASS $(basename "$f") ($(wc -l < "$f.expected") blocks)"; else echo "FAIL $(basename "$f")"; bad=1; fi
done
[ "$bad" = 0 ]
# hostile files, with a small heap and a time limit so a memory or CPU problem fails the run
timeout 60 java -Xmx256m -cp "$work/sc/out" SchematicRejectTest "$work"/files/bad/*

echo "== color picker =="
mkdir -p "$work/co/net/nexoria/client/setting"
cp -r "$here/stubs/com" "$here/stubs/net" "$work/co/" 2>/dev/null || true
cp "$src/setting/ColorSetting.java" "$work/co/net/nexoria/client/setting/"
rm -rf "$work/co/net/minecraft/core" "$work/co/net/minecraft/world"
cp "$here/src/ColorTest.java" "$work/co/"
javac -d "$work/co/out" $(find "$work/co" -name '*.java')
java -cp "$work/co/out" ColorTest
echo "all logic tests passed"
