# NEXUS Linux

**NEXUS is now a native Linux port project for the Nokia 2690 (RM-635).**
The goal is to boot Linux on the handset's own hardware. It is not a Java ME
launcher and not a PC-based phone emulator.

## Project status

The repository currently contains Nokia RM-635 Series 40 firmware components
and a lightweight Linux-hosted firmware manager. It does **not** yet contain
a Linux kernel port or a bootable Linux image.

Read [the native port plan](port/README.md) for the hardware facts, unknowns,
and staged bring-up plan.

## Linux host utility

The firmware manager is a development utility used to catalogue the existing
firmware files. It is not the operating system that will run on the phone.

```sh
sudo apt install python3 python3-tk
python3 host/linux/nexus_firmware_manager.py
```

The manager imports RM-635 files and stores profiles under
`~/.local/share/nexus/firmware/`.

## Legacy Java ME launcher

The old Java ME launcher source remains in `src/NEXUS.java` for historical
reference only. It is no longer the project's product direction.

## Hardware/boot limitation

ARM9 identification is a useful starting point, but a native Linux boot also
requires the exact CPU core and board-level support for memory, interrupts,
timers, storage, display, and the boot handoff. The existing Nokia firmware
files are not themselves a Linux kernel or root filesystem.

No tool in this repository currently flashes the handset. Keep all early
development non-destructive until a verified recovery path is available.


## Native Linux userspace work

NEXUS now includes an experimental Buildroot/BusyBox minimal initramfs project under [`linux/`](linux/README.md). This builds a userspace archive only; it is not a bootable Nokia image. See the hardware gaps before attempting kernel bring-up.
