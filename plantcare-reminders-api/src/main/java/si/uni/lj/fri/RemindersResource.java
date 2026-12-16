package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.model.Reminder;
import si.uni.lj.fri.plantcare.reminders.model.UpdateReminder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class RemindersResource implements RemindersApi {
    @Override
    public Reminder getReminder(UUID reminderId) {
        return new Reminder(
                reminderId,
                UUID.randomUUID(),
                "Reminder header",
                Reminder.StatusEnum.IN_PROGRESS,
                OffsetDateTime.now(),
                OffsetDateTime.now().plusDays(1)
        );
    }

    @Override
    public List<Reminder> getReminders(String status, UUID plantId) {
        return List.of(
                new Reminder(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    "Reminder header 1",
                    Reminder.StatusEnum.IN_PROGRESS,
                    OffsetDateTime.now(),
                    OffsetDateTime.now().plusDays(1)
                ),
               new Reminder(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    "Reminder header 2",
                    Reminder.StatusEnum.IN_PROGRESS,
                    OffsetDateTime.now(),
                    OffsetDateTime.now().plusDays(1)
                )
        );
    }

    @Override
    public Reminder updateReminderStatus(UUID reminderId, UpdateReminder updateReminder) {
        return new Reminder( 
                reminderId,
                UUID.randomUUID(),
                "Reminder header",
                Reminder.StatusEnum.fromValue(updateReminder.getStatus().value()),
                OffsetDateTime.now(),
                OffsetDateTime.now().plusDays(1)
        );
    }
}
