package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.services.RemindersService;

import io.smallrye.common.annotation.Blocking;
import io.vertx.core.json.JsonObject;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolationException;

@ApplicationScoped
public class ReminderConsumer {

    @Inject
    RemindersService service;

    @Inject
    Validator validator;

    @Incoming("reminders-requests")
    @Blocking
    public void process(JsonObject json) {
        CreateReminderMessage rm = json.mapTo(CreateReminderMessage.class);

        var violations = validator.validate(rm);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        service.createReminder(rm.id(), rm.userId(), rm.plantOwnershipId(), rm.header(), rm.body(), rm.validUntil(), rm.userEmail());
    }
    
}
