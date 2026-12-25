# NEXUS

NEXUS is a Nokia 2690-focused Java ME launcher shell and the foundation for
a future target-native port/runtime investigation.

## Target device

- Device: Nokia 2690
- Platform: Series 40
- Java baseline: CLDC 1.1 / MIDP 2.0
- Reference display: 128 x 160
- CPU target: ARM9 (reported by the project's hardware investigation)
- Firmware family: BB5 / RAPGSM (reported)

CPU, memory and firmware figures are recorded as project target assumptions;
they must be verified against the exact board revision and firmware before a
native backend depends on them.

## What is implemented

- Java ME MIDlet lifecycle and Canvas UI.
- Lock screen, clock/date, six-tile launcher, keypad/D-pad navigation and
  Nokia softkey handling.
- Central Nokia 2690 target profile.
- ELF32 identification and header inspection, including ARM machine detection.
- Runtime capability reporting that explicitly distinguishes inspection
  from execution.
- Desktop regression tests for ELF header parsing.
- GitHub Actions build and CLDC preverification workflow.

## What is not implemented yet

- Native ARM instruction execution.
- ELF segment mapping, relocation, process setup or binary launching.
- Linux syscall/API compatibility.
- JNI or arbitrary native-library loading from the MIDP application.
- Discovery and launch of arbitrary installed MIDlets.

**An ARM ELF header is not proof that a file can run on Series 40.** A Linux
ARM executable expects a Linux userspace ABI; the Java ME environment does
not provide that ABI. NEXUS needs a real, firmware-supported native backend
or a separately engineered runtime before it can execute native binaries.

## Build

The GitHub Actions workflow compiles the MIDlet against CLDC 1.1 / MIDP 2.0
API stubs, runs the parser regression tests, and performs the configured
CLDC preverification/package step.

Push to `main` or `master`, or run the workflow manually from Actions.
The workflow publishes a `NEXUS-build` artifact containing the preverified
JAR and matching JAD descriptor.

A successful CI build confirms compilation, parser tests, packaging and the
configured preverification step. It does not prove compatibility with every
Nokia firmware or demonstrate native code execution.

## Desktop parser tests

```sh
mkdir -p build/test-classes
javac -d build/test-classes src/Elf32Inspector.java tests/Elf32InspectorTest.java
java -cp build/test-classes Elf32InspectorTest
```

## Project layout

- `src/NEXUS.java` — MIDlet and launcher UI
- `src/NexusTarget.java` — target profile constants
- `src/NexusRuntime.java` — runtime capability boundary
- `src/Elf32Inspector.java` — ELF32 header inspector (not a loader)
- `tests/Elf32InspectorTest.java` — parser regression harness
- `docs/ARCHITECTURE.md` — system architecture and current status
- `docs/ARM9_PORTING.md` — target-native porting requirements
- `docs/RM635_FIRMWARE_ANALYSIS.md` — byte-level findings from the committed RM-635 v10.65 firmware
- `docs/ELF32.md` — ELF inspection scope and limitations
- `docs/TESTING.md` — desktop and device testing guide
- `pom.xml` — Maven build configuration
- `.github/workflows/build.yml` — build and artifact workflow

## License

TBD.
