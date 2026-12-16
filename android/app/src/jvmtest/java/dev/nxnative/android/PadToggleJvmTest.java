package dev.nxnative.android;

/** PadToggle on the JVM (dm/tools/tests/test_android_padtoggle.py): the spec read and written, the row's words. Prints "ok" or throws */
public final class PadToggleJvmTest {
    private static void check(boolean c, String what) { if (!c) throw new AssertionError(what); }

    public static void main(String[] args) {
        check(PadToggle.parse("") == 0 && PadToggle.parse(null) == 0 && PadToggle.spec(0).isEmpty(), "none");
        check(PadToggle.parse("ZR") == 1 << 9 && PadToggle.parse("ZL, ZR,FOO") == (1 << 8 | 1 << 9), "ZL and ZR, an unknown name left out");
        for (int i = 0; i < PadMap.SWITCH.length; i++) check(PadToggle.parse(PadToggle.spec(1 << i)) == 1 << i, "round trip of " + PadMap.SWITCH[i]);
        check(PadToggle.parse(PadToggle.spec(0xffff)) == 0xffff, "all sixteen");
        check(PadToggle.summary("").equals("None") && PadToggle.summary("ZR,ZL").equals("ZL, ZR") && PadToggle.summary("LS,PLUS").equals("L stick click, +"), "summary");
        System.out.println("ok");
    }
}
