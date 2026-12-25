#!/usr/bin/env python3
"""Extract useful ASCII fingerprints from an RM-635 firmware image.

This is a read-only triage tool. It does not patch, repackage, or flash firmware.
"""
from __future__ import annotations

import argparse
import re
from pathlib import Path

PATTERNS = re.compile(
    rb"RAP3G with [^\x00\r\n]{1,80}|HW : RAPv[0-9.]+|"
    rb"BB5|Tahvo|Betty|Retu|VCore|SDRAM|NOR Flash|"
    rb"Processor register dump|Storing ARM regs|"
    rb"CPU Version|MCU Version|DSP Version|HAL version|"
    rb"Cannot identify cpu|UPDAPP|PASUBTOC|PRIMAPP",
    re.IGNORECASE,
)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("firmware", type=Path, help="path to the firmware image")
    args = parser.parse_args()

    data = args.firmware.read_bytes()
    print(f"file={args.firmware}")
    print(f"size={len(data)} bytes")
    print("matches:")
    seen: set[tuple[int, bytes]] = set()
    for match in PATTERNS.finditer(data):
        key = (match.start(), match.group())
        if key in seen:
            continue
        seen.add(key)
        value = match.group().decode("ascii", errors="replace")
        print(f"  0x{match.start():08x}  {value}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
