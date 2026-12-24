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
Push to `main` or `master`, or run the **NEXUS Java ME build** workflow manually from the Actions tab. The workflow compiles against the MicroEmulator CLDC 1.1 / MIDP 2.0 API stubs and uploads a JAR and matching JAD as the `NEXUS-build` artifact.

**Important:** This initial CI pipeline verifies compilation and packaging only. It does not yet run a CLDC preverification step or test on a Nokia handset. Treat the generated JAR as a build-check artifact until preverification and real-device testing are added.

## Files
- `src/NEXUS.java` - MIDlet lifecycle and adaptive Canvas UI
- `pom.xml` - reproducible Maven build
- `.github/workflows/build.yml` - cloud build workflow
- `manifest.mf` - reference JAR manifest
- `NEXUS.jad` - local descriptor template

## Local build
Requires JDK 8 and Maven 3. Run `mvn clean package`. The JAR is written to `target/nexus-1.0.0.jar`.

## License
TBD.
