package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.model.Reminder;
import si.uni.lj.fri.plantcare.reminders.model.UpdateReminder;
import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.UUID;
import java.util.NoSuchElementException;

public class RemindersResource implements RemindersApi {

    @Inject
    RemindersService reminders;

    // mock user id
    public static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Override
    public Reminder getReminder(UUID id) {
        try {
            return toDto(reminders.getReminder(id, USER_ID));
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
        return reminders.listReminders(USER_ID, plantOwnershipId, newStatus).stream().map(r -> toDto(r)).toList();
    }

    @Override
    public Reminder updateReminderStatus(UUID id, UpdateReminder updateReminder) {
        ReminderStatus newStatus = ReminderStatus.valueOf(updateReminder.getStatus().name());
        try {
            return toDto(reminders.updateReminderStatus(id, USER_ID, newStatus));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        } catch (IllegalStateException e) {
            throw new ClientErrorException(e.getMessage(), Response.Status.CONFLICT, e);
        }
    }

    private static Reminder toDto(si.uni.lj.fri.plantcare.reminders.persistence.Reminder reminder) {
        Reminder dto = new Reminder(
                    reminder.id(),
                    reminder.plantOwnershipId(),
                    reminder.header(),
                    Reminder.StatusEnum.valueOf(reminder.status().name()),
                    reminder.createdAt(),
                    reminder.validUntil()
                );
        dto.setBody(reminder.body());
        dto.setResolvedAt(reminder.resolvedAt());
        return dto;
    }
}
