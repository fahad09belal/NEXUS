#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname "$0")/.." && pwd)
OUT="$ROOT/build/arm-core-test"
mkdir -p "$OUT"
javac -source 7 -target 7 -d "$OUT" \
  "$ROOT/src/Armv5Cpu.java" \
  "$ROOT/src/GuestMemory.java" \
  "$ROOT/src/Elf32Loader.java" \
  "$ROOT/src/LinuxSyscalls.java" \
  "$ROOT/src/LinuxGuestRuntime.java" \
  "$ROOT/test/ArmCoreSelfTest.java"
java -cp "$OUT" ArmCoreSelfTest
