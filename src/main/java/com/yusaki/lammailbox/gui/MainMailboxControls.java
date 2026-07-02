package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

final class MainMailboxControls {
    private MainMailboxControls() {
    }

    static boolean hasComposePermission(Player player, FileConfiguration config) {
        return player.hasPermission(config.getString("settings.permissions.compose"));
    }

    static boolean shouldRenderCreateButton(FileConfiguration config, boolean hasComposePermission) {
        return hasComposePermission && isEnabled(config, "gui.main.items.create-mail");
    }

    static boolean shouldRenderSentMailButton(FileConfiguration config, boolean hasComposePermission) {
        return hasComposePermission && isEnabled(config, "gui.main.items.sent-mail");
    }

    private static boolean isEnabled(FileConfiguration config, String path) {
        return config.getBoolean(path + ".enabled", true);
    }
}
