package si.uni.lj.fri.plantcare.reminders.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;

import java.util.UUID;
import java.util.List;
import java.util.NoSuchElementException;
import java.time.OffsetDateTime;


@ApplicationScoped
public class RemindersService {

    @Inject
    ReminderDao reminderDao;

    public List<Reminder> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status) {
        return reminderDao.listReminders(userId, plantOwnershipId, status);
    }

    public Reminder getReminder(UUID id) {
        return reminderDao.getReminder(id).orElseThrow(() -> new NoSuchElementException("Reminder not found: " + id));
    }

    @Transactional
    public Reminder updateReminderStatus(UUID id, ReminderStatus status) {
        Reminder reminder = getReminder(id);
        if (reminder.status() != ReminderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reminder is already: " + reminder.status());
        } 
        return reminderDao.updateReminderStatus(id, status, OffsetDateTime.now()).orElseThrow();
    }

    @Transactional
    public Reminder createReminder(UUID userId, UUID plantOwnershipId, String header, String body, OffsetDateTime validUntil) {
        Reminder r = new Reminder(
                UUID.randomUUID(),
                userId,
                plantOwnershipId, 
                header, 
                body, 
                ReminderStatus.IN_PROGRESS,
                OffsetDateTime.now(),
                validUntil,
                null
                );
        return reminderDao.createReminder(r);
    }
}
