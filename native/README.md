# NEXUS portable native core

This directory starts the native C implementation of NEXUS independently of
the existing Java ME shell.

## Current deliverable

- Portable C99 launcher state machine.
- No Java VM dependency in the core.
- Host-side regression test.
- ARM9TDMI-targeted freestanding object and static-library build.

## Build and test on a desktop

```sh
make -C native host-test
```

## Cross-compile the core

Install an ARM Embedded GCC toolchain, then run:

```sh
make -C native arm-core
```

Outputs are `native/build/nexus_core.arm.o` and
`native/build/libnexus_core_arm9.a`.

## Important execution boundary

The ARM archive is compiled machine code, not an installable Nokia 2690
application. It has no device startup code, linker memory map, firmware
entry point, display/keypad drivers, or Series 40 native application ABI.
The ARM9TDMI compiler target is an initial compatibility baseline and must
be checked against the exact CPU core/instruction set before deployment.

The next porting work is to identify a legitimate target-side loader/runtime
and documented platform interfaces. Do not flash this object or treat it as
a firmware image.
