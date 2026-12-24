# NEXUS Vision

An Android 15-inspired Java ME launcher shell for classic Nokia keypad phones.

## Target platform
- Reference device: Nokia 2690 (RM-635), 128 × 160 display
- Runtime: CLDC 1.1 / MIDP 2.0
- Input: D-pad, center/select, Nokia softkeys, numeric shortcuts
- Package: Java ME MIDlet (JAR + JAD), not an Android APK

## Vision skin update
- Material You-inspired rounded surfaces and purple tonal palette
- Dark and light appearance modes
- Theme preference saved with Java ME RMS
- Clock/date, lock screen, compact app grid and keypad navigation
- Layout adapts to the actual Canvas dimensions

## Honest feature status
The current build is a launcher shell. Settings and theme persistence work locally. Phone, Messages, Contacts, Gallery, Music, Tools and Calendar are visible launcher entries, but their device-service integrations are not implemented yet. They display an unavailable notice rather than invented contacts, messages, photos or media.

Java ME service access is device- and firmware-dependent. File browsing may require JSR-75 FileConnection; contacts/calendar may require JSR-75 PIM; SMS access is not universally exposed to MIDlets. These must be detected and permission-tested on the target phone before being advertised as functional.

## Build
The GitHub Actions workflow compiles against MicroEmulator CLDC 1.1 / MIDP 2.0 API stubs, then performs CLDC preverification and uploads a JAR/JAD artifact.

A successful CI build proves compilation, packaging and the configured preverification step only. It does not prove compatibility with every Nokia firmware; final validation must be performed on a Nokia 2690 or a suitable emulator.

## Project files
- `src/NEXUS.java` — MIDlet lifecycle, Canvas UI, launcher navigation and settings
- `pom.xml` — Maven build configuration
- `.github/workflows/build.yml` — build and preverification workflow
- `manifest.mf`, `NEXUS.jad` — Java ME metadata templates

## Important
NEXUS is intentionally a Java ME application. The Android 15 reference applies to its visual design only; this project is not being converted into a native Android application.
