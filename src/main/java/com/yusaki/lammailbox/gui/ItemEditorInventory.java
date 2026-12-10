package com.yusaki.lammailbox.gui;

import com.yusaki.lammailbox.LamMailBox;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class ItemEditorInventory {
    static final String BACK_ACTION = "items-back";
    static final String SAVE_ACTION = "items-save";

    private ItemEditorInventory() {
    }

    static List<ItemStack> collectMailItems(LamMailBox plugin, Inventory inventory, NamespacedKey actionKey) {
        List<ItemStack> items = new ArrayList<>();
        Set<Integer> controlSlots = controlSlots(plugin.getConfig(), inventory.getSize());

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (!shouldCollectSlot(controlSlots, i, editorAction(item, actionKey))) {
                continue;
            }
            if (item != null && item.getType() != Material.AIR) {
                items.add(item.clone());
            }
        }
        return items;
    }

    static void placeDraftItems(FileConfiguration config, Inventory inventory, List<ItemStack> items) {
        Set<Integer> controlSlots = controlSlots(config, inventory.getSize());
        int slot = 0;
        for (ItemStack item : items) {
            while (controlSlots.contains(slot)) {
                slot++;
            }
            if (slot >= inventory.getSize()) {
                return;
            }
            inventory.setItem(slot++, item.clone());
        }
    }

    static boolean shouldCollectSlot(FileConfiguration config, int inventorySize, int slot, String action) {
        if (isEditorControlAction(action)) {
            return false;
        }
        return !controlSlots(config, inventorySize).contains(slot);
    }

    private static boolean shouldCollectSlot(Set<Integer> controlSlots, int slot, String action) {
        return !isEditorControlAction(action) && !controlSlots.contains(slot);
    }

    private static Set<Integer> controlSlots(FileConfiguration config, int inventorySize) {
        Set<Integer> slots = new HashSet<>();
        addControlSlot(config, "gui.items.items.save-button", 0, inventorySize, slots);
        addControlSlot(config, "gui.items.items.back-button", inventorySize - 1, inventorySize, slots);
        return slots;
    }

    private static void addControlSlot(FileConfiguration config,
                                       String path,
                                       int fallbackSlot,
                                       int inventorySize,
                                       Set<Integer> slots) {
        if (!config.getBoolean(path + ".enabled", true)) {
            return;
        }
        int slot = config.getInt(path + ".slot", fallbackSlot);
        if (slot >= 0 && slot < inventorySize) {
            slots.add(slot);
        }
    }

    private static String editorAction(ItemStack item, NamespacedKey actionKey) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }

        return meta.getPersistentDataContainer().get(actionKey, PersistentDataType.STRING);
    }

    private static boolean isEditorControlAction(String action) {
        return BACK_ACTION.equals(action) || SAVE_ACTION.equals(action);
    }
}
