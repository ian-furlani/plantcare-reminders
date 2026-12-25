package si.uni.lj.fri.plantcare.reminders.api.mappers;

import si.uni.lj.fri.plantcare.reminders.services.exceptions.StatusAlreadyChangedException;
import si.uni.lj.fri.plantcare.reminders.model.Problem;

import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;

@Provider
public class StatusAlreadyChangedMapper implements ExceptionMapper<StatusAlreadyChangedException> {

    @Override
    public Response toResponse(StatusAlreadyChangedException exception) {
        Response.Status status = Response.Status.CONFLICT;
        return Response
            .status(status)
            .type("application/problem+json")
            .entity(new Problem(status.getStatusCode(), "Reminder status already changed"))
            .build();
    }
}
