package com.example.weather.service.ex;

public class UserInUseException extends RuntimeException {
    public UserInUseException(int id) { super("User is referenced elsewhere: id=" + id); }
}
