package com.smartcampus.api.store;

import com.smartcampus.api.model.Sensor;
import com.smartcampus.api.model.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SensorStore {
    private static final Map<String, Sensor> SENSORS = new ConcurrentHashMap<>();
    private static final Map<String, List<SensorReading>> READINGS = new ConcurrentHashMap<>();

    private SensorStore() {
    }

    public static Map<String, Sensor> sensors() {
        return SENSORS;
    }

    public static Map<String, List<SensorReading>> readings() {
        return READINGS;
    }

    public static List<SensorReading> readingsForSensor(String sensorId) {
        return READINGS.computeIfAbsent(sensorId, key -> new ArrayList<>());
    }
}
