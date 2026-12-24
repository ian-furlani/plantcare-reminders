package si.uni.lj.fri.plantcare.reminders.api;

import si.uni.lj.fri.plantcare.reminders.services.RemindersService;

import io.smallrye.common.annotation.Blocking;
import io.vertx.core.json.JsonObject;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ReminderConsumer {

    @Inject
    RemindersService service;

    @Incoming("reminders-requests")
    @Blocking
    public void process(JsonObject json) {
        CreateReminderMessage rm = json.mapTo(CreateReminderMessage.class);
        service.createReminder(rm.id(), rm.userId(), rm.plantOwnershipId(), rm.header(), rm.body(), rm.validUntil());
    }
    
}
