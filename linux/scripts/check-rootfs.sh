#!/bin/sh
set -eu
ARCHIVE=${1:-}
if [ -z "$ARCHIVE" ] || [ ! -s "$ARCHIVE" ]; then
    echo "Usage: $0 /path/to/rootfs.cpio.gz" >&2
    exit 1
fi
if ! command -v gzip >/dev/null 2>&1 || ! command -v cpio >/dev/null 2>&1; then
    echo "Install gzip and cpio first." >&2
    exit 1
fi
echo "Archive size:"
wc -c < "$ARCHIVE"
echo "Archive members:"
gzip -dc "$ARCHIVE" | cpio -it
