package com.yusaki.lammailbox.gui;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemEditorInventoryTest {
    @Test
    void reopenedEditorKeepsEveryDraftStackOutOfControlSlots() {
        YamlConfiguration config = itemEditorConfig(18, 26, true, true);
        ItemStack[] slots = new ItemStack[27];
        List<ItemStack> draft = new ArrayList<>();
        for (int amount = 1; amount <= 25; amount++) {
            draft.add(new ItemStack(Material.STONE, amount));
        }

        ItemEditorInventory.placeDraftItems(config, fakeInventory(slots), draft);

        assertNull(slots[18]);
        assertNull(slots[26]);
        List<Integer> placed = Arrays.stream(slots).filter(Objects::nonNull).map(ItemStack::getAmount).toList();
        assertEquals(IntStream.rangeClosed(1, 25).boxed().toList(), placed);
    }

    /** Inventory backed by an array; addItem fills the first empty slot without merging stacks. */
    private static Inventory fakeInventory(ItemStack[] slots) {
        return (Inventory) Proxy.newProxyInstance(Inventory.class.getClassLoader(), new Class<?>[]{Inventory.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSize" -> slots.length;
                    case "getItem" -> slots[(int) args[0]];
                    case "setItem" -> {
                        slots[(int) args[0]] = (ItemStack) args[1];
                        yield null;
                    }
                    case "addItem" -> {
                        HashMap<Integer, ItemStack> leftover = new HashMap<>();
                        ItemStack[] added = (ItemStack[]) args[0];
                        for (int i = 0; i < added.length; i++) {
                            int free = Arrays.asList(slots).indexOf(null);
                            if (free < 0) {
                                leftover.put(i, added[i]);
                            } else {
                                slots[free] = added[i];
                            }
                        }
                        yield leftover;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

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
