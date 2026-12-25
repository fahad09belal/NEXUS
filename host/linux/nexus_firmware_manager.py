#!/usr/bin/env python3
"""Lightweight Nokia RM-635 firmware profile manager for Linux.

This tool imports and catalogues firmware files. It does NOT emulate or boot
Nokia BB5 hardware/firmware.
"""
from __future__ import annotations

import hashlib
import json
import os
import re
import shutil
import sys
import zipfile
from pathlib import Path
import tkinter as tk
from tkinter import filedialog, messagebox, ttk

APP_DIR = Path.home() / ".local" / "share" / "nexus" / "firmware"
MAX_FILE_SIZE = 128 * 1024 * 1024
PATTERN = re.compile(r"^rm635__([0-9]+(?:\.[0-9]+)*)\.(image_s_blue|mcusw|ppm_mr)$", re.I)
KINDS = ("image_s_blue", "mcusw", "ppm_mr")


def identify(name: str):
    match = PATTERN.match(Path(name).name)
    return (match.group(1), match.group(2).lower()) if match else (None, None)


def digest(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def safe_copy(source: Path, version: str, kind: str) -> Path:
    size = source.stat().st_size
    if size <= 0 or size > MAX_FILE_SIZE:
        raise ValueError(f"Unexpected file size for {source.name}: {size} bytes")
    folder = APP_DIR / f"RM-635-{version}"
    folder.mkdir(parents=True, exist_ok=True)
    target = folder / f"rm635__{version}.{kind}"
    shutil.copy2(source, target)
    return target


def import_paths(paths):
    imported = []
    for selected in paths:
        source = Path(selected)
        if source.suffix.lower() == ".zip":
            with zipfile.ZipFile(source) as archive:
                found = {}
                for info in archive.infolist():
                    version, kind = identify(info.filename)
                    if not version or info.is_dir():
                        continue
                    # Ignore symlinks and oversized archive members.
                    mode = (info.external_attr >> 16) & 0o170000
                    if mode == 0o120000 or info.file_size <= 0 or info.file_size > MAX_FILE_SIZE:
                        continue
                    key = (version, kind)
                    if key in found:
                        raise ValueError(f"ZIP contains duplicate {kind} for version {version}")
                    found[key] = info
                for (version, kind), info in found.items():
                    folder = APP_DIR / f"RM-635-{version}"
                    folder.mkdir(parents=True, exist_ok=True)
                    target = folder / f"rm635__{version}.{kind}"
                    with archive.open(info) as src, target.open("wb") as dst:
                        shutil.copyfileobj(src, dst, 1024 * 1024)
                    imported.append(target)
        else:
            version, kind = identify(source.name)
            if not version:
                raise ValueError(
                    f"Unrecognized filename: {source.name}\n"
                    "Expected rm635__VERSION.image_s_blue, .mcusw, or .ppm_mr"
                )
            imported.append(safe_copy(source, version, kind))
    refresh_manifests()
    return imported


def refresh_manifests():
    APP_DIR.mkdir(parents=True, exist_ok=True)
    for folder in APP_DIR.glob("RM-635-*"):
        if not folder.is_dir():
            continue
        files = {}
        for kind in KINDS:
            matches = list(folder.glob(f"*.{kind}"))
            if matches:
                path = matches[0]
                files[kind] = {
                    "filename": path.name,
                    "size_bytes": path.stat().st_size,
                    "sha256": digest(path),
                }
        manifest = {
            "device": "Nokia 2690",
            "product_code": "RM-635",
            "firmware_version": folder.name.removeprefix("RM-635-"),
            "components": files,
            "complete": all(k in files for k in KINDS),
            "note": "Imported files are catalogued only; this is not a bootable emulator image.",
        }
        (folder / "profile.json").write_text(
            json.dumps(manifest, indent=2) + "\n", encoding="utf-8"
        )


class FirmwareManager(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title("NEXUS — Nokia RM-635 Firmware Manager")
        self.geometry("760x470")
        self.minsize(600, 360)
        self.configure(padx=14, pady=14)
        ttk.Label(self, text="NEXUS Firmware Manager", font=("TkDefaultFont", 16, "bold")).pack(anchor="w")
        ttk.Label(
            self,
            text="Linux edition • Nokia 2690 (RM-635) • Local firmware storage",
        ).pack(anchor="w", pady=(2, 12))
        bar = ttk.Frame(self)
        bar.pack(fill="x", pady=(0, 10))
        ttk.Button(bar, text="Import firmware files / ZIP…", command=self.import_files).pack(side="left")
        ttk.Button(bar, text="Open firmware folder", command=self.open_folder).pack(side="left", padx=8)
        ttk.Button(bar, text="Refresh", command=self.refresh).pack(side="left")
        self.tree = ttk.Treeview(self, columns=("version", "components", "status"), show="headings")
        self.tree.heading("version", text="Firmware")
        self.tree.heading("components", text="Components")
        self.tree.heading("status", text="Profile status")
        self.tree.column("version", width=150)
        self.tree.column("components", width=250)
        self.tree.column("status", width=180)
        self.tree.pack(fill="both", expand=True)
        self.note = ttk.Label(
            self,
            text="Import only firmware you are authorized to use. A complete profile needs IMAGE, MCU, and PPM.",
            wraplength=720,
        )
        self.note.pack(anchor="w", pady=(10, 0))
        self.refresh()

    def refresh(self):
        for item in self.tree.get_children():
            self.tree.delete(item)
        APP_DIR.mkdir(parents=True, exist_ok=True)
        for folder in sorted(APP_DIR.glob("RM-635-*")):
            if not folder.is_dir():
                continue
            present = [k for k in KINDS if list(folder.glob(f"*.{k}"))]
            labels = {"image_s_blue": "IMAGE", "mcusw": "MCU", "ppm_mr": "PPM"}
            names = ", ".join(labels[k] for k in present) or "None"
            status = "Ready for inspection" if len(present) == 3 else f"Incomplete ({len(present)}/3)"
            self.tree.insert("", "end", values=(folder.name, names, status))

    def import_files(self):
        paths = filedialog.askopenfilenames(
            title="Choose RM-635 firmware files or ZIP archive",
            filetypes=[("Firmware files and ZIP", "*.image_s_blue *.mcusw *.ppm_mr *.zip"), ("All files", "*")],
        )
        if not paths:
            return
        try:
            imported = import_paths(paths)
            self.refresh()
            messagebox.showinfo("Import complete", f"Imported {len(imported)} firmware component(s).")
        except Exception as exc:
            messagebox.showerror("Import failed", str(exc))

    def open_folder(self):
        APP_DIR.mkdir(parents=True, exist_ok=True)
        try:
            if sys.platform.startswith("linux"):
                import subprocess
                subprocess.Popen(["xdg-open", str(APP_DIR)])
        except Exception as exc:
            messagebox.showerror("Cannot open folder", str(exc))


if __name__ == "__main__":
    FirmwareManager().mainloop()
