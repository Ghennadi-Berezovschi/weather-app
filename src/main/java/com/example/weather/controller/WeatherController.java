package com.example.weather.controller;

import com.example.weather.dto.CurrentWeatherDto;
import com.example.weather.dto.GeoLocationDto;
import com.example.weather.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/weather")
public class WeatherController {

    private final WeatherService weather;

    public WeatherController(WeatherService weather) {
        this.weather = weather;
    }

    @GetMapping("/search")
    public String searchForm() {
        return "weather/search";
    }

    @GetMapping("/search/results")
    public String search(@RequestParam("q") String q,
                         @RequestParam(value = "limit", defaultValue = "5") int limit,
                         Model model) {
        List<GeoLocationDto> res = weather.searchLocations(q, limit);
        model.addAttribute("q", q);
        model.addAttribute("results", res);
        return "weather/results";
    }

    @GetMapping("/current")
    public String current(@RequestParam("lat") double lat,
                          @RequestParam("lon") double lon,
                          Model model) {
        CurrentWeatherDto data = weather.weatherByCoords(lat, lon);
        model.addAttribute("wx", data);
        model.addAttribute("lat", lat);
        model.addAttribute("lon", lon);
        return "weather/current";
    }
}
