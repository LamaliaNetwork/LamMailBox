package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.FileConfiguration;

final class MailViewControls {
    static final String CLAIM_BUTTON = "gui.mail-view.items.claim-button";
    static final String DISMISS_BUTTON = "gui.mail-view.items.dismiss-button";

    private MailViewControls() {
    }

    /** The button a mail view shows in its action slot, or null when that button is disabled. */
    static String actionButtonPath(FileConfiguration config, boolean hasRewards) {
        if (!hasRewards && isEnabled(config, DISMISS_BUTTON)) {
            return DISMISS_BUTTON;
        }
        return isEnabled(config, CLAIM_BUTTON) ? CLAIM_BUTTON : null;
    }

    private static boolean isEnabled(FileConfiguration config, String path) {
        return config.getBoolean(path + ".enabled", true);
    }
}
