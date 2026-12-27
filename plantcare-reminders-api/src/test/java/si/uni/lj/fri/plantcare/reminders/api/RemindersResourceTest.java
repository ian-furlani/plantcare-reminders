package si.uni.lj.fri.plantcare.reminders.api;

import static io.restassured.RestAssured.given;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.Claim;
import io.quarkus.test.security.oidc.OidcSecurity;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.services.RemindersService;

import java.time.OffsetDateTime;
import java.util.UUID;

@QuarkusTest
@TestSecurity(user = "test")
@OidcSecurity(claims = @Claim(key = "sub", value = RemindersResourceTest.TEST_USER))
public class RemindersResourceTest {

    static final String TEST_USER = "00000000-0000-0000-0000-000000000001";

    private static final UUID TEST_USER_ID = UUID.fromString(TEST_USER);
    private static final String PATH = "/v1/users/reminders/{id}";
    private static final String testEmail = "test@email.com";

    @Inject RemindersService service;

    @Test
    void usersReminderIsAccessible() {
        UUID id = UUID.randomUUID();
        service.createReminder(
                id,
                TEST_USER_ID,
                UUID.randomUUID(),
                "header",
                null,
                OffsetDateTime.now().plusDays(1),
                testEmail);

        Response response = given().get(PATH, id);
        assertEquals(200, response.statusCode()); // returned 200

        response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"completed\"}")
                        .patch(PATH, id);
        assertEquals(200, response.statusCode()); // returned 200
        assertEquals(
                "completed", response.jsonPath().getString("status")); // changed status correctly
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
                OffsetDateTime.now().plusDays(1),
                testEmail);

        Response response = given().get(PATH, id);
        assertEquals(404, response.statusCode()); // returned 404

        response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"completed\"}")
                        .patch(PATH, id);
        assertEquals(404, response.statusCode()); // returned 404
        assertEquals(
                ReminderStatus.IN_PROGRESS,
                service.getReminder(id, otherUser).status()); // didnt change status
    }

    @Test
    void testNoSuchReminderReturnsProblem() {
        Response response = given().get(PATH, UUID.randomUUID());

        assertEquals(404, response.statusCode());
        assertEquals("application/problem+json", response.contentType());
        assertEquals("404", response.jsonPath().getString("status"));
        assertEquals("Reminder not found", response.jsonPath().getString("title"));
    }

    @Test
    void testStatusUpdateAlreadyReturnsConflict() {
        UUID id = UUID.randomUUID();
        service.createReminder(
                id,
                TEST_USER_ID,
                UUID.randomUUID(),
                "header",
                null,
                OffsetDateTime.now().plusDays(1),
                testEmail);

        Response response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"completed\"}")
                        .patch(PATH, id);
        assertEquals(200, response.statusCode());

        response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"completed\"}")
                        .patch(PATH, id);
        assertEquals(409, response.statusCode());
        assertEquals("application/problem+json", response.contentType());
        assertEquals("409", response.jsonPath().getString("status"));
        assertEquals("Reminder status already changed", response.jsonPath().getString("title"));
    }

    @Test
    void testUnknownStatusReturnsBadRequest() {
        UUID id = UUID.randomUUID();
        service.createReminder(
                id,
                TEST_USER_ID,
                UUID.randomUUID(),
                "header",
                null,
                OffsetDateTime.now().plusDays(1),
                testEmail);

        Response response =
                given().contentType(ContentType.JSON)
                        .body("{\"status\":\"invalid-status\"}")
                        .patch(PATH, id);
        assertEquals(400, response.statusCode());
    }
}
