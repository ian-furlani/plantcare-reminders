package si.uni.lj.fri.plantcare.reminders.api;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.junit.jupiter.api.Test;

import si.uni.lj.fri.plantcare.reminders.services.RemindersService;

import java.time.OffsetDateTime;
import java.util.UUID;

@QuarkusTest
public class ReminderConsumerTest {

    @Inject
    @Channel("reminders-test")
    Emitter<CreateReminderMessage> emitter;

    @Inject RemindersService service;

    @Test
    void testInvalidMessages() {
        UUID userId = UUID.randomUUID();
        CreateReminderMessage valid1 =
                new CreateReminderMessage(
                        UUID.randomUUID(),
                        userId,
                        UUID.randomUUID(),
                        "valid header",
                        "valid body",
                        OffsetDateTime.now().plusDays(1),
                        "test@example.com");
        CreateReminderMessage valid2 =
                new CreateReminderMessage(
                        UUID.randomUUID(),
                        userId,
                        UUID.randomUUID(),
                        "valid header 2",
                        null,
                        OffsetDateTime.now().plusDays(1),
                        null);
        CreateReminderMessage invalid =
                new CreateReminderMessage(
                        UUID.randomUUID(),
                        userId,
                        UUID.randomUUID(),
                        null,
                        "valid body",
                        OffsetDateTime.now().plusDays(1),
                        "test@example.com");

        emitter.send(valid1);
        emitter.send(valid1); // duplicate
        emitter.send(invalid); // invalid
        emitter.send(valid2);

        await().pollInSameThread()
                .until(() ->
                        service.listReminders(userId, null, null).stream()
                                .anyMatch(r -> r.id().equals(valid2.id())));

        assertEquals(2, service.listReminders(userId, null, null).size());
    }
}
