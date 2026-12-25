# RM-635 Linux kernel bring-up: unresolved hardware facts

The repository's firmware files are Nokia Series 40 firmware components.
They are not a Linux kernel or a generic bootable disk image.

Before producing a handset-bootable kernel, NEXUS still needs reliable
board-level information for:

- Exact RAP3G/RAP3Gv3 variant and ARM core revision (ARM9 is only the current
  working family assumption).
- RAM size, physical base address, memory controller initialization, and
  reserved regions.
- Flash type, geometry, partition layout, and a safe read-only identification
  method.
- Interrupt controller, system timer, clock tree, and watchdog.
- Boot ROM/first-stage loader behavior and a documented kernel handoff.
- UART/debug console pinout and supported baud rate.
- LCD controller, keypad matrix, audio codec, USB, and power management.

## First kernel milestone

A kernel that prints a boot log through a confirmed debug console. Do not
attempt graphics, audio, cellular modem, or persistent writes at this stage.

## Important distinction

The ARM926T selection in the initial Buildroot userspace profile is a
provisional userspace ABI/toolchain choice. It does not establish that the
phone contains that exact core, and it does not configure or build a working
phone kernel. Confirm the core before selecting the final cross-toolchain and
kernel architecture options.

All current NEXUS build scripts operate on host files only. No flashing
procedure is included.
