package si.uni.lj.fri.plantcare.reminders.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Email;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CreateReminderMessage(
        @NotNull UUID id, 
        @NotNull UUID userId, 
        @NotNull UUID plantOwnershipId,
        @NotBlank @Size(max = 255) String header, 
        String body, 
        @NotNull @Future OffsetDateTime validUntil,
        @Email @Size(min = 1, max = 255) String userEmail) {}
