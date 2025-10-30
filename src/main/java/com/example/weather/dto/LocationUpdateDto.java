package com.example.weather.dto;

import java.math.BigDecimal;

public record LocationUpdateDto(String locationName, BigDecimal latitude, BigDecimal longitude) {

}
