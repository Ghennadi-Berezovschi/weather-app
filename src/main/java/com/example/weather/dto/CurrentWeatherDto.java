package com.example.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CurrentWeatherDto(
        @JsonProperty("name") String cityName,
        @JsonProperty("weather") List<WeatherShort> weather,
        Main main,
        Wind wind
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WeatherShort(String main, String description, String icon) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Main(@JsonProperty("temp") double temp,
                       @JsonProperty("feels_like") double feelsLike,
                       @JsonProperty("humidity") int humidity,
                       @JsonProperty("pressure") int pressure) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Wind(double speed) {
    }
}

