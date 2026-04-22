package com.example.exception;

import com.example.model.ApiError;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class DataNotFoundExceptionMapper implements ExceptionMapper<DataNotFoundException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(DataNotFoundException exception) {
        ApiError error = new ApiError(404, "Not Found", exception.getMessage(),
                uriInfo != null ? uriInfo.getRequestUri().getPath() : "unknown", System.currentTimeMillis());
        return Response.status(Response.Status.NOT_FOUND).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
