package com.example.weather.dao;

import com.example.weather.model.Location;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface LocationDao {

    int createLocation(int userId, String name, BigDecimal latitude, BigDecimal longitude);

    List<Location> findByUser(int userId);

    Optional<Location> findByIdAndUser(int id, int userId);

    int updateLocation(int userId, int locationId, BigDecimal latitude, BigDecimal longitude);

    int deleteLocation(int userId, int locationId);
}
