package com.yusaki.lammailbox.gui;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MailGuiInteractionPolicyTest {
    private static final MailGuiInteractionPolicy.Titles TITLES = new MailGuiInteractionPolicy.Titles(
            "Mailbox",
            "Mailbox (as ",
            "Sent Mail",
            "Sent Mail (as ",
            "Sent Mail View",
            "Create Mail",
            "Add Items",
            "Mail View",
            "Command Items",
            "Command Item Creator"
    );

    @Test
    void classifiesSentMailboxViewedAsAnotherPlayer() {
        assertEquals(
                MailGuiInteractionPolicy.ViewType.SENT_MAIL_LIST,
                MailGuiInteractionPolicy.classify("Sent Mail (as _Yusaki)", TITLES));
    }

    @Test
    void cancelsReadOnlyGuiClicksThatBypassActionHandlers() {
        assertTrue(MailGuiInteractionPolicy.shouldCancelUnroutedClick(
                MailGuiInteractionPolicy.ViewType.SENT_MAIL_DETAIL,
                true,
                false));
        assertTrue(MailGuiInteractionPolicy.shouldCancelUnroutedClick(
                MailGuiInteractionPolicy.ViewType.SENT_MAIL_DETAIL,
                false,
                true));
    }

    @Test
    void keepsAddItemsEditorMovable() {
        assertFalse(MailGuiInteractionPolicy.shouldCancelUnroutedClick(
                MailGuiInteractionPolicy.ViewType.ITEMS_EDITOR,
                true,
                false));
        assertFalse(MailGuiInteractionPolicy.shouldCancelUnroutedClick(
                MailGuiInteractionPolicy.ViewType.ITEMS_EDITOR,
                false,
                true));
    }

    @Test
    void cancelsDraggingIntoReadOnlyTopInventory() {
        assertTrue(MailGuiInteractionPolicy.shouldCancelTopDrag(
                MailGuiInteractionPolicy.ViewType.SENT_MAIL_DETAIL,
                Set.of(10, 50),
                45));
        assertFalse(MailGuiInteractionPolicy.shouldCancelTopDrag(
                MailGuiInteractionPolicy.ViewType.SENT_MAIL_DETAIL,
                Set.of(45, 50),
                45));
    }
}
