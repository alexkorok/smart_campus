package com.example.resource;

import com.example.dao.MockDatabase;
import com.example.exception.DataNotFoundException;
import com.example.exception.DuplicateResourceException;
import com.example.exception.InvalidInputException;
import com.example.exception.LinkedResourceNotFoundException;
import com.example.model.Room;
import com.example.model.Sensor;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    @GET
    public List<Sensor> getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors = new ArrayList<>(MockDatabase.SENSORS.values());
        if (type == null || type.trim().isEmpty()) {
            return sensors;
        }
        return sensors.stream()
                .filter(sensor -> sensor.getType() != null && sensor.getType().toLowerCase(Locale.ROOT).equals(type.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    @POST
    public Response addSensor(Sensor sensor, @Context UriInfo uriInfo) {
        if (sensor == null) {
            throw new InvalidInputException("Sensor payload is required.");
        }
        validateSensor(sensor);
        if (MockDatabase.SENSORS.containsKey(sensor.getId())) {
            throw new DuplicateResourceException("Sensor with ID " + sensor.getId() + " already exists.");
        }
        Room room = MockDatabase.ROOMS.get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException("Cannot create sensor because roomId " + sensor.getRoomId() + " does not exist.");
        }
        MockDatabase.SENSORS.put(sensor.getId(), sensor);
        if (!room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }
        MockDatabase.READINGS.putIfAbsent(sensor.getId(), Collections.synchronizedList(new ArrayList<>()));
        URI uri = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();
        return Response.created(uri).entity(sensor).build();
    }

    @GET
    @Path("/{sensorId}")
    public Sensor getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            throw new DataNotFoundException("Sensor with ID " + sensorId + " not found.");
        }
        return sensor;
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            throw new DataNotFoundException("Sensor with ID " + sensorId + " not found.");
        }
        return new SensorReadingResource(sensorId);
    }

    private void validateSensor(Sensor sensor) {
        if (isBlank(sensor.getId())) {
            throw new InvalidInputException("Sensor id is required.");
        }
        if (isBlank(sensor.getType())) {
            throw new InvalidInputException("Sensor type is required.");
        }
        if (isBlank(sensor.getStatus())) {
            throw new InvalidInputException("Sensor status is required.");
        }
        if (!"ACTIVE".equalsIgnoreCase(sensor.getStatus())
                && !"MAINTENANCE".equalsIgnoreCase(sensor.getStatus())
                && !"OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            throw new InvalidInputException("Sensor status must be ACTIVE, MAINTENANCE, or OFFLINE.");
        }
        if (isBlank(sensor.getRoomId())) {
            throw new InvalidInputException("Sensor roomId is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
