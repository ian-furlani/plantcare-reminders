package si.uni.lj.fri.plantcare.reminders.persistence;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.time.OffsetDateTime;

public interface ReminderDao {
    
    Optional<Reminder> getReminder(UUID id);

    List<Reminder> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status);

    Optional<Reminder> updateReminderStatus(UUID id, ReminderStatus status, OffsetDateTime resolvedAt);

    Reminder createReminder(Reminder r);
}
