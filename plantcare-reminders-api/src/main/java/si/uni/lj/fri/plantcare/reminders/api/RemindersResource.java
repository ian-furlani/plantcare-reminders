package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.model.Reminder;
import si.uni.lj.fri.plantcare.reminders.model.UpdateReminder;
import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderEntity;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import java.util.NoSuchElementException;

public class RemindersResource implements RemindersApi {

    @Inject
    RemindersService reminders;

    // mock user id
    UUID userId = UUID.randomUUID();

    @Override
    public Reminder getReminder(UUID id) {
        try {
            return toDto(reminders.getReminder(id));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public List<Reminder> listReminders(String status, UUID plantOwnershipId) {
        ReminderStatus newStatus = null;
        if (status != null) {
            try {
                newStatus = ReminderStatus.valueOf(Reminder.StatusEnum.fromValue(status).name());
            } catch (Exception e) {
                throw new BadRequestException("Unknown status: " + status);
            }
        }
        List<ReminderEntity> listOfEntities = reminders.listReminders(userId, plantOwnershipId, newStatus);
        List<Reminder> listOfReminders = new ArrayList<>();
        for (ReminderEntity re : listOfEntities) {
            listOfReminders.add(toDto(re));
        }
        return listOfReminders;
    }

    @Override
    public Reminder updateReminderStatus(UUID id, UpdateReminder updateReminder) {
        ReminderStatus newStatus = ReminderStatus.valueOf(updateReminder.getStatus().name());
        try {
            return toDto(reminders.updateReminderStatus(id, newStatus));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        } catch (IllegalStateException e) {
            throw new ClientErrorException(e.getMessage(), Response.Status.CONFLICT, e);
        }
    }

    private static Reminder toDto(ReminderEntity reminder) {
        Reminder newReminder = new Reminder(
                    reminder.getId(),
                    reminder.getPlantOwnershipId(),
                    reminder.getHeader(),
                    Reminder.StatusEnum.valueOf(reminder.getStatus().name()),
                    reminder.getCreatedAt(),
                    reminder.getValidUntil()
                );
        newReminder.setBody(reminder.getBody());
        newReminder.setResolvedAt(reminder.getResolvedAt());
        return newReminder;
    }
}
