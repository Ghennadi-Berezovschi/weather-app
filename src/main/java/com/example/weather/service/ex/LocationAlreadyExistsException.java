package com.example.weather.service.ex;

public class LocationAlreadyExistsException extends RuntimeException {
    public LocationAlreadyExistsException() {
        super("Location already exists");
    }
}
