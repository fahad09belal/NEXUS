# NEXUS Java ME Linux app prototype

This directory describes the **in-app** NEXUS experiment. It is separate from
the native RM-635 Linux port in `linux/` and `port/`.

## What this milestone does

- Adds a **Linux** tile to the NEXUS MIDlet home screen.
- Opens a full-screen, keypad-operated terminal Canvas.
- Supports multi-tap text entry, `*` backspace, `RUN` (left softkey / fire),
  `EXIT` (right softkey), and up/down history scrolling.
- Implements a small set of built-in demonstration commands: `help`,
  `uname`, `pwd`, `ls`, `whoami`, `free`, `date`, `clear`,
  `cat /etc/os-release`, `echo TEXT`, and `exit`.

## Critical limitation

**This is not yet Linux running inside the phone.** The terminal commands are
implemented in Java ME. It does not boot the Buildroot kernel, mount the
Buildroot root filesystem, execute ARM ELF files, provide Linux syscalls, or
run native Linux processes. It is an app-shell milestone only.

A real Linux-in-J2ME implementation needs an ARM CPU emulator plus a Linux
userspace compatibility layer (at minimum ELF loading, ARM instruction
execution, memory mapping, exceptions, and Linux syscall translation). The
RM-635's memory and CPU budget may make full Linux impractical. The native
kernel port is a different project and requires verified board support.

## Build

The root Maven project is configured for MIDP 2.0 / CLDC 1.1 APIs. Build with
the repository's documented Java ME toolchain:

```sh
mvn -B clean package
```

A desktop Java build is not proof of CLDC bytecode compatibility. Before
installing on a Nokia 2690, verify the resulting class files with a CLDC
preverifier / bytecode post-processor and test the JAR on a MIDP 2.0 device or
accurate emulator. Do not overwrite the handset firmware.

## Keypad

- Numeric keys: multi-tap text entry (T9-style).
- `0`: space.
- `1`: punctuation including slash and hyphen.
- `*`: delete one character.
- Left softkey / center: run command.
- Right softkey: return to NEXUS.
- Up/down: scroll terminal output.
- `exit`: return to NEXUS.

## Next engineering milestones

1. Get reproducible MIDP/CLDC compilation and preverifier output in CI.
2. Add a bounded virtual filesystem and shell parser (still not Linux).
3. Implement and test an ARMv5 instruction interpreter in isolation.
4. Add ELF32 loader, guest memory model, and a deliberately small syscall ABI.
5. Benchmark memory and execution speed on the actual RM-635.
6. Only then attempt to boot a tiny ARM Linux userspace under emulation.

Each milestone must be labelled accurately; a simulated command must never be
presented as a Linux kernel or a working native binary.
