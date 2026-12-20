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
import java.util.HashMap;
import java.util.Map;

import io.quarkus.panache.common.Sort;

@ApplicationScoped
public class RemindersService {

    @Inject
    ReminderRepository reminders;

    public List<ReminderEntity> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status) {
        String query = "userId = :userId";
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        if (plantOwnershipId != null) {
            query += " and plantOwnershipId = :plantOwnershipId";
            params.put("plantOwnershipId", plantOwnershipId);
        }
        if (status != null) {
            query += " and status = :status";
            params.put("status", status);
        }
        return reminders.list(query, Sort.by("createdAt"), params);
    }

    public ReminderEntity getReminder(UUID id) {
        return reminders.findByIdOptional(id).orElseThrow(() -> new NoSuchElementException("Reminder not found: " + id));
    }

    @Transactional
    public ReminderEntity updateReminderStatus(UUID id, ReminderStatus status) {
        ReminderEntity reminder = getReminder(id);
        if (reminder.getStatus() != ReminderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reminder is already: " + reminder.getStatus());
        }
        reminder.setStatus(status);
        if (status != ReminderStatus.IN_PROGRESS) {
            reminder.setResolvesAt(OffsetDateTime.now());
        }
        return reminder;
    }
}
