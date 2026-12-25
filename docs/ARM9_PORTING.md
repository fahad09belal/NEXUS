# ARM9 native porting plan

## Target assumptions

The project target is the Nokia 2690 / Series 40 handset. The project currently
records ARM9 at 235 MHz, BB5/RAPGSM, 32 MB DRAM and 64 MB NOR as reported
hardware-investigation values. These are target assumptions, not values
independently verified by this repository.

## Required evidence before native execution work

- Exact handset board revision and firmware build identifier.
- CPU core and instruction-set details (ARM/Thumb revisions and supported
  instructions), verified from reliable hardware/firmware documentation.
- Memory map, reserved regions, alignment and cache behavior.
- The native application ABI actually accepted by the firmware.
- A documented entry mechanism and lifecycle.
- Available system services, file access, display, keypad and audio interfaces.
- A safe recovery/rollback path for development builds.

## Runtime choices to investigate

1. **Native Series 40 application port** — compile a portable NEXUS core for
   an officially supported native toolchain/SDK, if one exists for this exact
   firmware family.
2. **Firmware-integrated component** — only where a legitimate, documented
   development interface exists and the device owner can restore firmware.
3. **Interpreted/virtual CPU runtime** — a separate emulator project with a
   carefully defined instruction subset and guest ABI. This is not native
   execution and must be described as emulation.

A MIDP MIDlet cannot acquire native execution simply by declaring a Java
native method. Standard Java ME CLDC/MIDP does not define JNI or a general
native-library loading API.

## Linux compatibility distinction

A Linux ARM executable is not equivalent to an ARM native application.
Linux userspace programs expect Linux process setup and syscalls. A Series 40
firmware environment does not become Linux-compatible because the CPU is
ARM9. To run Linux userspace binaries, a Linux-compatible kernel/ABI or a
substantial compatibility runtime would be required.

## Milestones

- [x] Preserve the existing MIDP shell.
- [x] Add ELF32 identification/header inspection.
- [x] Record the target profile and runtime capability boundary.
- [ ] Confirm exact hardware and firmware ABI from primary documentation.
- [ ] Select a supported native toolchain/runtime strategy.
- [ ] Implement a minimal non-destructive native backend proof of concept.
- [ ] Add platform services behind narrow interfaces.
- [ ] Validate on the actual Nokia 2690 hardware.
- [ ] Publish signed/reproducible build artifacts and recovery instructions.

No milestone involving native execution should be marked complete until a
real target-side test demonstrates it.
