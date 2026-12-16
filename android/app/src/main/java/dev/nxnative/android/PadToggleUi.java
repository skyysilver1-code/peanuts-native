package dev.nxnative.android;

import android.app.Activity;
import android.app.AlertDialog;

/** The Toggle buttons list (PadToggle): a check for each Switch button. Save keeps them for this game; None clears them */
final class PadToggleUi {
    private PadToggleUi() {}

    static AlertDialog forGame(Activity a, String titleId, String name, Runnable done) {
        int now = PadToggle.parse(Prefs.padToggle(a, titleId)), n = PadMap.EDIT_ORDER.length;
        String[] names = new String[n];
        boolean[] on = new boolean[n];
        for (int i = 0; i < n; i++) {
            names[i] = PadMap.SWITCH_NAMES[PadMap.EDIT_ORDER[i]];
            on[i] = (now >> PadMap.EDIT_ORDER[i] & 1) != 0;
        }
        return new dev.peanuts.ui.Sheet(a).setTitle("Toggle buttons · " + name)
                .setMultiChoiceItems(names, on, (d, i, checked) -> on[i] = checked)
                .setPositiveButton("Save", (d, w) -> {
                    int mask = 0;
                    for (int i = 0; i < n; i++) if (on[i]) mask |= 1 << PadMap.EDIT_ORDER[i];
                    keep(a, titleId, mask, done);
                })
                .setNeutralButton("None", (d, w) -> keep(a, titleId, 0, done)).setNegativeButton("Cancel", null).show();
    }

    private static void keep(Activity a, String titleId, int mask, Runnable done) {
        Prefs.padToggle(a, titleId, PadToggle.spec(mask));
        done.run();
    }
}
