package si.uni.lj.fri.plantcare.reminders.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.quarkus.scheduler.Scheduled;
import io.quarkus.mailer.Mailer;
import io.quarkus.mailer.Mail;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;
import si.uni.lj.fri.plantcare.reminders.services.exceptions.NoSuchReminderException;
import si.uni.lj.fri.plantcare.reminders.services.exceptions.StatusAlreadyChangedException;

import java.util.UUID;
import java.util.List;
import java.time.OffsetDateTime;
import java.util.Optional;

@ApplicationScoped
public class RemindersService {

    @Inject
    ReminderDao reminderDao;

    @Inject
    Mailer mailer;


    public List<Reminder> listReminders(UUID userId, UUID plantOwnershipId, ReminderStatus status) {
        return reminderDao.listReminders(userId, plantOwnershipId, status);
    }

    public Reminder getReminder(UUID id, UUID userId) {
        return reminderDao.getReminder(id, userId).orElseThrow(() -> new NoSuchReminderException(id, userId));
    }

    @Transactional
    public Reminder updateReminderStatus(UUID id, UUID userId, ReminderStatus status) {
        Reminder reminder = getReminder(id, userId);
        if (reminder.status() != ReminderStatus.IN_PROGRESS) {
            throw new StatusAlreadyChangedException(reminder.status());
        }
        if (reminder.validUntil().isBefore(OffsetDateTime.now())) {
            throw new StatusAlreadyChangedException(ReminderStatus.TIMED_OUT);
        }
        return reminderDao.updateReminderStatus(id, userId, status, OffsetDateTime.now()).orElseThrow(() -> new NoSuchReminderException(id, userId));
    }

    @Transactional
    public Reminder createReminder(UUID id, UUID userId, UUID plantOwnershipId, String header, String body, OffsetDateTime validUntil, String userEmail) {
        
        Optional<Reminder> checkReminder = reminderDao.getReminder(id);
        if (!checkReminder.isEmpty()) {
            return checkReminder.get();
        }

        Reminder r = new Reminder(
                id,
                userId,
                plantOwnershipId, 
                header, 
                body, 
                ReminderStatus.IN_PROGRESS,
                OffsetDateTime.now(),
                validUntil,
                null,
                userEmail,
                null
                );
        return reminderDao.createReminder(r);
    }

    @Transactional
    @Scheduled(every = "1m")
    public void updateRemindersTimeout() {
        reminderDao.updateRemindersTimeout();
    }

    @Scheduled(every = "1m", concurrentExecution = Scheduled.ConcurrentExecution.SKIP) // if previous still going skip next
    public void sendEmails() {
        List<Reminder> reminders = reminderDao.listRemindersToEmail();
        for (Reminder r : reminders) {
            try {
                String body = r.body();
                if (body == null) {
                    body = "";
                }
                mailer.send(Mail.withText(r.userEmail(), r.header(), body));
                reminderDao.updateEmailed(r.id()); // mark as sent
            } catch (Exception e) {
                System.err.printf("Failed to send reminder %s to email %s; %s%n", r.id(), r.userEmail(), e);
            }
        }
    }
}
