# Testing

## Desktop parser tests

The parser is intentionally plain Java and has no MIDP dependency. Compile
the parser and its test harness with a desktop JDK:

```sh
mkdir -p build/test-classes
javac -d build/test-classes src/Elf32Inspector.java tests/Elf32InspectorTest.java
java -cp build/test-classes Elf32InspectorTest
```

## Device validation

1. Build the MIDlet with the repository workflow.
2. Install the generated JAR/JAD using a method supported by the handset.
3. Confirm startup, lock screen, clock, keypad movement, module notice and
   clean exit.
4. Record exact firmware version and any device-specific behavior.
5. Do not test native execution until a legitimate backend and recovery plan
   exist.

A desktop parser test does not prove MIDlet compatibility or native execution.
