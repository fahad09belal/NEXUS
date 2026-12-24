# NEXUS

Retro-modern Java ME launcher shell for Nokia keypad phones.

## Target
- Reference phone: Nokia 2690 (128 x 160)
- Compatibility baseline: CLDC 1.1 and MIDP 2.0 APIs
- Adaptive layout based on Canvas.getWidth() and getHeight()
- D-pad, center/select, common Nokia softkeys, numeric shortcuts

## Current scope
NEXUS 1.0 is a launcher interface shell with a selectable app grid, clock, and information screen. It does not yet discover or launch arbitrary installed MIDlets; that behavior is firmware/vendor dependent.

## Build on GitHub
Push to `main` or `master`, or run the **NEXUS Java ME build** workflow manually from the Actions tab. The workflow compiles against the MicroEmulator CLDC 1.1 / MIDP 2.0 API stubs, then runs ProGuard in Micro Edition mode to add CLDC StackMap preverification data. Shrinking, optimization, and obfuscation are disabled.

The workflow uploads a preverified JAR and a matching JAD as the `NEXUS-build` artifact.

**Important:** A successful CI build confirms compilation, packaging, and the configured preverification step. It does not prove compatibility with every Nokia firmware or replace testing on the Nokia 2690.

## Files
- `src/NEXUS.java` - MIDlet lifecycle and adaptive Canvas UI
- `pom.xml` - reproducible Maven build and build-time tools
- `.github/workflows/build.yml` - cloud build, CLDC preverification, and packaging
- `manifest.mf` - reference JAR manifest
- `NEXUS.jad` - local descriptor template

## Local build
Requires JDK 8 and Maven 3. Run `mvn clean package` to compile and package. The GitHub Actions workflow additionally performs CLDC preverification before publishing the install candidate.

## License
TBD.


## Linux emulation direction

NEXUS is being developed toward **local Linux user-space emulation** on the Nokia 2690. This is a separate engineering goal from the current launcher UI. A Linux root filesystem alone is not enough: local execution also requires a compatible CPU emulator and Linux system-call/ABI layer.

The implementation is being gated on verified RM-635 CPU, Java ME, memory, and storage capabilities. Alpine Linux is a candidate root filesystem, not yet a confirmed compatible guest. See [the Linux emulator engineering roadmap](docs/linux-emulator-roadmap.md). No Linux execution is claimed until a real guest ELF program runs locally on the handset.
