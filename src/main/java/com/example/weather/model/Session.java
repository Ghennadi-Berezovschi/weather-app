package com.example.weather.model;

import java.time.Instant;
import java.util.UUID;

public record Session(UUID sessionId, int userId, Instant expiresAt) {}
