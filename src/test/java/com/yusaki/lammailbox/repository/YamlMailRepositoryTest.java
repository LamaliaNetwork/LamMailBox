package com.yusaki.lammailbox.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class YamlMailRepositoryTest {
    private static final long DAY = 86_400_000L;

    @TempDir
    Path dir;

    @Test
    void singleReceiverMatchesIgnoringCase() {
        YamlMailRepository repository = repository();
        repository.saveMail("m", mail("Steve", System.currentTimeMillis() + DAY));

        assertEquals(List.of("m"), repository.listActiveMailIdsFor("steve"));
        assertEquals(1, repository.countActiveMailFor("STEVE"));
        assertEquals(List.of(), repository.listActiveMailIdsFor("Alex"));
    }

    @Test
    void receiverListMatchesIgnoringCase() {
        YamlMailRepository repository = repository();
        repository.saveMail("m", mail("Steve;Alex", System.currentTimeMillis() + DAY));

        assertEquals(List.of("m"), repository.listActiveMailIdsFor("steve"));
        assertEquals(List.of("m"), repository.listActiveMailIdsFor("ALEX"));
        assertEquals(List.of(), repository.listActiveMailIdsFor("Bob"));
    }

    @Test
    void broadcastMailSkipsAlreadyClaimedPlayersIgnoringCase() {
        YamlMailRepository repository = repository();
        long future = System.currentTimeMillis() + DAY;

        Map<String, Object> claimed = mail("all", future);
        claimed.put("claimed-players", List.of("Steve"));
        repository.saveMail("claimed", claimed);
        repository.saveMail("upper", mail("ALL", future));

        assertEquals(List.of("upper"), repository.listActiveMailIdsFor("Steve"));
        assertEquals(List.of("upper"), repository.listActiveMailIdsFor("steve"));
        assertEquals(List.of("claimed", "upper"), repository.listActiveMailIdsFor("Alex"));
    }

    @Test
    void inactiveMailIsExcluded() {
        YamlMailRepository repository = repository();
        Map<String, Object> scheduled = mail("Alex", System.currentTimeMillis() + DAY);
        scheduled.put("active", false);
        repository.saveMail("scheduled", scheduled);

        assertEquals(List.of(), repository.listActiveMailIdsFor("Alex"));
        assertEquals(0, repository.countActiveMailFor("Alex"));
    }

    @Test
    void expiredMailIsExcluded() {
        YamlMailRepository repository = repository();
        long now = System.currentTimeMillis();
        repository.saveMail("expired", mail("Alex", now - 1));
        repository.saveMail("live", mail("Alex", now + DAY));

        assertEquals(List.of("live"), repository.listActiveMailIdsFor("Alex"));
        assertEquals(1, repository.countActiveMailFor("Alex"));
    }

    private YamlMailRepository repository() {
        return new YamlMailRepository(Logger.getLogger("YamlMailRepositoryTest"), dir.resolve("database.yml").toFile());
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
}
