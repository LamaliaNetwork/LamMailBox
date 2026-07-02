package com.yusaki.lammailbox.gui;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public interface MailInventoryHandler {
    void handleClick(InventoryClickEvent event);

    void handleDrag(InventoryDragEvent event);

    void handleClose(InventoryCloseEvent event);
}
