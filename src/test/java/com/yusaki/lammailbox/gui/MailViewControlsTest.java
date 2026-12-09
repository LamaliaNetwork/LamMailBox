package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MailViewControlsTest {
    private static final String CLAIM = "gui.mail-view.items.claim-button";
    private static final String DISMISS = "gui.mail-view.items.dismiss-button";

    @Test
    void mailWithItemsOrCommandsShowsClaimButton() {
        assertEquals(CLAIM, MailViewControls.actionButtonPath(config(true, true), true));
    }

    @Test
    void mailWithoutRewardsShowsDismissButton() {
        assertEquals(DISMISS, MailViewControls.actionButtonPath(config(true, true), false));
    }

    @Test
    void mailWithoutRewardsFallsBackToClaimButtonWhenDismissIsDisabled() {
        assertEquals(CLAIM, MailViewControls.actionButtonPath(config(true, false), false));
    }

    @Test
    void mailWithRewardsShowsNoButtonWhenClaimIsDisabled() {
        assertNull(MailViewControls.actionButtonPath(config(false, true), true));
    }

    private static YamlConfiguration config(boolean claimEnabled, boolean dismissEnabled) {
        YamlConfiguration config = new YamlConfiguration();
        config.set(CLAIM + ".enabled", claimEnabled);
        config.set(DISMISS + ".enabled", dismissEnabled);
        return config;
    }
}
