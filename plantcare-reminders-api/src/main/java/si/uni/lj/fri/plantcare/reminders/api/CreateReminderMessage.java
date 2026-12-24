package si.uni.lj.fri.plantcare.reminders.api;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CreateReminderMessage(
        UUID id, 
        UUID userId, 
        UUID plantOwnershipId,
        String header, 
        String body, 
        OffsetDateTime validUntil) {}
