package com.example.resource;

import com.example.dao.MockDatabase;
import com.example.exception.DataNotFoundException;
import com.example.exception.DuplicateResourceException;
import com.example.exception.InvalidInputException;
import com.example.exception.RoomNotEmptyException;
import com.example.model.Room;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    @GET
    public List<Room> getAllRooms() {
        return new ArrayList<>(MockDatabase.ROOMS.values());
    }

    @POST
    public Response addRoom(Room room, @Context UriInfo uriInfo) {
        if (room == null) {
            throw new InvalidInputException("Room payload is required.");
        }
        validateRoom(room);
        if (MockDatabase.ROOMS.containsKey(room.getId())) {
            throw new DuplicateResourceException("Room with ID " + room.getId() + " already exists.");
        }
        room.setSensorIds(room.getSensorIds() == null ? new ArrayList<String>() : room.getSensorIds());
        MockDatabase.ROOMS.put(room.getId(), room);
        URI uri = uriInfo.getAbsolutePathBuilder().path(room.getId()).build();
        return Response.created(uri).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Room getRoomById(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        if (room == null) {
            throw new DataNotFoundException("Room with ID " + roomId + " not found.");
        }
        return room;
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        if (room == null) {
            throw new DataNotFoundException("Room with ID " + roomId + " not found.");
        }
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room " + roomId + " cannot be deleted because sensors are still assigned to it.");
        }
        MockDatabase.ROOMS.remove(roomId);
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Room deleted successfully.");
        response.put("roomId", roomId);
        return Response.ok(response).build();
    }

    private void validateRoom(Room room) {
        if (isBlank(room.getId())) {
            throw new InvalidInputException("Room id is required.");
        }
        if (isBlank(room.getName())) {
            throw new InvalidInputException("Room name is required.");
        }
        if (room.getCapacity() <= 0) {
            throw new InvalidInputException("Room capacity must be greater than 0.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
