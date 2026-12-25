# ELF32 inspection

NEXUS currently recognizes ELF32 headers only. The inspector is deliberately
not a loader or emulator.

## Header fields read

- ELF magic and identification bytes.
- ELF class (32-bit) and byte order.
- ELF version.
- Object type.
- Machine identifier (ARM is `EM_ARM = 40`).
- Entry-point address.
- Program-header table offset, entry size and count.

## Important distinctions

- `EM_ARM` identifies the ELF machine family; it does not prove that the
  particular CPU supports every instruction in the file.
- `ET_EXEC` and `ET_DYN` are ELF object types, not proof that the current
  operating environment can execute the image.
- An ELF header can be valid while its segments, relocations, dependencies,
  ABI or system calls are incompatible.

## Current limitations

No program segments are mapped. No relocations are applied. No stack or
process environment is created. No instruction is executed. No system calls
are emulated. No binary is launched.

The inspector is suitable for format identification and early validation
only. Do not use it as a security boundary for untrusted files.
