package com.example.weather.controller;

import com.example.weather.dto.LocationCreateDto;
import com.example.weather.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/locations")
public class LocationWebController {

    private final LocationService locations;

    public LocationWebController(LocationService locations) {
        this.locations = locations;
    }


    @PostMapping
    public String create(
            @RequestAttribute(name = "currentUserId", required = false) Integer currentUserId,
            @RequestParam(value = "ownerId", required = false) Integer ownerId,
            @RequestParam("locationName") String locationName,
            @RequestParam("latitude") BigDecimal latitude,
            @RequestParam("longitude") BigDecimal longitude,
            @RequestParam(value = "next", required = false) String next
    ) {

        Integer userId = (ownerId != null ? ownerId : currentUserId);
        if (userId == null) {
            return "redirect:/login";
        }

        locations.add(userId, new LocationCreateDto(locationName, latitude, longitude));

        return (next != null && !next.isBlank()) ? "redirect:" + next : "redirect:/profile";
    }


    @PostMapping("/{id}/delete")
    public String delete(
            @RequestAttribute(name = "currentUserId", required = false) Integer currentUserId,
            @RequestParam(value = "ownerId", required = false) Integer ownerId,
            @PathVariable("id") int locationId,
            @RequestParam(value = "next", required = false) String next
    ) {
        Integer userId = (ownerId != null ? ownerId : currentUserId);
        if (userId == null) {
            return "redirect:/login";
        }

        locations.delete(userId, locationId);

        return (next != null && !next.isBlank()) ? "redirect:" + next : "redirect:/profile";
    }
}
