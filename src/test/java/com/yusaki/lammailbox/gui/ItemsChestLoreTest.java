package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemsChestLoreTest {
    private static final String PATH = "gui.create-mail.items.items-chest";

    @Test
    void addsCountLineWhenMailHasItems() {
        YamlConfiguration config = config();
        config.set(PATH + ".items-count-format", "&aItems: &f%amount%");

        assertEquals(List.of("&7click to add", "&aItems: &f3"), MailCreationViewBuilder.itemsChestLore(config, 3));
    }

    @Test
    void leavesLoreAloneWhenMailHasNoItems() {
        YamlConfiguration config = config();
        config.set(PATH + ".items-count-format", "&aItems: &f%amount%");

        assertEquals(List.of("&7click to add"), MailCreationViewBuilder.itemsChestLore(config, 0));
    }

    @Test
    void usesDefaultFormatWhenConfigHasNone() {
        assertEquals(List.of("&7click to add", "&aItems: &f2"), MailCreationViewBuilder.itemsChestLore(config(), 2));
    }

    private static YamlConfiguration config() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(PATH + ".lore", List.of("&7click to add"));
        return config;
    }
}
