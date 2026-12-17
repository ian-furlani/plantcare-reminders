package si.uni.lj.fri.plantcare.reminders.persistence;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "reminders")
public class ReminderEntity {
    @Id
    private UUID id;
    
    @Column(nullable = false, name = "user_id")
    private UUID userId;

    @Column(nullable = false, name = "plant_ownership_id")
    private UUID plantOwnershipId;

    @Column(nullable = false, name = "header")
    private String header;

    @Column(nullable = true, name = "body", columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "status")
    private ReminderStatus status;

    @Column(nullable = false, name = "created_at")
    private OffsetDateTime createdAt;

    @Column(nullable = false, name = "valid_until")
    private OffsetDateTime validUntil;

    @Column(nullable = true, name = "completed_at")
    private OffsetDateTime completedAt;
}
