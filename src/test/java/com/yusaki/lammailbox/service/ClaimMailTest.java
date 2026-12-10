package com.yusaki.lammailbox.service;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
