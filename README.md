# NEXUS

Retro-modern Java ME launcher shell for Nokia keypad phones, with a separate
Linux host-side firmware-management utility.

## Targets
- Reference phone: Nokia 2690 (128 x 160)
- Java ME baseline: CLDC 1.1 and MIDP 2.0 APIs
- Linux host utility: Python 3 + Tkinter, designed to stay lightweight

## Current scope
NEXUS 1.0 is a launcher interface shell with a selectable app grid, clock, and
information screen. It does not yet discover or launch arbitrary installed
MIDlets; that behavior is firmware/vendor dependent.

The Linux Firmware Manager imports Nokia 2690 RM-635 firmware components,
organizes them into local profiles, and records file sizes and SHA-256
checksums. It does **not** execute or boot the proprietary BB5 firmware. A
separate chipset, CPU, memory, peripheral, and boot-process emulation core is
still required.

## Linux Firmware Manager
See [host/linux/README.md](host/linux/README.md).

Run from the repository root:

```sh
python3 host/linux/nexus_firmware_manager.py
```

It accepts RM-635 `image_s_blue`, `mcusw`, and `ppm_mr` files individually
or from a ZIP archive. Imported profiles are stored under
`~/.local/share/nexus/firmware/`.

## Build the Java ME JAR
Push to `main` or `master`, or run the **NEXUS Java ME build** workflow
manually from the Actions tab. The workflow compiles against the
MicroEmulator CLDC 1.1 / MIDP 2.0 API stubs, then runs ProGuard in Micro Edition
mode to add CLDC StackMap preverification data. Shrinking, optimization, and
obfuscation are disabled.

The workflow uploads a preverified JAR and a matching JAD as the
`NEXUS-build` artifact.

**Important:** A successful CI build confirms compilation, packaging, and the
configured preverification step. It does not prove compatibility with every
Nokia firmware or replace testing on the Nokia 2690.

## Files
- `src/NEXUS.java` - MIDlet lifecycle and adaptive Canvas UI
- `host/linux/nexus_firmware_manager.py` - Linux firmware importer/catalogue
- `host/linux/README.md` - Linux utility setup and usage
- `pom.xml` - reproducible Maven build and build-time tools
- `.github/workflows/build.yml` - cloud build, CLDC preverification, packaging
- `manifest.mf` - reference JAR manifest
- `NEXUS.jad` - local descriptor template

## Local Java ME build
Requires JDK 8 and Maven 3. Run `mvn clean package` to compile and package.
The GitHub Actions workflow additionally performs CLDC preverification.

## License
TBD.
