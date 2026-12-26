package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.mailer.MockMailbox;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.time.OffsetDateTime;

@QuarkusTest
public class SendEmailsTest {
    
    @Inject
    RemindersService service;

    @Inject
    ReminderDao reminderDao;

    @Inject
    MockMailbox mailbox;

    @Test
    void testSendEmails() {
        UUID validId1 = UUID.randomUUID();
        create(validId1, ReminderStatus.IN_PROGRESS, OffsetDateTime.now().plusDays(1), "test1@example.com");
        UUID validId2 = UUID.randomUUID();
        create(validId2, ReminderStatus.IN_PROGRESS, OffsetDateTime.now().plusDays(1), "test2@example.com");
        UUID invalidId1 = UUID.randomUUID();
        create(invalidId1, ReminderStatus.COMPLETED, OffsetDateTime.now().plusDays(1), "test3@example.com"); // wrong status
        UUID invalidId2 = UUID.randomUUID();
        create(invalidId2, ReminderStatus.IN_PROGRESS, OffsetDateTime.now().minusDays(1), "test4@example.com"); // expired

        service.sendEmails();
        service.sendEmails();

        assertEquals(1, mailbox.getMailsSentTo("test1@example.com").size());
        assertEquals(1, mailbox.getMailsSentTo("test2@example.com").size());
        assertEquals(0, mailbox.getMailsSentTo("test3@example.com").size());
        assertEquals(0, mailbox.getMailsSentTo("test4@example.com").size());
    }

    private void create(UUID id, ReminderStatus status, OffsetDateTime validUntil, String userEmail) {
        reminderDao.createReminder(new Reminder(
            id,
            UUID.randomUUID(),
            UUID.randomUUID(),
            "header",
            null,
            status,
            OffsetDateTime.now(),
            validUntil,
            null,
            userEmail,
            null
        ));
    }
}
