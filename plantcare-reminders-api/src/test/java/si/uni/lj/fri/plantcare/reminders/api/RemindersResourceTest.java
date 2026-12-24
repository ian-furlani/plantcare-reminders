package si.uni.lj.fri.plantcare.reminders.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static io.restassured.RestAssured.given;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import si.uni.lj.fri.plantcare.reminders.services.RemindersService;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

@QuarkusTest
public class RemindersResourceTest {

  private static final String PATH = "/v1/users/reminders/{id}";

  @Inject RemindersService service;

  @Test
  void usersReminderIsAccessible() {
    UUID id = UUID.randomUUID();
    service.createReminder(
        id,
        RemindersResource.USER_ID,
        UUID.randomUUID(),
        "header",
        null,
        OffsetDateTime.now().plusDays(1));

    Response response = given().get(PATH, id);
    assertEquals(200, response.statusCode()); // returned 200

    response = given().contentType(ContentType.JSON).body("{\"status\":\"completed\"}").patch(PATH, id);
    assertEquals(200, response.statusCode()); // returned 200
    assertEquals("completed", response.jsonPath().getString("status")); // changed status correctly
  }

    @Test
    void otherUsersReminderNotAccessible() {
        UUID id = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();
        service.createReminder(
                id, 
                otherUser,
                UUID.randomUUID(),
                "header",
                null,
                OffsetDateTime.now().plusDays(1));
        
        Response response = given().get(PATH, id);
        assertEquals(404, response.statusCode()); // returned 404
        
        response = given().contentType(ContentType.JSON).body("{\"status\":\"completed\"}").patch(PATH, id);
        assertEquals(404, response.statusCode()); // returned 404
        assertEquals(ReminderStatus.IN_PROGRESS, service.getReminder(id, otherUser).status()); // didnt change status
    }
}
