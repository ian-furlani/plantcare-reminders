package si.uni.lj.fri.plantcare.reminders.api.mappers;

import si.uni.lj.fri.plantcare.reminders.services.exceptions.NoSuchReminderException;
import si.uni.lj.fri.plantcare.reminders.model.Problem;

import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;

@Provider
public class NoSuchReminderMapper implements ExceptionMapper<NoSuchReminderException> {

    @Override
    public Response toResponse(NoSuchReminderException exception) {
        Response.Status status = Response.Status.NOT_FOUND;
        return Response
            .status(status)
            .type("application/problem+json")
            .entity(new Problem(status.getStatusCode(), "Reminder not found"))
            .build();
    }
}
