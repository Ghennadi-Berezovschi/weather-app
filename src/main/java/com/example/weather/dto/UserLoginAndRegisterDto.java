package com.example.weather.dto;

import jakarta.validation.constraints.NotBlank;

public class UserLoginAndRegisterDto {
    @NotBlank
    private String login;
    @NotBlank
    private String password;

    public UserLoginAndRegisterDto() {
    }

    public UserLoginAndRegisterDto(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

