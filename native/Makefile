CC ?= cc
ARM_CC ?= arm-none-eabi-gcc
AR ?= ar
ARM_AR ?= arm-none-eabi-ar
CFLAGS ?= -std=c99 -Wall -Wextra -Werror -Os
INCLUDES = -Iinclude
BUILD = build

.PHONY: all host-test arm-core clean
all: host-test

$(BUILD):
	mkdir -p $(BUILD)

host-test: | $(BUILD)
	$(CC) $(CFLAGS) $(INCLUDES) src/nexus_core.c tests/native_core_test.c -o $(BUILD)/native_core_test
	$(BUILD)/native_core_test

arm-core: | $(BUILD)
	$(ARM_CC) -std=c99 -Wall -Wextra -Werror -Os -ffreestanding -fno-builtin \
		-mcpu=arm9tdmi -marm $(INCLUDES) -c src/nexus_core.c -o $(BUILD)/nexus_core.arm.o
	$(ARM_AR) rcs $(BUILD)/libnexus_core_arm9.a $(BUILD)/nexus_core.arm.o

clean:
	rm -rf $(BUILD)
