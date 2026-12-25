/**
 * Hardware and platform profile for the NEXUS Nokia 2690 target.
 *
 * Values marked REPORTED are project target assumptions supplied by the
 * hardware investigation. They must be confirmed against a board/firmware
 * identification before a native backend relies on them.
 */
public final class NexusTarget {
    public static final String DEVICE = "Nokia 2690";
    public static final String PLATFORM = "Series 40";
    public static final String FIRMWARE_FAMILY = "BB5 / RAPGSM (reported)";
    public static final String CPU_FAMILY = "ARM9 (reported target)";
    public static final int REPORTED_CPU_MHZ = 235;
    public static final int REPORTED_DRAM_MB = 32;
    public static final int REPORTED_NOR_MB = 64;
    public static final int SCREEN_WIDTH = 128;
    public static final int SCREEN_HEIGHT = 160;
    public static final String JAVA_PROFILE = "MIDP-2.0";
    public static final String JAVA_CONFIG = "CLDC-1.1";

    private NexusTarget() { }

    public static String summary() {
        return DEVICE + " / " + PLATFORM + " / " + CPU_FAMILY;
    }
}
