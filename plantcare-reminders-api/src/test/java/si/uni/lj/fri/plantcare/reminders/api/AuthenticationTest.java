package si.uni.lj.fri.plantcare.reminders.api;

import static io.restassured.RestAssured.given;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.Test;

import java.util.UUID;

@QuarkusTest
public class AuthenticationTest {

    private final UUID id = UUID.randomUUID();

    @Test
    void testListReminders() {
        Response response = given().get("/v1/users/reminders");
        assertEquals(401, response.statusCode());
    }

    @Test
    void testGetReminder() {
        Response response = given().get("/v1/users/reminders/{id}", id);
        assertEquals(401, response.statusCode());
    }

    @Test
    void testUpdateReminderStatus() {
        Response response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"completed\"}")
                        .patch("/v1/users/reminders/{id}", id);
    assertEquals(401, response.statusCode()); 
    }
}
