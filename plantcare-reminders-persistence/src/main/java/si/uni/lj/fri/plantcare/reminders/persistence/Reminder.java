package si.uni.lj.fri.plantcare.reminders.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Reminder(
        UUID id,
        UUID userId,
        UUID plantOwnershipId,
        String header,
        String body, 
        ReminderStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime validUntil,
        OffsetDateTime resolvedAt,
        String userEmail,
        OffsetDateTime emailedAt
        ) {}
