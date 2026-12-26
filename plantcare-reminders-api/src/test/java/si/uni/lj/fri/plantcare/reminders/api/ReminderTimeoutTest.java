package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.time.OffsetDateTime;

@QuarkusTest
public class ReminderTimeoutTest {
    
    @Inject
    RemindersService service;

    @Inject
    ReminderDao reminderDao;

    @Test
    void testReminderTimeout() {
        OffsetDateTime now = OffsetDateTime.now();
        String testEmail = "test@test";

        UUID expiredCompletedId = UUID.randomUUID();
        create(expiredCompletedId, ReminderStatus.COMPLETED, now.minusHours(1), testEmail);
        UUID expiredDismissedId = UUID.randomUUID();
        create(expiredDismissedId, ReminderStatus.DISMISSED, now.minusHours(1), testEmail);
        UUID expiredTimedoutId = UUID.randomUUID();
        create(expiredTimedoutId, ReminderStatus.TIMED_OUT, now.minusHours(1), testEmail);
        UUID expiredInProgressId = UUID.randomUUID();
        create(expiredInProgressId, ReminderStatus.IN_PROGRESS, now.minusHours(1), testEmail);
        UUID validCompletedId = UUID.randomUUID();
        create(validCompletedId, ReminderStatus.COMPLETED, now.plusHours(1), testEmail);
        UUID validDismissedId = UUID.randomUUID();
        create(validDismissedId, ReminderStatus.DISMISSED, now.plusHours(1), testEmail);
        UUID validTimedoutId = UUID.randomUUID();
        create(validTimedoutId, ReminderStatus.TIMED_OUT, now.plusHours(1), testEmail);
        UUID validInProgressId = UUID.randomUUID();
        create(validInProgressId, ReminderStatus.IN_PROGRESS, now.plusHours(1), testEmail);

        service.updateRemindersTimeout();

        assertEquals(ReminderStatus.COMPLETED, reminderDao.getReminder(expiredCompletedId).orElseThrow().status());
        assertEquals(ReminderStatus.DISMISSED, reminderDao.getReminder(expiredDismissedId).orElseThrow().status());
        assertEquals(ReminderStatus.TIMED_OUT, reminderDao.getReminder(expiredTimedoutId).orElseThrow().status());
        assertEquals(ReminderStatus.TIMED_OUT, reminderDao.getReminder(expiredInProgressId).orElseThrow().status());
        assertEquals(ReminderStatus.COMPLETED, reminderDao.getReminder(validCompletedId).orElseThrow().status());
        assertEquals(ReminderStatus.DISMISSED, reminderDao.getReminder(validDismissedId).orElseThrow().status());
        assertEquals(ReminderStatus.TIMED_OUT, reminderDao.getReminder(validTimedoutId).orElseThrow().status());
        assertEquals(ReminderStatus.IN_PROGRESS, reminderDao.getReminder(validInProgressId).orElseThrow().status());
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
