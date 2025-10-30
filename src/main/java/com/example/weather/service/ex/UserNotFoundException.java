package com.example.weather.service.ex;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(int id) { super("User not found: id=" + id); }
}
