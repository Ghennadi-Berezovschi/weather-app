package com.example.weather.service;


import com.example.weather.dto.CurrentWeatherDto;
import com.example.weather.dto.GeoLocationDto;
import com.example.weather.integration.openweather.OpenWeatherClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WeatherService {

    private final OpenWeatherClient openWeatherClient;
@Autowired
    public WeatherService(OpenWeatherClient openWeatherClient) {
        this.openWeatherClient = openWeatherClient;
    }
    public List<GeoLocationDto>searchLocations(String query, int limit){
        return openWeatherClient.geocodeDirect(query, limit);
    }
    public CurrentWeatherDto weatherByCoords(double lat, double lon){
        return openWeatherClient.currentWeather(lat,lon);

    }
}
