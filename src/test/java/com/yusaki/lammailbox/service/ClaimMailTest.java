package com.yusaki.lammailbox.service;

import com.yusaki.lammailbox.repository.SqliteMailRepository;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaimMailTest {
    private static final long DAY = 86_400_000L;

    private final InMemoryMailRepository repository = new InMemoryMailRepository();
    private final DefaultMailService service = new DefaultMailService(YamlConfiguration::new, repository, Runnable::run);

    @Test
    void receiverListClaimIgnoresNameCaseAndOnlyCountsOnce() {
        repository.saveMail("m", mail("steve;alex", System.currentTimeMillis() + DAY));

        assertTrue(service.claimMail(player("Steve"), "m"));
        assertEquals("alex", repository.loadMail("m").get("receiver"));
        assertFalse(service.claimMail(player("Steve"), "m"));
    }

    @Test
    void lastReceiverInListRemovesTheMail() {
        repository.saveMail("m", mail("Steve;Alex", System.currentTimeMillis() + DAY));

        assertTrue(service.claimMail(player("steve"), "m"));
        assertTrue(service.claimMail(player("ALEX"), "m"));
        assertTrue(repository.findMail("m").isEmpty());
    }

    @Test
    void mailForEveryoneIsClaimedOncePerPlayer() {
        repository.saveMail("m", mail("all", System.currentTimeMillis() + DAY));

        assertTrue(service.claimMail(player("Steve"), "m"));
        assertFalse(service.claimMail(player("steve"), "m"));
        assertTrue(service.claimMail(player("Alex"), "m"));
        assertEquals(List.of("Steve", "Alex"), repository.loadMail("m").get("claimed-players"));
    }

    @Test
    void someoneElsesMailIsNotClaimedOrChanged() {
        repository.saveMail("m", mail("Alex", System.currentTimeMillis() + DAY));

        assertFalse(service.claimMail(player("Admin"), "m"));
        assertEquals("Alex", repository.loadMail("m").get("receiver"));
    }

    @Test
    void expiredMailCannotBeClaimed() {
        repository.saveMail("m", mail("Alex", System.currentTimeMillis() - 1));

        assertFalse(service.claimMail(player("Alex"), "m"));
    }

    @Test
    void scheduledMailCannotBeClaimedBeforeItIsDelivered() {
        Map<String, Object> scheduled = mail("Alex", System.currentTimeMillis() + DAY);
        scheduled.put("active", false);
        repository.saveMail("m", scheduled);

        assertFalse(service.claimMail(player("Alex"), "m"));
        assertTrue(repository.findMail("m").isPresent());
    }

    @Test
    void failedDeleteLeavesClaimUnconsumed(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("mail.db");
        SqliteMailRepository sqlite = new SqliteMailRepository(Logger.getLogger("ClaimMailTest"), db);
        DefaultMailService sqliteService = new DefaultMailService(YamlConfiguration::new, sqlite, Runnable::run);
        sqlite.saveMail("m", mail("Alex", System.currentTimeMillis() + DAY));

        executeSql(db, "CREATE TRIGGER block_delete BEFORE DELETE ON mail BEGIN SELECT RAISE(ABORT, 'locked'); END");

        assertFalse(sqliteService.claimMail(player("Alex"), "m"));
        assertTrue(sqlite.findRecord("m").isPresent());
    }

    @Test
    void failedClaimedPlayersUpdateLeavesAllMailUnconsumed(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("mail.db");
        SqliteMailRepository sqlite = new SqliteMailRepository(Logger.getLogger("ClaimMailTest"), db);
        DefaultMailService sqliteService = new DefaultMailService(YamlConfiguration::new, sqlite, Runnable::run);
        sqlite.saveMail("m", mail("all", System.currentTimeMillis() + DAY));
        assertTrue(sqliteService.claimMail(player("Alex"), "m"));

        executeSql(db, "CREATE TRIGGER block_claim_insert BEFORE INSERT ON mail_claimed BEGIN SELECT RAISE(ABORT, 'locked'); END");

        assertFalse(sqliteService.claimMail(player("Steve"), "m"));
        assertEquals(List.of("Alex"), sqlite.findRecord("m").orElseThrow().claimedPlayers());
    }

    @Test
    void failedReceiverListUpdateLeavesMailUnconsumed(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("mail.db");
        SqliteMailRepository sqlite = new SqliteMailRepository(Logger.getLogger("ClaimMailTest"), db);
        DefaultMailService sqliteService = new DefaultMailService(YamlConfiguration::new, sqlite, Runnable::run);
        sqlite.saveMail("m", mail("Steve;Alex", System.currentTimeMillis() + DAY));

        executeSql(db, "CREATE TRIGGER block_mail_update BEFORE UPDATE ON mail BEGIN SELECT RAISE(ABORT, 'locked'); END");

        assertFalse(sqliteService.claimMail(player("Steve"), "m"));
        assertEquals("Steve;Alex", sqlite.findRecord("m").orElseThrow().receiver());
    }

    private static void executeSql(Path db, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + db);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static Map<String, Object> mail(String receiver, long expireDate) {
        Map<String, Object> mail = new HashMap<>();
        mail.put("sender", "Sender");
        mail.put("receiver", receiver);
        mail.put("message", "hello");
        mail.put("sent-date", System.currentTimeMillis());
        mail.put("expire-date", expireDate);
        mail.put("active", true);
        return mail;
    }

    private static Player player(String name) {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getName")) {
                        return name;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
