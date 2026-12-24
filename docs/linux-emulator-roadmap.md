# NEXUS Linux Emulator — Engineering Plan

## Goal

NEXUS remains a Java ME MIDlet for the Nokia 2690 (RM-635). It is not an Android application and it will not attempt to flash, replace, or natively boot the phone's firmware.

The target feature is **local Linux user-space emulation**: NEXUS should obtain a real Linux distribution root filesystem and, if the phone's CPU, memory, Java ME runtime, and storage permit, execute its programs through an emulator.

## Important distinction

A Linux root filesystem (for example, Alpine's minirootfs) is only a collection of files and programs. Downloading or unpacking it does not make Linux run.

To execute Linux programs locally, NEXUS needs all of the following:

1. A CPU instruction emulator for the guest executable architecture.
2. A Linux user-mode ABI/system-call layer (or a much larger virtual machine with a guest kernel).
3. A compatible root filesystem and dynamic loader/libraries.
4. Persistent storage and enough working memory for the emulator, filesystem, and guest programs.
5. A MIDP-compatible way to download and store files on the target phone.

A terminal screen or command-name simulator is not an emulator and must not be presented as one.

## Existing project baseline

- Java ME MIDlet, CLDC 1.1 / MIDP 2.0 API baseline.
- Nokia 2690 target display: 128 × 160 pixels.
- Existing `src/NEXUS.java` is a visual launcher shell. Its six tiles currently display an honest “Module not available” notice.
- Existing GitHub Actions workflow compiles and pre-verifies a JAR. A successful build does not prove that a guest Linux executable can run.

## Architecture decision: staged, evidence-led

### Stage 0 — Hardware and runtime capability audit

Do not choose a guest architecture yet. Establish from trustworthy device/firmware evidence:

- Host CPU instruction set and endianness.
- Available RAM and Java heap limits.
- MIDP/CLDC versions and optional JSRs (especially HTTP networking and JSR-75 FileConnection).
- Writable storage locations, file-size limits, and practical download limits.
- Whether the Java VM permits the instruction-emulation workload.

Firmware strings alone are not proof of CPU architecture or usable RAM. Record evidence and confidence for every result.

### Stage 1 — Rootfs compatibility check

Use a real, small Linux distribution rootfs only after the guest architecture is known. Verify:

- ELF class, endianness, machine type, and ABI.
- Dynamic loader and libc compatibility.
- Compressed and unpacked size.
- Whether the distribution's programs can be supported by the planned syscall layer.

Alpine is a candidate, not a confirmed compatible guest. Its ARMHF/ARMv7 images must not be used unless the RM-635 host/emulator design can execute that guest ABI.

### Stage 2 — Emulator proof of concept

Build a separate, testable emulator core before integrating it into the MIDlet. Start with a deliberately tiny, documented subset:

- ELF header and program-header parsing.
- Guest register and memory model.
- Instruction execution for the verified guest ISA.
- A small, explicit Linux syscall subset.
- A test program that prints a known result.

Run the same tests on a desktop JVM first. Then measure memory, speed, and compatibility on a Java ME emulator. Only proceed to the phone if the resource budget is realistic.

### Stage 3 — MIDlet integration

Add a Linux Lab module to NEXUS only when the core can execute a real guest test binary. The MIDlet will provide:

- Download progress and integrity checks.
- Storage selection and free-space checks.
- Rootfs installation/verification.
- A small terminal and process output view.
- Clear unsupported/error messages.

Use MIDP HTTP APIs where available. Use JSR-75 FileConnection only if the target firmware exposes it; otherwise, do not claim arbitrary filesystem access. RMS is not a substitute for a multi-megabyte Linux root filesystem.

### Stage 4 — Device validation

Test on the actual RM-635 handset. Record startup time, peak memory, storage use, command results, and failure modes. Do not label the feature “working Linux” until a real guest ELF program runs locally on the handset.

## First engineering gate

The next required evidence is the RM-635 host CPU/ABI and the phone's actual Java ME capabilities. Until those are verified, selecting ARMHF, ARMv7, or another Alpine rootfs would be guesswork.