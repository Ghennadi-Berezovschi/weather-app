package com.example.weather.integration.openweather;


import com.example.weather.dto.GeoLocationDto;
import com.example.weather.dto.CurrentWeatherDto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
public class OpenWeatherClient {

    private final RestTemplate rest;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String geocodingUrl;
    private final String weatherUrl;
    private final String defaultUnits;
    private final String defaultLang;

    public OpenWeatherClient(RestTemplate rest, ObjectMapper mapper, Environment env) {
        this.rest = rest;
        this.mapper = mapper;

        this.apiKey = env.getProperty("openweather.apiKey");
        this.geocodingUrl = env.getProperty("openweather.geocodingUrl", "https://api.openweathermap.org/geo/1.0/direct");
        this.weatherUrl = env.getProperty("openweather.weatherUrl", "https://api.openweathermap.org/data/2.5/weather");
        this.defaultUnits = env.getProperty("openweather.defaultUnits", "metric");
        this.defaultLang = env.getProperty("openweather.defaultLang", "en");

        if (this.apiKey == null || this.apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OpenWeather API key not configured. Set property openweather.apiKey"
            );
        }
    }


    public List<GeoLocationDto> geocodeDirect(String query, int limit) {
        String uri = UriComponentsBuilder.fromHttpUrl(geocodingUrl)
                .queryParam("q", query)
                .queryParam("limit", Math.max(1, Math.min(limit, 10)))
                .queryParam("appid", apiKey)
                .build(true).toUriString();

        ResponseEntity<String> resp = rest.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("Geocoding failed: " + resp.getStatusCode());
        }
        try {
            return mapper.readValue(resp.getBody(), new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Geocoding parse error", e);
        }
    }

    public CurrentWeatherDto currentWeather(double lat, double lon) {
        String uri = UriComponentsBuilder.fromHttpUrl(weatherUrl)
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .queryParam("appid", apiKey)
                .queryParam("units", defaultUnits)
                .queryParam("lang", defaultLang)
                .build(true).toUriString();

        ResponseEntity<CurrentWeatherDto> resp = rest.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, CurrentWeatherDto.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("Weather failed: " + resp.getStatusCode());
        }
        return resp.getBody();
    }
}
