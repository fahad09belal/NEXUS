#!/bin/sh
set -eu
TARGET_DIR="$1"
# GitHub stores text files as 0644; Buildroot must set initramfs entry points executable.
chmod 0755 "$TARGET_DIR/init"
chmod 0755 "$TARGET_DIR/etc/init.d/rcS"
