package com.yusaki.lammailbox.service;

import com.yusaki.lammailbox.repository.SqliteMailRepository;
import com.yusaki.lammailbox.session.MailCreationSession;
import com.yusaki.lammailbox.util.ItemSerialization;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SendMailTest {
    @TempDir
    Path dir;

    @Test
    void sentMailIsStored() {
        SqliteMailRepository repository = repository();
        MailDelivery delivery = service(repository).sendConsoleMail(console(), session());

        assertEquals("Alex", repository.findRecord(delivery.getMailId()).orElseThrow().receiver());
    }

    @Test
    void failedItemWriteLeavesNoHalfSentMail() throws Exception {
        SqliteMailRepository repository = repository();
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("mail.db"));
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE mail_items");
        }

        assertThrows(RuntimeException.class, () -> service(repository).sendConsoleMail(console(), session()));
        assertEquals(List.of(), repository.listMailIds());
    }

    @Test
    void unserializableItemFailsSendAndLeavesNoMail() throws Exception {
        SqliteMailRepository repository = repository();
        MailCreationSession session = session();
        ItemStack good = serializableItem();
        session.setItems(List.of(good, unserializableItem()));

        assertThrows(MailStorageException.class, () -> service(repository).sendConsoleMail(console(), session));
        assertEquals(List.of(), repository.listMailIds());

        session.setItems(List.of(good));
        MailDelivery delivery = service(repository).sendConsoleMail(console(), session);
        assertEquals(List.of(ItemSerialization.serializeItem(good)), storedItems(delivery.getMailId()));
    }

    private List<String> storedItems(String mailId) throws Exception {
        List<String> stored = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("mail.db"));
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT item FROM mail_items WHERE mail_id = ? ORDER BY ordinal")) {
            statement.setString(1, mailId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    stored.add(rs.getString("item"));
                }
            }
        }
        return stored;
    }

    private static ItemStack serializableItem() {
        return new ItemStack() {
            @Override
            public Map<String, Object> serialize() {
                return Map.of("type", "STONE");
            }
        };
    }

    private static ItemStack unserializableItem() {
        return new ItemStack() {
            @Override
            public Map<String, Object> serialize() {
                return Map.of("bad", new Object());
            }
        };
    }

    private SqliteMailRepository repository() {
        return new SqliteMailRepository(Logger.getLogger("SendMailTest"), dir.resolve("mail.db"));
    }

    private static DefaultMailService service(SqliteMailRepository repository) {
        return new DefaultMailService(YamlConfiguration::new, repository, Runnable::run);
    }

    private static MailCreationSession session() {
        MailCreationSession session = new MailCreationSession();
        session.setReceiver("Alex");
        session.setMessage("hello");
        return session;
    }

    private static CommandSender console() {
        return (CommandSender) Proxy.newProxyInstance(CommandSender.class.getClassLoader(), new Class<?>[]{CommandSender.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getName")) {
                        return "CONSOLE";
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
