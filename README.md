# NEXUS

**NEXUS is a Java ME application for the Nokia 2690 (RM-635).** Its current
goal is to provide a small Linux-like command environment inside a MIDlet:
open NEXUS, select Linux, use the terminal, and exit back to the phone menu.

## Current implementation

The `feature/j2me-linux-shell` branch adds NEXUS MicroShell, a Java ME command
interpreter running inside the MIDP/CLDC sandbox. It provides a terminal UI
and basic built-in commands.

This is **not yet a real Linux kernel**: it cannot execute ARM ELF binaries or
launch native Linux processes. A full Linux environment inside a MIDlet would
require a CPU and device emulator, and may exceed the Nokia 2690's resource
limits. See [the Java ME architecture and status](j2me/README.md).

## Build

```sh
mvn clean package
```

Build with a Java ME SDK/API-compatible toolchain for MIDP 2.0 and CLDC 1.1.
Test the generated JAR/JAD on a compatible emulator before installing it on
the phone.

## Repository areas

- `src/`: Java ME MIDlet and NEXUS MicroShell.
- `j2me/`: architecture, build, and device-testing notes.
- `linux/`: experimental Buildroot userspace from the earlier native-port
  experiment; it is not part of the MIDlet runtime.
- `port/`: historical native RM-635 research.
- `host/`: desktop firmware-management utilities.
- RM-635 firmware files: retained as reference material; NEXUS MicroShell does
  not flash or modify them.

No firmware flashing or bootloader replacement is required for the Java ME
application.
