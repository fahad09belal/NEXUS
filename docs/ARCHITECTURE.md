# NEXUS architecture

## Product definition

NEXUS is intended to be a native target port/application for the Nokia 2690,
not a replacement desktop operating system and not a claim that the handset
becomes a general-purpose Linux PC. The current deliverable is a Java ME
launcher shell plus portable binary-inspection groundwork.

## Layers

1. **Presentation** — `src/NEXUS.java`: MIDP Canvas UI, keypad navigation,
   clock, lock screen and module status.
2. **Target profile** — `src/NexusTarget.java`: central device/platform
   constants. CPU and memory figures are marked reported until confirmed
   against a board revision and firmware.
3. **Binary inspection** — `src/Elf32Inspector.java`: validates ELF32
   identification and header metadata. Inspection is not loading.
4. **Runtime capability boundary** — `src/NexusRuntime.java`: reports
   honestly that this MIDlet cannot execute arbitrary native code.
5. **Future native backend** — not implemented. It must be built for the
   actual firmware execution environment and its ABI.

## Why an ELF file is not enough

An ELF file describes machine code and segments, but execution also requires
an execution environment: memory mapping, relocation, stack setup, entry
transfer, system-call services, and a compatible ABI. A Linux ELF normally
expects Linux process and syscall semantics. Series 40 Java ME does not
provide a Linux kernel ABI or a public MIDP API for jumping into arbitrary
ARM instructions.

Therefore NEXUS must not label an ELF file "runnable" merely because its
header says ARM. The present code only identifies format and architecture.
A future backend must be based on documented firmware/native interfaces or
a separately engineered runtime/compatibility layer.

## Current status

- MIDP-2.0 / CLDC-1.1 shell: present.
- ELF32 header inspection: present.
- Nokia target profile: present (reported hardware values).
- Native ELF loading/execution: not implemented.
- Linux syscall compatibility: not implemented.
- Arbitrary installed MIDlet discovery/launch: not implemented.

## Design rules

- Keep core parsing independent of MIDP so it can be tested on a desktop JDK.
- Do not use APIs unavailable in CLDC 1.1 from the handset code.
- Reject malformed/truncated binary metadata before any later processing.
- Never execute an image based only on its filename or ELF machine field.
- Treat firmware-specific native interfaces as a separate, opt-in backend.
