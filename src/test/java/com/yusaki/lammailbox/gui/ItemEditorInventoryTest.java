package com.yusaki.lammailbox.gui;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemEditorInventoryTest {
    @Test
    void excludesConfiguredItemEditorControls() {
        YamlConfiguration config = itemEditorConfig(18, 26, true, true);

        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 18, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 26, null));
        assertTrue(ItemEditorInventory.shouldCollectSlot(config, 27, 10, null));
    }

    @Test
    void respectsCustomizedControlSlots() {
        YamlConfiguration config = itemEditorConfig(22, 25, true, true);

        assertTrue(ItemEditorInventory.shouldCollectSlot(config, 27, 18, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 22, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 25, null));
    }

    @Test
    void usesActualBackButtonFallbackWhenSlotIsMissing() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("gui.items.items.back-button.enabled", true);
        config.set("gui.items.items.save-button.enabled", true);
        config.set("gui.items.items.save-button.slot", 20);

        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 20, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 26, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 26, ItemEditorInventory.BACK_ACTION));
    }

    @Test
    void disabledControlSlotsRemainEditableUnlessTheItemIsTaggedControl() {
        YamlConfiguration config = itemEditorConfig(18, 26, false, false);

        assertTrue(ItemEditorInventory.shouldCollectSlot(config, 27, 18, null));
        assertTrue(ItemEditorInventory.shouldCollectSlot(config, 27, 26, null));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 10, ItemEditorInventory.BACK_ACTION));
        assertFalse(ItemEditorInventory.shouldCollectSlot(config, 27, 11, ItemEditorInventory.SAVE_ACTION));
    }

    private static YamlConfiguration itemEditorConfig(int backSlot,
                                                      int saveSlot,
                                                      boolean backEnabled,
                                                      boolean saveEnabled) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("gui.items.items.back-button.enabled", backEnabled);
        config.set("gui.items.items.back-button.slot", backSlot);
        config.set("gui.items.items.save-button.enabled", saveEnabled);
        config.set("gui.items.items.save-button.slot", saveSlot);
        return config;
    }
}
