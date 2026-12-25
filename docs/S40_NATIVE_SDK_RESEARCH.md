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


## Firmware already present in NEXUS

The repository tree contains the user's RM-635 v10.65 firmware files at its
root (no extra upload is needed):

| File | Repository size | Git blob |
|---|---:|---|
| `rm635__10.65.mcusw` | 18,859,528 bytes | `83f7caec67371db608eef24b03021e28199efc59` |
| `rm635__10.65.image_s_blue` | 10,629,344 bytes | `f78ed1ada718eb919ffd5d84c6677f443939df41` |
| `rm635__10.65.ppm_mr` | 3,349,037 bytes | `f02d7b5d11c279505033e233dcaf72fd907184a0` |
| `Nokia 2690 RM-635 flashfile9.blogspot.com.zip` | 22,893,665 bytes | `b779a5cd47ec7e7be731fe7c0b88d37981890240` |

The MCU dump strings previously examined by the user include the diagnostic
labels `CPU Version`, `MCU Version`, `DSP Version`, and the message
`Cannot identify cpu`. These are diagnostic strings, not by themselves a
processor identification or native application ABI. The user also reported
a hardware-side ARM9 identification; preserve ARM9 as the working target
assumption, while keeping exact core/revision and firmware execution details
to be validated.

Important: GitHub's normal text-file retrieval is not a reliable way to
analyze these large binary firmware images. Do not treat a text/UTF-8 fetch
or a partial base64 response as a complete binary inspection. The firmware
is present in the repository, so do not ask the user to upload it again.
