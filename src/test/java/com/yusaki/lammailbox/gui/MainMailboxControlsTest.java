package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMailboxControlsTest {
    @Test
    void hidesCreateAndSentButtonsWithoutComposePermission() {
        YamlConfiguration config = config(true, true);

        assertFalse(MainMailboxControls.shouldRenderCreateButton(config, false));
        assertFalse(MainMailboxControls.shouldRenderSentMailButton(config, false));
    }

    @Test
    void rendersCreateAndSentButtonsWithComposePermission() {
        YamlConfiguration config = config(true, true);

        assertTrue(MainMailboxControls.shouldRenderCreateButton(config, true));
        assertTrue(MainMailboxControls.shouldRenderSentMailButton(config, true));
    }

    @Test
    void respectsDisabledConfigFlagsEvenWithComposePermission() {
        YamlConfiguration config = config(false, false);

        assertFalse(MainMailboxControls.shouldRenderCreateButton(config, true));
        assertFalse(MainMailboxControls.shouldRenderSentMailButton(config, true));
    }

    private static YamlConfiguration config(boolean createEnabled, boolean sentEnabled) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("gui.main.items.create-mail.enabled", createEnabled);
        config.set("gui.main.items.sent-mail.enabled", sentEnabled);
        return config;
    }
}
