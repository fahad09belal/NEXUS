/**
 * NEXUS runtime capability boundary.
 *
 * The current MIDlet has no native-code execution privilege. This class
 * deliberately reports that limitation instead of pretending that an ELF
 * parser is an executable loader. A future firmware/native port can replace
 * this implementation with a backend appropriate to the actual OS ABI.
 */
public final class NexusRuntime {
    public static final int STATE_INSPECT_ONLY = 0;
    public static final int STATE_BACKEND_REQUIRED = 1;
    public static final int STATE_READY = 2;

    private NexusRuntime() { }

    public static int getState() {
        return STATE_BACKEND_REQUIRED;
    }

    public static boolean canExecuteNativeCode() {
        return false;
    }

    public static String getStatus() {
        return "ARM ELF inspection available; native execution backend "
             + "is not present in this Java ME build.";
    }

    public static String getRequiredBackend() {
        return "A firmware-supported native component and a documented "
             + "target OS ABI are required. MIDP does not expose JNI, "
             + "mmap, process creation, or arbitrary machine-code execution.";
    }
}
