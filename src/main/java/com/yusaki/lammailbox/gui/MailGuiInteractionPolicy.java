package com.yusaki.lammailbox.gui;

import java.util.Set;

/**
 * Keeps Bukkit's default item movement out of plugin-controlled GUI views.
 */
final class MailGuiInteractionPolicy {
    private MailGuiInteractionPolicy() {
    }

    enum ViewType {
        UNKNOWN,
        MAIN,
        SENT_MAIL_LIST,
        SENT_MAIL_DETAIL,
        CREATE_MAIL,
        ITEMS_EDITOR,
        MAIL_VIEW,
        COMMAND_ITEMS_EDITOR,
        COMMAND_ITEM_CREATOR
    }

    static ViewType classify(String title, Titles titles) {
        if (title.equals(titles.mainTitle()) || title.startsWith(titles.mainViewingPrefix())) {
            return ViewType.MAIN;
        }
        if (title.equals(titles.sentTitle()) || title.startsWith(titles.sentViewingPrefix())) {
            return ViewType.SENT_MAIL_LIST;
        }
        if (title.equals(titles.sentDetailTitle())) {
            return ViewType.SENT_MAIL_DETAIL;
        }
        if (title.equals(titles.createMailTitle())) {
            return ViewType.CREATE_MAIL;
        }
        if (title.equals(titles.itemsEditorTitle())) {
            return ViewType.ITEMS_EDITOR;
        }
        if (title.equals(titles.mailViewTitle())) {
            return ViewType.MAIL_VIEW;
        }
        if (title.equals(titles.commandItemsTitle())) {
            return ViewType.COMMAND_ITEMS_EDITOR;
        }
        if (title.equals(titles.commandItemCreatorTitle())) {
            return ViewType.COMMAND_ITEM_CREATOR;
        }
        return ViewType.UNKNOWN;
    }

    static boolean shouldCancelUnroutedClick(ViewType viewType, boolean clickedPlayerInventory, boolean emptySlot) {
        if (allowsVanillaItemMovement(viewType)) {
            return false;
        }
        return clickedPlayerInventory || emptySlot;
    }

    static boolean shouldCancelTopDrag(ViewType viewType, Set<Integer> rawSlots, int topInventorySize) {
        if (allowsVanillaItemMovement(viewType)) {
            return false;
        }
        return rawSlots.stream().anyMatch(slot -> slot >= 0 && slot < topInventorySize);
    }

    private static boolean allowsVanillaItemMovement(ViewType viewType) {
        return viewType == ViewType.UNKNOWN || viewType == ViewType.ITEMS_EDITOR;
    }

    record Titles(String mainTitle,
                  String mainViewingPrefix,
                  String sentTitle,
                  String sentViewingPrefix,
                  String sentDetailTitle,
                  String createMailTitle,
                  String itemsEditorTitle,
                  String mailViewTitle,
                  String commandItemsTitle,
                  String commandItemCreatorTitle) {
    }
}
