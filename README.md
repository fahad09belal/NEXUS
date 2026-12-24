# NEXUS

Retro-modern Java ME launcher shell for Nokia keypad phones.

## Target
- Reference phone: Nokia 2690 (128 x 160)
- Compatibility baseline: CLDC 1.1 and MIDP 2.0 APIs
- Adaptive layout based on Canvas.getWidth() and getHeight()
- D-pad, center/select, common Nokia softkeys, numeric shortcuts

## Current scope
NEXUS 1.0 is a launcher interface shell with a selectable app grid, clock, and information screen. It does not yet discover or launch arbitrary installed MIDlets; that behavior is firmware/vendor dependent.

## Files
- src/NEXUS.java - MIDlet lifecycle and adaptive Canvas UI
- manifest.mf - JAR manifest
- NEXUS.jad - JAD descriptor template

## Build
Compile against a Java ME SDK or Wireless Toolkit providing CLDC 1.1 and MIDP 2.0 APIs. Package the compiled classes into NEXUS.jar using manifest.mf. Then replace MIDlet-Jar-Size in NEXUS.jad with the actual JAR size in bytes.

Test on a 128 x 160 emulator and the Nokia 2690. Softkey key codes may vary by model and should be verified on hardware.
