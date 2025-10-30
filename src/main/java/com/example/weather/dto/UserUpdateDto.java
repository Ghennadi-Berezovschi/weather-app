package com.example.weather.dto;

public record UserUpdateDto(
        @jakarta.validation.constraints.NotBlank String login,
        String password
) {}