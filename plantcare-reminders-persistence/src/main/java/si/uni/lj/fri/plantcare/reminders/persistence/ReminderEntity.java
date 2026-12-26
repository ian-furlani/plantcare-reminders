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

    @Column(nullable = true, name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @Column(nullable = true, name = "user_email")
    private String userEmail;
    
    @Column(nullable = true, name = "emailed_at")
    private OffsetDateTime emailedAt;

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getPlantOwnershipId() {
        return plantOwnershipId;
    }
    public void setPlantOwnershipId(UUID plantOwnershipId) {
        this.plantOwnershipId = plantOwnershipId;
    }

    public String getHeader() {
        return header;
    }
    public void setHeader(String header) {
        this.header = header;
    }

    public String getBody() {
        return body;
    }
    public void setBody(String body) {
        this.body = body;
    }

    public ReminderStatus getStatus() {
        return status;
    }    
    public void setStatus(ReminderStatus status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getValidUntil() {
        return validUntil;
    }
    public void setValidUntil(OffsetDateTime validUntil) {
        this.validUntil = validUntil;
    }

    public OffsetDateTime getResolvedAt() {
        return resolvedAt;
    }
    public void setResolvedAt(OffsetDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getUserEmail() {
        return userEmail;
    }
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public OffsetDateTime getEmailedAt() {
        return emailedAt;
    }
    public void setEmailedAt(OffsetDateTime emailedAt) {
        this.emailedAt = emailedAt;
    }

    static ReminderEntity fromDomain(Reminder r) {
        ReminderEntity re = new ReminderEntity();
        re.id = r.id();
        re.userId = r.userId();
        re.plantOwnershipId = r.plantOwnershipId();
        re.createdAt = r.createdAt();
        re.userEmail = r.userEmail();
        re.map(r);
        return re;
    }

    void map(Reminder r) {
        header = r.header();
        body = r.body();
        status = r.status();
        validUntil = r.validUntil();
        resolvedAt = r.resolvedAt();
        emailedAt = r.emailedAt();
    }

    Reminder toDomain() {
        return new Reminder(id, userId, plantOwnershipId, header, body, status, createdAt, validUntil, resolvedAt, userEmail, emailedAt);
    }
}
