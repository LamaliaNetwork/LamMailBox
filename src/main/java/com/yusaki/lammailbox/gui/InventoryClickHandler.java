package com.yusaki.lammailbox.gui;

import com.yusaki.lammailbox.LamMailBox;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryClickHandler implements MailInventoryHandler {
    private final LamMailBox plugin;
    private final NamespacedKey decorationKey;
    private final NamespacedKey commandItemIndexKey;
    private final NamespacedKey commandItemActionKey;
    private final NamespacedKey actionKey;
    private final NamespacedKey paginationTargetKey;
    private final NamespacedKey mailIdKey;

    private final DecorationCommandExecutor decorationExecutor;
    private final MainGuiClickActions mainGuiActions;
    private final SentMailGuiClickActions sentMailActions;
    private final MailCreationGuiClickActions mailCreationActions;
    private final ItemsGuiClickActions itemsGuiActions;
    private final CommandItemsClickActions commandItemsActions;
    private final MailViewClickActions mailViewActions;
    private final GuiCloseHandler closeHandler;

    public InventoryClickHandler(LamMailBox plugin) {
        this.plugin = plugin;
        this.decorationKey = new NamespacedKey(plugin, "decorationPath");
        this.commandItemIndexKey = new NamespacedKey(plugin, "commandItemIndex");
        this.commandItemActionKey = new NamespacedKey(plugin, "commandItemAction");
        this.actionKey = new NamespacedKey(plugin, "action");
        this.paginationTargetKey = new NamespacedKey(plugin, "paginationTarget");
        this.mailIdKey = new NamespacedKey(plugin, "mailId");

        this.decorationExecutor = new DecorationCommandExecutor(plugin, decorationKey);
        this.mainGuiActions = new MainGuiClickActions(plugin, actionKey, paginationTargetKey, decorationExecutor);
        this.sentMailActions = new SentMailGuiClickActions(plugin, actionKey, paginationTargetKey, decorationExecutor);
        this.mailCreationActions = new MailCreationGuiClickActions(plugin,
                new MailCreationGuiClickActions.NamespacedKeyProvider(actionKey), decorationExecutor);
        this.itemsGuiActions = new ItemsGuiClickActions(plugin,
                new ItemsGuiClickActions.NamespacedKeyProvider(actionKey), decorationExecutor);
        this.commandItemsActions = new CommandItemsClickActions(plugin, commandItemIndexKey, commandItemActionKey);
        this.mailViewActions = new MailViewClickActions(plugin, actionKey, mailIdKey, decorationExecutor);
        this.closeHandler = new GuiCloseHandler(plugin);
    }


    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        ItemStack clicked = event.getCurrentItem();

        MailGuiInteractionPolicy.ViewType viewType =
                MailGuiInteractionPolicy.classify(title, configuredTitles());

        boolean clickedPlayerInventory = event.getClickedInventory() == player.getInventory();
        boolean emptySlot = clicked == null || clicked.getType().isAir();
        if (MailGuiInteractionPolicy.shouldCancelUnroutedClick(viewType, clickedPlayerInventory, emptySlot)) {
            event.setCancelled(true);
            return;
        }
        if (emptySlot || clickedPlayerInventory) {
            return;
        }

        if (viewType == MailGuiInteractionPolicy.ViewType.MAIN) {
            mainGuiActions.handle(event, player, clicked);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.SENT_MAIL_LIST) {
            sentMailActions.handleListClick(event, player, clicked);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.SENT_MAIL_DETAIL) {
            sentMailActions.handleDetailClick(event, player, clicked);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.CREATE_MAIL) {
            mailCreationActions.handle(event);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.ITEMS_EDITOR) {
            itemsGuiActions.handle(event);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.MAIL_VIEW) {
            mailViewActions.handle(event, player, clicked);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.COMMAND_ITEMS_EDITOR) {
            commandItemsActions.handleEditorClick(event, player, clicked);
        } else if (viewType == MailGuiInteractionPolicy.ViewType.COMMAND_ITEM_CREATOR) {
            commandItemsActions.handleCreatorClick(event, player, clicked);
        }
    }

    public void handleDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        MailGuiInteractionPolicy.ViewType viewType =
                MailGuiInteractionPolicy.classify(event.getView().getTitle(), configuredTitles());
        if (MailGuiInteractionPolicy.shouldCancelTopDrag(
                viewType,
                event.getRawSlots(),
                event.getView().getTopInventory().getSize())) {
            event.setCancelled(true);
        }
    }

    public void handleClose(InventoryCloseEvent event) {
        closeHandler.handle(event);
    }

    public void collectOpenItemsEditor(Player player) {
        closeHandler.collectOpenItemsEditor(player);
    }

    private MailGuiInteractionPolicy.Titles configuredTitles() {
        return new MailGuiInteractionPolicy.Titles(
                plugin.legacy(config().getString("gui.main.title")),
                plugin.legacy(config().getString("gui.main.title") + " &7(as "),
                plugin.legacy(config().getString("gui.sent-mail.title")),
                plugin.legacy(config().getString("gui.sent-mail.title") + " &7(as "),
                plugin.legacy(config().getString("gui.sent-mail-view.title")),
                plugin.legacy(config().getString("gui.create-mail.title")),
                plugin.legacy(config().getString("gui.items.title")),
                plugin.legacy(config().getString("gui.mail-view.title")),
                plugin.legacy(config().getString("gui.command-items-editor.title", "Command Items")),
                plugin.legacy(config().getString("gui.command-item-creator.title", "Create Command Item"))
        );
    }

    private FileConfiguration config() {
        return plugin.getConfig();
    }
}
