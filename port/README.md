# NEXUS Linux — Nokia 2690 native port

**Project identity:** a native Linux port for the Nokia 2690 (RM-635), intended
to boot on the phone's own hardware. NEXUS is no longer being developed as a
Java ME launcher or as a PC emulator.

## What is in the repository today

The root directory contains Nokia Series 40 firmware components for RM-635:

- `rm635__10.65.mcusw` — MCU firmware component
- `rm635__10.65.ppm_mr` — language/resource component
- `rm635__10.65.image_s_blue` — content/filesystem image component
- `Nokia 2690 RM-635 flashfile9.blogspot.com.zip` — firmware archive

These are **not a Linux kernel, Linux root filesystem, or a ready-to-boot Linux
image**. They are useful reference material for identifying the existing
platform and its firmware layout. Do not rename them to `.img` or treat them
as a Linux disk image.

## Hardware facts and unknowns

The RM-635 is documented as Nokia 2690 and ships with Series 40 5th Edition
Feature Pack 1. Public service/repair material identifies the platform as
RAP2G / RAP3G-family (including RAP3Gv3 reports). The user's ARM9 observation
is retained as the working CPU-family target, but the exact ARM core revision,
clocking, memory map, interrupt controller, timers, display controller, NAND/
NOR layout, and boot handoff have not yet been established from authoritative
board documentation.

A CPU family alone is not enough to boot Linux. Linux needs a board port:
early boot code, RAM initialization assumptions, interrupt/timer support,
serial or another debug console, storage access, display/input drivers, and a
known method to hand control from the existing boot chain to the kernel.

## Porting plan

1. **Platform identification:** establish exact SoC/CPU core, RAM and flash
   geometry, board revision, and boot interfaces from reliable documentation
   and non-destructive inspection.
2. **Kernel baseline:** select an ARM kernel version that still supports the
   confirmed core and add a dedicated RM-635 machine/platform description.
3. **First boot:** bring up only the CPU, RAM, timer, interrupts, and a debug
   console. The first success criterion is a kernel boot log, not a graphical
   desktop.
4. **Storage and root filesystem:** bring up the supported storage controller
   and boot a tiny initramfs before attempting persistent storage.
5. **Phone hardware:** add display, keypad, audio, USB, SD, and power-management
   support incrementally.
6. **NEXUS userspace:** add a lightweight Linux userspace after the kernel can
   reliably boot.

## Safety and recovery boundary

The current project tools only inspect and catalogue files. They do not flash
the phone, change boot configuration, or write to device storage. Keep that
boundary until a verified recovery path and a tested board-specific boot
method exist; an incorrect image can permanently disable a handset.

## Current milestone

The repository has a Linux-hosted firmware manager at
`host/linux/nexus_firmware_manager.py`. It imports the existing RM-635 files
and records checksums. This is a development utility, not the target operating
system and not yet a bootable port.
