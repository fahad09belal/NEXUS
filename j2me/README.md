# NEXUS

NEXUS is a Java ME (MIDP 2.0 / CLDC 1.1) application for keypad phones,
including the Nokia 2690 (RM-635).

## Current direction: an in-app Linux-like environment

The Java ME app is the host. The user opens NEXUS, selects **Linux**, enters
the built-in terminal, and exits back to the NEXUS home screen at any time.

The current branch adds **NEXUS MicroShell**, a small command interpreter
implemented in Java ME. It supports a limited set of built-in commands and
runs entirely inside the MIDlet sandbox.

**Important technical distinction:** MicroShell is not yet a Linux kernel,
does not execute ARM ELF binaries, and does not launch native Linux processes.
MIDP/CLDC does not expose the process, memory-mapping, block-device, or syscall
interfaces needed to boot an ordinary Linux kernel. A true Linux-in-Java-ME
goal would require a practical CPU/device emulator plus a Linux machine model;
the Nokia 2690's memory and speed limits may make that infeasible.

## Build

Use the project's Maven configuration and a Java ME SDK/API-compatible
environment. The target is MIDP 2.0 and CLDC 1.1.

```sh
mvn clean package
```

The resulting JAR still needs a matching JAD and device testing. Build success
on a desktop does not prove compatibility with the Nokia 2690 implementation.

## Keypad

- Navigate the home screen with the directional pad.
- Select **Linux** with the center/OK key.
- Type commands using the phone keypad; press center/OK to execute.
- Use `help` to list commands.
- Use `exit` or the `#` key to return to NEXUS.
- Enter letters with multi-tap keypad input; `*` deletes the last character.

## Project areas

- `src/NEXUS.java`: home screen and MIDlet lifecycle.
- `src/LinuxTerminal.java`: Java ME terminal and built-in command interpreter.
- `linux/`: separate experimental Buildroot userspace work for the abandoned
  native-port experiment; it is not loaded by the MIDlet.
- `port/`: historical native hardware research. No phone flashing is required
  for the Java ME app.

No firmware modification, bootloader replacement, or handset flashing is
needed for NEXUS MicroShell.
