package com.example.weather.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LocationCreateDto(
        @NotBlank @Size(max = 255) String locationName,
        @NotNull @DecimalMin("-90.0")  @DecimalMax("90.0")   BigDecimal latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")  BigDecimal longitude
) {}
