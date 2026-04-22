package com.example.exception;

import com.example.model.ApiError;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        ApiError error = new ApiError(422, "Unprocessable Entity", exception.getMessage(),
                uriInfo != null ? uriInfo.getRequestUri().getPath() : "unknown", System.currentTimeMillis());
        return Response.status(422).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
