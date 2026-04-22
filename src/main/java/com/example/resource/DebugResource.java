package com.example.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;

@Path("/debug")
public class DebugResource {
    @GET
    @Path("/failure")
    public String triggerFailure() {
        throw new RuntimeException("Demonstration failure");
    }
}
