package com.example.weather.service.ex;

public class InvalidCoordinatesException extends RuntimeException {
    public InvalidCoordinatesException() {
        super("Invalid coordinates (lat must be -90..90, lon -180..180)");
    }
}
