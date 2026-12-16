package dev.nxnative.android;

/**
 * Toggle buttons (Game settings › Controls, the quick menu's Controls tab; per game): the Switch buttons that hold from one press to the next instead of while they
 * are down, on every controller and on the on-screen controls. Kept and passed as the host's DM_PAD_TOGGLE ("ZL,ZR"; dm/host/android/input_map.c nxin_toggle), with
 * Button mapping's names. Pure Java, no Android classes, so the JVM test (PadToggleJvmTest) checks it.
 */
final class PadToggle {
    private PadToggle() {}

    /** The buttons of a spec as DM_BTN_* bits (PadMap.SWITCH's order); a name it does not know is left out, as in the host */
    static int parse(String spec) {
        int mask = 0;
        if (spec != null) for (String n : spec.split("[, ]+")) for (int i = 0; i < PadMap.SWITCH.length; i++) if (PadMap.SWITCH[i].equals(n)) mask |= 1 << i;
        return mask;
    }

    /** DM_PAD_TOGGLE's value, "" for none */
    static String spec(int mask) { return join(mask, PadMap.SWITCH, ","); }

    /** A spec as the settings row shows it */
    static String summary(String spec) {
        int mask = parse(spec);
        return mask == 0 ? "None" : join(mask, PadMap.SWITCH_NAMES, ", ");
    }

    private static String join(int mask, String[] names, String between) {
        StringBuilder b = new StringBuilder();
        for (int sw : PadMap.EDIT_ORDER) if ((mask >> sw & 1) != 0) b.append(b.length() > 0 ? between : "").append(names[sw]);
        return b.toString();
    }
}
