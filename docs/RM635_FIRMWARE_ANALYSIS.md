# RM-635 Firmware Inspection Notes

Source: firmware files already committed in this repository, inspected from branch `feature/native-arm9-core`.
Device target: Nokia 2690 / RM-635.
Firmware build identified in the image: `V 10.65`, dated `09-12-10`.

## Repository artifacts inspected

| File | Bytes | Git blob SHA |
|---|---:|---|
| `rm635__10.65.mcusw` | 18,859,528 | `83f7caec67371db608eef24b03021e28199efc59` |
| `rm635__10.65.image_s_blue` | 10,629,344 | `f78ed1ada718eb919ffd5d84c6677f443939df41` |
| `rm635__10.65.ppm_mr` | 3,349,037 | `f02d7b5d11c279505033e233dcaf72fd907184a0` |
| `Nokia 2690 RM-635 flashfile9.blogspot.com.zip` | 22,893,665 | `b779a5cd47ec7e7be731fe7c0b88d37981890240` |

These are Git blob object IDs, not cryptographic SHA-256 checksums.

## Direct observations from MCU software image

The MCU image begins with bytes:

```
b2 00 00 50 42 00 00 00 12 e6 04 4d 00 89 e2 d4 ...
```

ASCII strings found in the binary include:

- `RAPGSM` at file offset `0x7a1d9`.
- `Cannot identify cpu` at `0xdacaa8`.
- `* Processor register dump:` at `0x48fa5` and `0x210d5a`.
- `Storing ARM regs...` at `0x49021` and `0x210dd2`.
- Diagnostic labels `MCU Version`, `DSP Version`, `HAL version`, and `CPU Version` around `0x11b4cbc`–`0x11b4d16`.
- Device/product strings `Nokia 2690`, `Nokia 2690RM-635`, `NMPV2690`, and `RM-635` around `0xf3d450`–`0xf3d49b`.
- The firmware identification block contains `V 10.65`, `09-12-10`, and `RM-635` around `0x11c0048`.

The `OMAP` match found elsewhere is inside a resource identifier (`QGN_MENU_SINGLE_OMAPOC`); it is not evidence that the handset uses an OMAP processor.

## Additional verified MCU-loader fingerprints

A second byte-level pass over the full 18,859,528-byte MCU image found:

| File offset | Exact embedded string | Interpretation |
|---:|---|---|
| `0x735a` | `RAP3G with 235,2 MHz` | Loader diagnostic identifies a RAP3G configuration with a 235.2 MHz label |
| `0x745e` | `HW : RAPv2` | Hardware-family diagnostic |
| `0x746a` | `HW : RAPv3.01` | Hardware-revision diagnostic |
| `0x747a` | `HW : RAPv3.03` | Hardware-revision diagnostic |
| `0x5763`, `0x5b95`, `0x5fc7` | `loader_ICPR72_09w51` | Repeated loader build identifier |
| `0xfa` | `Elf2flash 09.07.000` | Firmware image/toolchain provenance string |
| `0x84b2` | `hw_conf: SDRAM: %d MB at %08X` | Hardware-configuration reporting format |
| `0x84d2` | `hw_conf: NOR Flash 1: %d MB` | NOR flash configuration reporting format |
| `0x84ee` | `hw_conf: NOR Flash 0: %d MB` | NOR flash configuration reporting format |
| `0x857c` | `hw_conf: MCU speed: %3.1lf MHz` | Runtime hardware-configuration reporting format |
| `0x85a2` | `hw_conf: DSP speed: %3.1lf MHz` | Runtime hardware-configuration reporting format |

The strings establish that this image contains RAP3G/BB5 loader and hardware
configuration code, and that the loader has diagnostic paths for SDRAM, NOR
flash, MCU speed and DSP speed. The format strings do not disclose the actual
runtime memory sizes or base addresses; those values are supplied dynamically
by the hardware-configuration records.

A byte scan found no standard ELF magic sequence (`7f 45 4c 46`) in this
MCU image. This means the file is not itself a conventional ELF container;
it does not identify the internal executable layout or rule out embedded
code in Nokia-specific firmware structures.

The same scan searched for textual core identifiers such as ARM9TDMI,
ARM926, ARMv4, ARMv5 and Cortex names and found none. This is not a
disassembly-based CPU identification. The `RAP3G with 235,2 MHz` label is
stronger evidence for the target's RAP3G/235.2 MHz platform description, but
the exact ARM core and instruction-set profile remain unconfirmed.

The repository's read-only scanner now reports these loader fingerprints and
whether standard ELF magic is present:

```sh
python3 tools/inspect_rm635_firmware.py rm635__10.65.mcusw
```

## Companion image observations

- `image_s_blue` has a related Nokia firmware container header and contains repeated `RM-635`, `Nokia 2690`, `10.65`, and `09-12-10` strings.
- `ppm_mr` has a related container header and contains `RM-635`, `10.65`, and `09-12-10` near its beginning.
- The ZIP artifact is a ZIP archive (magic bytes `50 4b 03 04`) and is a separate package from the raw MCU image.

## What this establishes—and what it does not

Established directly from the repository artifacts:

1. The repository contains the exact RM-635 firmware family artifacts used for this investigation.
2. The MCU image identifies itself with the RAPGSM platform string and contains ARM register diagnostic text.
3. The image includes a CPU-identification failure message and a CPU Version diagnostic label.
4. The product/version strings identify Nokia 2690 / RM-635, build 10.65, dated 09-12-10.

Not established yet:

- The exact ARM core revision or ARM architecture profile.
- The MCU's executable RAM regions, reserved regions, and memory map.
- The native application entry ABI, loader contract, relocation rules, or executable-memory policy.
- A callable graphics, keypad, timer, storage, or audio service interface.
- Whether the S40 Homebrew SDK can start a native payload on RM-635 firmware 10.65.

A string mentioning ARM registers is not enough to identify ARM9 specifically. Likewise, the CPU diagnostic label is a UI/debug label, not a CPU identification result. The `OMAP` resource string above must not be used as chipset evidence.

## NEXUS engineering next steps

1. Parse the firmware container structure and build a section/segment inventory with bounds checks.
2. Identify executable regions and code/data boundaries without modifying the handset firmware.
3. Analyze the CPU-identification routine around the `Cannot identify cpu` reference and verify instruction mode and architecture using disassembly plus corroborating code patterns.
4. Locate startup, exception, memory initialization, and service-dispatch code; derive candidate RAM ranges only when supported by references and cross-checks.
5. Compare those findings with the S40 Homebrew SDK's loader and device-port contracts.
6. Add an RM-635 profile only after the loader ABI, memory rules, and required services are demonstrated. Keep all experimental work in host-side analysis and a reversible application payload; do not flash modified MCU firmware.

This report is reverse-engineering evidence, not a claim that NEXUS is already installable or executable natively on the Nokia 2690.
