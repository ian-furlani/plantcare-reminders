package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.model.Reminder;
import si.uni.lj.fri.plantcare.reminders.model.UpdateReminder;
import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;

import java.util.List;
import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.Authenticated;

@Authenticated
public class RemindersResource implements RemindersApi {

    @Inject
    RemindersService service;

    @Inject
    JsonWebToken jwt;

    @Override
    public Reminder getReminder(UUID id) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        return toDto(service.getReminder(id, userId));
    }

    @Override
    public List<Reminder> listReminders(String status, UUID plantOwnershipId) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));

        ReminderStatus newStatus = null;
        if (status != null) {
            try {
                newStatus = ReminderStatus.valueOf(Reminder.StatusEnum.fromValue(status).name());
            } catch (Exception e) {
                throw new BadRequestException("Unknown status: " + status);
            }
        }
        return service.listReminders(userId, plantOwnershipId, newStatus).stream().map(r -> toDto(r)).toList();
    }

    @Override
    public Reminder updateReminderStatus(UUID id, UpdateReminder updateReminder) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));

        ReminderStatus newStatus = ReminderStatus.valueOf(updateReminder.getStatus().name());
        return toDto(service.updateReminderStatus(id, userId, newStatus));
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
