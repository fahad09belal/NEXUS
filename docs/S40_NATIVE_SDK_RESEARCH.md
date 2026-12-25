# Series 40 native runtime research

## Candidate: S40 Homebrew SDK

Repository: https://github.com/s40homebrew/s40

The SDK describes a Java ME launcher that discovers supported firmware,
loads a packaged ARM native image, and exposes graphics, input, timing,
file and optional audio APIs to C applications. Its app interface includes
`s40_app_main()`, `s40_pump()`, and the public headers under
`include/s40/`.

This is a substantially better architectural match for a native Series 40
application than trying to execute a Linux userspace ELF directly.

## Nokia 2690 compatibility status

The SDK's published device compatibility table currently lists selected
firmware versions for Nokia 6300/RM-217, Nokia 6303 classic/RM-443 and
Nokia C3-00/RM-614, plus limited standalone features on other models.
Nokia 2690 / RM-635 is not listed.

Therefore NEXUS must treat RM-635 as **unsupported / unvalidated** until a
device profile is developed and tested. Do not select a 6300 or 6303 profile
for the 2690 merely because the phones share Series 40 branding or a
related chipset family.

## RM-635 v10.65 firmware scan

The firmware is already tracked at the repository root as
`rm635__10.65.mcusw` (18,859,528 bytes). The binary was retrieved from the
`feature/native-arm9-core` repository revision and scanned as bytes, not
through a UTF-8 text conversion.

The following ASCII fingerprints were found in the image:

| Offset | Embedded string | What it supports |
|---:|---|---|
| `0x735a` | `RAP3G with 235,2 MHz` | RAP3G platform identification and a 235.2 MHz clock string |
| `0x73f6` | `HW : RAPv2` | RAP hardware-family diagnostic |
| `0x7406` | `HW : RAPv3.01` | RAP hardware revision diagnostic |
| `0x7463` | `HW : RAPv3.03` | RAP hardware revision diagnostic |
| `0x54` | `BB5` / `BB5 ALGORITHM` | BB5 firmware/update packaging |
| `0x2d95` | `Tahvo VCore`, `Betty VCore` | Power-management hardware paths |
| `0x84db` | `SDRAM`, `NOR Flash` | Memory configuration/reporting routines |
| `0x48fa7` | `Processor register dump` | CPU exception/debug register reporting |
| `0x49021` | `Storing ARM regs` | ARM register save/debug path |

These are real firmware strings at the listed byte offsets. They strengthen
the evidence for the RAP3G/BB5 target and its reported 235.2 MHz operating
clock. They do **not** establish the exact ARM core revision, a callable
native application ABI, a safe executable RAM region, or a supported
application loader. The strings `CPU Version`, `MCU Version`, `DSP Version`
and `Cannot identify cpu` are diagnostic labels/messages, not proof of an
application interface.

A repeatable read-only string triage tool is provided at
`tools/inspect_rm635_firmware.py`. Run it with:

```sh
python3 tools/inspect_rm635_firmware.py rm635__10.65.mcusw
```

The tool only reads the image and prints matching ASCII strings and offsets.
It does not modify, repackage, or flash firmware.


## RM-635 system-image scan

The companion `rm635__10.65.image_s_blue` image (10,629,344 bytes) was
also scanned as binary data. It contains these useful strings:

- `RM-635` model identifiers, including a phone-profile XML element
  `<Phone Model="RM-635" SettingsVersion="1.1">`.
- Multiple `MicroEdition-Profile: MIDP-2.0` manifest entries.
- MIDlet permission declarations for Java ME APIs such as file access,
  HTTP/HTTPS, sockets, SMS and Bluetooth.
- A `<nativelinks>` configuration section with menu links labelled for
  Java applications such as Java Calc and Java Email.

This is direct evidence that the bundled system image contains a Java ME
MIDP 2.0 application environment and model-specific UI configuration.
The `nativelinks` label is a firmware configuration label; it does not
prove that arbitrary third-party ARM native payloads can be loaded through
that menu. We still need to identify a real loader/ABI and its validation
rules before implementing a device adapter.

## Required RM-635 porting work

1. Identify the exact phone firmware build and board revision.
2. Establish the relevant native/Java calling conventions and safe executable
   memory behavior for this specific firmware.
3. Develop a dedicated RM-635 profile and firmware-service discovery rules.
4. Validate each discovered service and fail closed when a signature or
   relationship is ambiguous.
5. Implement and test display, keypad, event pumping, memory and file adapters.
6. Test a minimal Hello-style native session, including start, exit, relaunch
   and focus-loss cleanup, on the actual handset.

Keep private firmware dumps and device captures out of the public repository.
Do not flash a generated object or experimental binary as firmware.

## NEXUS integration strategy

- Keep `native/src/nexus_core.c` portable and independent of the SDK.
- Add an SDK adapter only after the RM-635 profile and API contracts are
  verified.
- Keep the existing Java ME launcher as the installable entry point during
  development.
- Build a separate native payload and package it using the SDK's supported
  JAR/JAD mechanism once RM-635 is supported.
- Do not advertise the current ARM object/archive as a phone-installable app.

## References

- S40 Homebrew SDK: https://github.com/s40homebrew/s40
- Device compatibility: https://github.com/s40homebrew/s40/blob/main/homebrew/docs/devices.md
- Writing an application: https://github.com/s40homebrew/s40/blob/main/homebrew/docs/applications.md
- SDK architecture: https://github.com/s40homebrew/s40/blob/main/homebrew/docs/architecture.md
