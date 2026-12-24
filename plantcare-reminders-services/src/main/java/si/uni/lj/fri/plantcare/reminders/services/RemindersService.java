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
import java.util.Optional;

@ApplicationScoped
public class RemindersService {

    @Inject
    ReminderDao reminderDao;

    public List<Reminder> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status) {
        return reminderDao.listReminders(userId, plantOwnershipId, status);
    }

    public Reminder getReminder(UUID id, UUID userId) {
        return reminderDao.getReminder(id, userId).orElseThrow(() -> new NoSuchElementException("Reminder not found: " + id));
    }

    @Transactional
    public Reminder updateReminderStatus(UUID id, UUID userId, ReminderStatus status) {
        Reminder reminder = getReminder(id, userId);
        if (reminder.status() != ReminderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reminder is already: " + reminder.status());
        } 
        return reminderDao.updateReminderStatus(id, userId, status, OffsetDateTime.now()).orElseThrow();
    }

    @Transactional
    public Reminder createReminder(UUID id, UUID userId, UUID plantOwnershipId, String header, String body, OffsetDateTime validUntil) {
        
        Optional<Reminder> checkReminder = reminderDao.getReminder(id);
        if (!checkReminder.isEmpty()) {
            return checkReminder.get();
        }

        Reminder r = new Reminder(
                id,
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
