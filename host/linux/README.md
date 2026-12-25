# NEXUS Linux Firmware Manager

A lightweight Linux desktop utility for importing and cataloguing Nokia 2690
(RM-635) firmware components. It uses Python's standard library and Tkinter;
there are no pip dependencies.

## Requirements

- Linux
- Python 3
- Tkinter (often packaged separately as `python3-tk`)

On Debian/Ubuntu-based systems, if Tkinter is missing:

```sh
sudo apt install python3-tk
```

## Run

From the repository root:

```sh
python3 host/linux/nexus_firmware_manager.py
```

Choose the three RM-635 components individually, or choose a ZIP containing
them. Recognized names are:

- `rm635__VERSION.image_s_blue`
- `rm635__VERSION.mcusw`
- `rm635__VERSION.ppm_mr`

Imported files are copied to:

```
~/.local/share/nexus/firmware/
```

Each profile receives a `profile.json` containing component sizes and SHA-256
checksums. Profiles can be incomplete while files are being added.

## Important limitation

This is the first Linux host-side firmware-management milestone, **not a Nokia
2690 emulator**. It does not execute, flash, or boot BB5 firmware. A separate
CPU/chipset, memory, peripheral, and boot-process emulation core is required
before the firmware can run. The existing Java ME JAR remains a separate
launcher/UI project.
