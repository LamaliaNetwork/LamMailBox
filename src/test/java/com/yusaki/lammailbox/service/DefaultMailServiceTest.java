package com.yusaki.lammailbox.service;

import com.yusaki.lammailbox.repository.MailRecord;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultMailServiceTest {
    private static final long HOUR = 3_600_000L;

    private final InMemoryMailRepository repository = new InMemoryMailRepository();
    private final DefaultMailService service = new DefaultMailService(YamlConfiguration::new, repository, Runnable::run);

    @Test
    void dueScheduledMailBecomesActiveAndIsDelivered() {
        long now = System.currentTimeMillis();
        repository.saveMail("due", scheduledMail("Steve", "Alex", now - HOUR));
        repository.saveMail("later", scheduledMail("Steve", "Bob", now + HOUR));

        List<MailDelivery> deliveries = service.schedulePendingMails();

        assertEquals(1, deliveries.size());
        MailDelivery delivery = deliveries.get(0);
        assertEquals("due", delivery.getMailId());
        assertEquals("Alex", delivery.getReceiverSpec());
        assertTrue(delivery.shouldNotifyNow());

        MailRecord due = repository.findRecord("due").orElseThrow();
        assertTrue(due.active());
        assertNull(due.scheduleDate());
        assertTrue(due.canBeClaimedBy("Alex"));

        MailRecord later = repository.findRecord("later").orElseThrow();
        assertFalse(later.active());
        assertEquals(now + HOUR, later.scheduleDate());
    }

    @Test
    void activatedMailIsNotDeliveredTwice() {
        repository.saveMail("due", scheduledMail("Steve", "Alex", System.currentTimeMillis() - HOUR));

        assertEquals(1, service.schedulePendingMails().size());
        assertEquals(0, service.schedulePendingMails().size());
    }

    private static Map<String, Object> scheduledMail(String sender, String receiver, long scheduleDate) {
        Map<String, Object> mail = new HashMap<>();
        mail.put("sender", sender);
        mail.put("receiver", receiver);
        mail.put("message", "hello");
        mail.put("sent-date", scheduleDate - HOUR);
        mail.put("schedule-date", scheduleDate);
        mail.put("expire-date", scheduleDate + 7 * 24 * HOUR);
        mail.put("active", false);
        return mail;
    }
}
