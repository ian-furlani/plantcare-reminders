package si.uni.lj.fri.plantcare.reminders.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

@ApplicationScoped
public class ReminderRepository implements PanacheRepositoryBase<ReminderEntity, UUID> {}
