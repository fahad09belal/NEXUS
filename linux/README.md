# NEXUS Linux — minimal userspace milestone

NEXUS targets **native Linux on Nokia 2690 (RM-635)**. This directory starts
with a tiny BusyBox/musl root filesystem built by Buildroot. It is not a
launcher and does not run Linux inside the old Java ME MIDlet.

## Why reuse Linux?

A Linux distribution is split into a kernel and a userspace. We can reuse
BusyBox, musl, and Buildroot for userspace instead of writing an operating
system. We still need a kernel and board support that match the phone.

## Current deliverable

- `buildroot-external/`: Buildroot external tree and experimental ARM9 profile.
- `rootfs_overlay/`: minimal initramfs startup files.
- `scripts/build-rootfs.sh`: builds a compressed initramfs using a local
  Buildroot checkout.
- `scripts/check-rootfs.sh`: checks the resulting archive without flashing.
- `docs/hardware-gaps.md`: known unknowns before a real handset boot.

## Build the userspace

Install host prerequisites (Debian/Ubuntu example):

```sh
sudo apt install build-essential git make gcc g++ bc bison flex   file wget cpio unzip rsync python3
```

Get Buildroot separately (the build script does not download or execute
untrusted firmware):

```sh
git clone https://github.com/buildroot/buildroot.git ../buildroot
```

Then:

```sh
sh linux/scripts/build-rootfs.sh ../buildroot
```

Output: `output/images/rootfs.cpio.gz` inside the Buildroot checkout.

The initial profile selects ARM926T / ARMv5TE as a **provisional toolchain
target only**. Nokia's exact CPU core and board integration are not yet
verified. Do not treat this as a final RM-635 kernel configuration. The
generated userspace archive is not independently bootable.

## Size target

The goal is a very small initramfs (roughly 5–10 MB if package selection and
compression permit). Actual size depends on the BusyBox configuration,
toolchain, compression, and included applets. The Linux kernel, firmware,
and any device-specific drivers are separate and add to total storage needs.

## Safety

These scripts only build and inspect files on the development computer. They
do not flash, unlock, erase, or write to the Nokia handset.
