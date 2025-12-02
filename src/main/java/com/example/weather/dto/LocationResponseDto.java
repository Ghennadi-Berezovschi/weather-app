// src/main/java/com/example/weather/dto/LocationResponseDto.java
package com.example.weather.dto;

import java.math.BigDecimal;

public record LocationResponseDto(
        int locationId,
        String locationName,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
