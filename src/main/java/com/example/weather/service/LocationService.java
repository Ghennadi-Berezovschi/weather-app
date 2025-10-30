package com.example.weather.service;

import com.example.weather.dao.LocationDao;
import com.example.weather.dto.LocationCreateDto;
import com.example.weather.dto.LocationResponseDto;
import com.example.weather.dto.LocationUpdateDto;
import com.example.weather.model.Location;
import com.example.weather.service.ex.InvalidCoordinatesException;
import com.example.weather.service.ex.LocationAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;

@Service
public class LocationService {

    private final LocationDao locations;

    public LocationService(LocationDao locations) {
        this.locations = locations;
    }

    @Transactional
    public int add(int userId, LocationCreateDto dto) {
        try {
            return locations.createLocation(
                    userId,
                    dto.locationName(),
                    dto.latitude(),
                    dto.longitude()
            );
        } catch (DataIntegrityViolationException e) {
            Throwable t = e.getMostSpecificCause();
            while (t != null && !(t instanceof SQLException)) t = t.getCause();

            if (t instanceof SQLException sqlEx) {
                String state = sqlEx.getSQLState();
                switch (state) {
                    case "23505" -> throw new LocationAlreadyExistsException(); // UNIQUE violation
                    case "23514" -> throw new InvalidCoordinatesException();   // CHECK violation
                }
            }
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<LocationResponseDto> list(int userId) {
        return locations.findByUser(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocationResponseDto get(int userId, int id) {
        return locations.findByIdAndUser(id, userId)
                .map(this::toDto)
                .orElse(null);
    }

    @Transactional
    public boolean update(int userId, int locationId, LocationUpdateDto dto) {
        return locations.updateLocation(userId, locationId, dto.latitude(), dto.longitude()) > 0;
    }

    @Transactional
    public boolean delete(int userId, int locationId) {
        return locations.deleteLocation(userId, locationId) > 0;
    }

    private LocationResponseDto toDto(Location l) {
        return new LocationResponseDto(
                l.locationId(),
                l.locationName(),
                l.latitude(),
                l.longitude()
        );
    }
}
