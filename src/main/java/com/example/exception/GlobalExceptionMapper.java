package com.example.exception;

import com.example.model.ApiError;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException) {
            Response original = ((WebApplicationException) exception).getResponse();
            int status = original != null ? original.getStatus() : Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
            String reason = original != null && original.getStatusInfo() != null
                    ? original.getStatusInfo().getReasonPhrase()
                    : "HTTP Error";
            ApiError error = new ApiError(
                    status,
                    reason,
                    "The request could not be processed.",
                    uriInfo != null ? uriInfo.getRequestUri().getPath() : "unknown",
                    System.currentTimeMillis());
            return Response.status(status).type(MediaType.APPLICATION_JSON).entity(error).build();
        }

        ApiError error = new ApiError(500, "Internal Server Error",
                "An unexpected error occurred. Please contact the API administrator.",
                uriInfo != null ? uriInfo.getRequestUri().getPath() : "unknown",
                System.currentTimeMillis());
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
