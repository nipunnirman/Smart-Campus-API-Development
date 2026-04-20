package com.smartcampus.api.resource;

import com.smartcampus.api.exception.SensorUnavailableException;
import com.smartcampus.api.model.ApiError;
import com.smartcampus.api.model.Sensor;
import com.smartcampus.api.model.SensorReading;
import com.smartcampus.api.store.SensorStore;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {
    private final String sensorId;
    private final Map<String, Sensor> sensors;
    private final Map<String, List<SensorReading>> readings;

    public SensorReadingResource(String sensorId, Map<String, Sensor> sensors, Map<String, List<SensorReading>> readings) {
        this.sensorId = sensorId;
        this.sensors = sensors;
        this.readings = readings;
    }

    @GET
    public List<SensorReading> getReadings() {
        ensureSensorExists();
        return new ArrayList<>(readings.computeIfAbsent(sensorId, key -> new ArrayList<>()));
    }

    @POST
    public Response addReading(SensorReading reading, @jakarta.ws.rs.core.Context UriInfo uriInfo) {
        Sensor sensor = ensureSensorExists();
        if (sensor.getStatus() != null && "MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is under maintenance and cannot accept readings");
        }

        if (reading == null) {
            ApiError error = new ApiError("INVALID_READING", "reading payload is required");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        SensorReading storedReading = new SensorReading(
                UUID.randomUUID().toString(),
                reading.getTimestamp() > 0 ? reading.getTimestamp() : System.currentTimeMillis(),
                reading.getValue()
        );

        List<SensorReading> sensorReadings = readings.computeIfAbsent(sensorId, key -> new ArrayList<>());
        sensorReadings.add(storedReading);
        sensor.setCurrentValue(storedReading.getValue());

        URI location = uriInfo.getAbsolutePathBuilder().path(storedReading.getId()).build();
        return Response.created(location).entity(storedReading).build();
    }

    private Sensor ensureSensorExists() {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return sensor;
    }
}
