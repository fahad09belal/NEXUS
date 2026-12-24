#!/usr/bin/env python3
"""Find embedded ELF headers in extracted Nokia firmware files.

This is an evidence-gathering helper, not proof that the phone can execute
those binaries. Run it against the firmware directory and any binwalk output.
Uses only the Python standard library.
"""
import os
import sys

MACHINES = {
    3: "Intel 80386",
    8: "MIPS",
    20: "PowerPC",
    21: "PowerPC64",
    40: "ARM",
    42: "SuperH",
    62: "x86-64",
    183: "AArch64",
    243: "RISC-V",
}

def inspect(path):
    try:
        with open(path, "rb") as f:
            data = f.read()
    except (OSError, MemoryError) as exc:
        print("SKIP", path, str(exc))
        return 0

    count = 0
    start = 0
    while True:
        off = data.find(b"\x7fELF", start)
        if off < 0:
            break
        start = off + 4
        if off + 20 > len(data):
            continue
        ident = data[off:off + 16]
        elf_class = ident[4]
        encoding = ident[5]
        if elf_class not in (1, 2) or encoding not in (1, 2):
            continue
        endian = "<" if encoding == 1 else ">"
        machine = int.from_bytes(data[off + 18:off + 20],
                                 "little" if encoding == 1 else "big")
        bits = {1: "ELF32", 2: "ELF64"}[elf_class]
        byte_order = {1: "little-endian", 2: "big-endian"}[encoding]
        print("{} offset=0x{:x} {} {} e_machine={} ({})".format(
            path, off, bits, byte_order, machine,
            MACHINES.get(machine, "unknown")))
        count += 1
    return count

def main():
    roots = sys.argv[1:] or ["."]
    total = 0
    for root in roots:
        if os.path.isfile(root):
            total += inspect(root)
            continue
        for base, _, names in os.walk(root):
            for name in names:
                total += inspect(os.path.join(base, name))
    print("ELF headers found:", total)
    if not total:
        print("No ELF headers found. This does not identify the handset CPU;")
        print("the firmware may use another executable/container format.")

if __name__ == "__main__":
    main()
