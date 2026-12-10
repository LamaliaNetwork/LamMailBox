package com.yusaki.lammailbox.repository;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository abstraction over the mail persistence layer. Implementations
 * are free to back this with flat files, SQL stores, or any other medium.
 */
public interface MailRepository {
    Map<String, Object> loadMail(String mailId);

    /**
     * Updates stored fields for a mail.
     *
     * @return false when the update could not be stored
     */
    boolean saveMail(String mailId, Map<String, Object> data);

    /**
     * Removes a mail from storage.
     *
     * @return false when the mail was missing or could not be deleted
     */
    boolean deleteMail(String mailId);

    List<String> listMailIds();

    List<String> listMailIdsBySender(String sender);

    List<String> listActiveMailIdsFor(String playerName);

    Optional<Map<String, Object>> findMail(String mailId);

    void save();

    void saveMailItems(String mailId, List<ItemStack> items);

    /**
     * Stores a new mail together with its items, all or nothing.
     *
     * @return false when nothing was stored
     */
    boolean createMail(String mailId, Map<String, Object> data, List<ItemStack> items);

    List<ItemStack> loadMailItems(String mailId);

    Optional<MailRecord> findRecord(String mailId);

    int countActiveMailFor(String playerName);

    default void shutdown() {
        // optional hook for implementations that need explicit cleanup
    }
}
