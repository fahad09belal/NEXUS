#!/usr/bin/env python3
"""Extract read-only ASCII fingerprints from an RM-635 firmware image.

This is a triage tool only. It does not patch, repackage, or flash firmware.
"""
from __future__ import annotations

import argparse
import re
from pathlib import Path

PATTERNS = re.compile(
    rb"RAP3G with [^\x00\r\n]{1,80}|RAPGSM|HW : RAPv[0-9.]+|"
    rb"loader_ICPR[0-9A-Za-z_]+|Elf2flash [^\x00\r\n]{1,40}|"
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
    print(f"standard_elf_magic_present={data.find(bytes.fromhex('7f454c46')) >= 0}")
    print("matches:")
    for match in PATTERNS.finditer(data):
        value = match.group().decode("ascii", errors="replace")
        print(f"  0x{match.start():08x}  {value}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
