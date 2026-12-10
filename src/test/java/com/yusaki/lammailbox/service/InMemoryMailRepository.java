package com.yusaki.lammailbox.service;

import com.yusaki.lammailbox.repository.MailRecord;
import com.yusaki.lammailbox.repository.MailRepository;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mail storage that behaves like the YAML backend: a null value removes the key.
 */
class InMemoryMailRepository implements MailRepository {
    private final Map<String, Map<String, Object>> mails = new LinkedHashMap<>();
    private final Map<String, List<ItemStack>> items = new HashMap<>();

    @Override
    public Map<String, Object> loadMail(String mailId) {
        return new HashMap<>(mails.getOrDefault(mailId, Map.of()));
    }

    @Override
    public boolean saveMail(String mailId, Map<String, Object> data) {
        Map<String, Object> mail = mails.computeIfAbsent(mailId, id -> new HashMap<>());
        data.forEach((key, value) -> {
            if (value == null) {
                mail.remove(key);
            } else {
                mail.put(key, value);
            }
        });
        return true;
    }

    @Override
    public boolean deleteMail(String mailId) {
        items.remove(mailId);
        return mails.remove(mailId) != null;
    }

    @Override
    public List<String> listMailIds() {
        return new ArrayList<>(mails.keySet());
    }

    @Override
    public List<String> listMailIdsBySender(String sender) {
        return mails.keySet().stream()
                .filter(id -> sender.equals(mails.get(id).get("sender")))
                .toList();
    }

    @Override
    public List<String> listActiveMailIdsFor(String playerName) {
        return mails.keySet().stream()
                .filter(id -> findRecord(id).map(record -> record.canBeClaimedBy(playerName)).orElse(false))
                .toList();
    }

    @Override
    public Optional<Map<String, Object>> findMail(String mailId) {
        return mails.containsKey(mailId) ? Optional.of(loadMail(mailId)) : Optional.empty();
    }

    @Override
    public void save() {
    }

    @Override
    public void saveMailItems(String mailId, List<ItemStack> mailItems) {
        items.put(mailId, new ArrayList<>(mailItems));
    }

    @Override
    public boolean createMail(String mailId, Map<String, Object> data, List<ItemStack> mailItems) {
        saveMail(mailId, data);
        saveMailItems(mailId, mailItems);
        return true;
    }

    @Override
    public List<ItemStack> loadMailItems(String mailId) {
        return new ArrayList<>(items.getOrDefault(mailId, List.of()));
    }

    @Override
    public Optional<MailRecord> findRecord(String mailId) {
        return findMail(mailId).flatMap(data -> MailRecord.from(mailId, data));
    }

    @Override
    public int countActiveMailFor(String playerName) {
        return listActiveMailIdsFor(playerName).size();
    }
}
