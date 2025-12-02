package com.example.weather.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoLocationDto(String name,
                             @JsonProperty("lat") double latitude,
                             @JsonProperty("lon") double longitude
) {
}
