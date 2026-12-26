# NEXUS ARM Linux runtime status

This branch adds starter implementations for all five requested areas. It is not a complete ARM emulator, Linux kernel, or bootable Linux distribution.

## 1. ARM emulator
Guest RAM and an ARM-state interpreter prototype are present. The interpreter currently supports a limited data-processing subset, immediate-offset single transfers, conditional execution, and branches. Unsupported encodings trap. Missing: complete ARMv5TE/ARM926 instruction set, Thumb, multiply, halfword/signed transfers, block transfers, PSR, CP15, MMU, exceptions, interrupts, and timers.

## 2. Linux filesystem
An in-memory guest filesystem supports basic directories, file insertion/read, existence, and listing. Missing: file descriptors, permissions, links, mounts, persistence, procfs/sysfs/devfs behavior, rename/unlink, and POSIX error semantics.

## 3. Linux syscalls
An ARM EABI dispatch skeleton implements exit and stdout/stderr write. Other calls are explicitly unsupported. Missing: read/open/file descriptor tables, mmap/brk allocator, process model, signals, ioctl, poll, sockets, time, uname, and broad errno compatibility.

## 4. ARM Linux userspace
The existing Buildroot profile builds a provisional ARM BusyBox initramfs intended for a native Linux kernel. It is not directly executable by this Java interpreter. A static ELF ABI/runtime strategy, process startup stack, auxv, and dynamic linker/library support are still required.

## 5. Terminal and launcher
The existing MIDlet is a visual shell only and is not yet wired to a guest. Missing: terminal screen, keyboard input queue, execution scheduler, output polling, exit action, memory budgeting, and on-device integration tests.

## Device constraint
A Java ME MIDlet runs inside Series 40's Java VM. It cannot take over the handset, load a Linux kernel, access arbitrary physical memory, or bypass Nokia firmware. This project can attempt a constrained userspace emulator in the MIDlet sandbox, not a native kernel boot through Java ME. Existing RM-635 firmware files are not a Linux kernel.

## Validation
Compile against CLDC 1.1/MIDP 2.0, add tests for every implemented instruction and syscall, and benchmark on the actual handset. Do not flash anything.
