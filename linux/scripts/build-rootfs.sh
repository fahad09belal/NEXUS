#!/bin/sh
set -eu

ROOT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
BUILDROOT_DIR=${1:-"$ROOT_DIR/../buildroot"}
EXT_DIR="$ROOT_DIR/linux/buildroot-external"

if [ ! -f "$BUILDROOT_DIR/Makefile" ]; then
    echo "Buildroot checkout not found: $BUILDROOT_DIR" >&2
    echo "Usage: $0 /path/to/buildroot" >&2
    exit 1
fi

make -C "$BUILDROOT_DIR" BR2_EXTERNAL="$EXT_DIR" nexus_rm635_userspace_defconfig
make -C "$BUILDROOT_DIR" BR2_EXTERNAL="$EXT_DIR" -j"$(getconf _NPROCESSORS_ONLN 2>/dev/null || echo 1)"

IMAGE="$BUILDROOT_DIR/output/images/rootfs.cpio.gz"
if [ ! -s "$IMAGE" ]; then
    echo "Build completed but expected initramfs is missing: $IMAGE" >&2
    exit 1
fi

echo "NEXUS userspace initramfs created:"
ls -lh "$IMAGE"
echo "This is a root filesystem archive, not a bootable phone image."
