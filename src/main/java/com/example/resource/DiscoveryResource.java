package com.example.resource;

import java.util.LinkedHashMap;
import java.util.Arrays;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/")
public class DiscoveryResource {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> discover() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", "Smart Campus REST API");
        response.put("version", "v1");
        response.put("basePath", "/api/v1");

        Map<String, String> admin = new LinkedHashMap<>();
        admin.put("owner", "Smart Campus Administration");
        admin.put("contactEmail", "smartcampus-admin@westminster.ac.uk");
        admin.put("support", "Coursework demonstration environment");
        response.put("admin", admin);

        Map<String, Object> resources = new LinkedHashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");
        resources.put("sensorReadings", "/api/v1/sensors/{sensorId}/readings");
        response.put("resources", resources);

        Map<String, Object> links = new LinkedHashMap<>();
        links.put("self", "/api/v1");
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        links.put("readingsTemplate", "/api/v1/sensors/{sensorId}/readings");
        links.put("demoUnexpectedError", "/api/v1/debug/failure");
        response.put("links", links);

        response.put("features", Arrays.asList(
                "room management",
                "sensor management",
                "sensor type filtering",
                "historical sensor readings",
                "custom exception mapping",
                "request/response logging"));
        return response;
    }
}
