package si.uni.lj.fri.plantcare.reminders.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderEntity;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderRepository;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;
import java.util.NoSuchElementException;
import java.lang.IllegalStateException;

@ApplicationScoped
public class RemindersService {

    @Inject
    ReminderRepository reminders;

    public List<ReminderEntity> listReminders(UUID userId) {
        return reminders.list("userId", userId);
    }

    public ReminderEntity getReminder(UUID id) {
        return reminders.findByIdOptional(id).orElseThrow(() -> new NoSuchElementException("Reminder not found: " + id));
    }

    @Transactional
    public ReminderEntity updateReminder(UUID id, ReminderStatus status) {
        ReminderEntity reminder = getReminder(id);
        if (reminder.getStatus() != ReminderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reminder is already: " + reminder.getStatus());
        }
        reminder.setStatus(status);
        if (status != ReminderStatus.IN_PROGRESS) {
            reminder.setCompletedAt(OffsetDateTime.now());
        }
        return reminder;
    }
    
}
