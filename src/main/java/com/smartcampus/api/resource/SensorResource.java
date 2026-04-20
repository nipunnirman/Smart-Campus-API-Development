package com.smartcampus.api.resource;

import com.smartcampus.api.exception.LinkedResourceNotFoundException;
import com.smartcampus.api.model.ApiError;
import com.smartcampus.api.model.Room;
import com.smartcampus.api.model.Sensor;
import com.smartcampus.api.store.InMemoryStore;
import com.smartcampus.api.store.SensorStore;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {
    private final Map<String, Room> rooms = InMemoryStore.rooms();
    private final Map<String, Sensor> sensors = SensorStore.sensors();

    @GET
    public List<Sensor> getAllSensors(@QueryParam("type") String type) {
        List<Sensor> allSensors = new ArrayList<>(sensors.values());
        if (type == null || type.trim().isEmpty()) {
            return allSensors;
        }
        return allSensors.stream()
                .filter(sensor -> type.equalsIgnoreCase(sensor.getType()))
                .collect(Collectors.toList());
    }

    @POST
    public Response createSensor(Sensor sensor, @jakarta.ws.rs.core.Context UriInfo uriInfo) {
        if (sensor == null || isBlank(sensor.getId()) || isBlank(sensor.getType()) || isBlank(sensor.getRoomId())) {
            ApiError error = new ApiError("INVALID_SENSOR", "id, type and roomId are required");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        Room room = rooms.get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException("Room not found for roomId: " + sensor.getRoomId());
        }

        if (sensors.containsKey(sensor.getId())) {
            ApiError error = new ApiError("SENSOR_EXISTS", "Sensor with this id already exists");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }

        sensors.put(sensor.getId(), sensor);
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        room.getSensorIds().add(sensor.getId());

        URI location = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();
        return Response.created(location).entity(sensor).build();
    }

    @Path("{sensorId}/readings")
    public SensorReadingResource readings(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId, sensors, SensorStore.readings());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
