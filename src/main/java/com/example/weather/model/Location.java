package com.example.weather.model;

import java.math.BigDecimal;

public record Location(int locationId, int userId, String locationName, BigDecimal latitude, BigDecimal longitude) {}
