package si.uni.lj.fri.plantcare.reminders.services.exceptions;

import java.util.UUID;

public class NoSuchReminderException extends RuntimeException {

    public NoSuchReminderException(UUID id, UUID userId) {
        super("Reminder with id {" + id + "} under user {" + userId + "} not found.");
    } 
}
