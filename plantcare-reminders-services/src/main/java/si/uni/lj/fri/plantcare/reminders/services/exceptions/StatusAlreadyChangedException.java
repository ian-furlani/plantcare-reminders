package si.uni.lj.fri.plantcare.reminders.services.exceptions;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

public class StatusAlreadyChangedException extends RuntimeException {
    
    public StatusAlreadyChangedException(ReminderStatus status) {
        super("Reminder status is not IN_PROGRESS: " + status);
    }
}
