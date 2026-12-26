package si.uni.lj.fri.plantcare.reminders.persistence;

import jakarta.inject.Inject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import io.quarkus.panache.common.Sort;

@ApplicationScoped
public class JpaReminderDao implements ReminderDao {

    @Inject
    ReminderRepository repo;

    @Override
    public List<Reminder> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status) {
        String query = "userId = :userId";
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        if (plantOwnershipId != null) {
            query += " and plantOwnershipId = :plantOwnershipId";
            params.put("plantOwnershipId", plantOwnershipId);
        }
        if (status != null) {
            query += " and status = :status";
            params.put("status", status);
        }
        return repo.list(query, Sort.by("createdAt"), params).stream().map(re -> re.toDomain()).toList();
    }

    @Override
    public Optional<Reminder> getReminder(UUID id) {
        return repo.findByIdOptional(id).map(re -> re.toDomain());
    }

    @Override
    public Optional<Reminder> getReminder(UUID id, UUID userId) {
        return repo.find("id = ?1 and userId = ?2", id, userId)
            .firstResultOptional()
            .map(re -> re.toDomain());
    }

    @Override
    @Transactional
    public Optional<Reminder> updateReminderStatus(UUID id, UUID userId, ReminderStatus status, OffsetDateTime resolvedAt) {
        Optional<ReminderEntity> ore = repo.find("id = ?1 and userId = ?2", id, userId).firstResultOptional();
        if (ore.isEmpty()) {
            return Optional.empty();
        }
        ReminderEntity re = ore.orElseThrow();
        re.setStatus(status);
        re.setResolvedAt(resolvedAt);
        return Optional.of(re.toDomain());
    }

    @Override
    @Transactional
    public Reminder createReminder(Reminder r) {
        ReminderEntity re = ReminderEntity.fromDomain(r);
        repo.persist(re);
        return r;
    }

    @Override
    @Transactional
    public void updateRemindersTimeout() {
         repo.update("status = ?1, resolvedAt = ?2 where status = ?3 and validUntil < ?4", ReminderStatus.TIMED_OUT, OffsetDateTime.now(), ReminderStatus.IN_PROGRESS, OffsetDateTime.now());
    }

    @Override
    @Transactional
    public void updateEmailed(UUID id) {
        repo.update("emailedAt = ?1 where id = ?2", OffsetDateTime.now(), id);
    }

    @Override
    public List<Reminder> listRemindersToEmail() {
        return repo.list("userEmail is not null and emailedAt is null and status = ?1 and validUntil > ?2", 
                ReminderStatus.IN_PROGRESS, OffsetDateTime.now())
            .stream().map(re -> re.toDomain()).toList();
    }
}
