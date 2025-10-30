package com.example.weather.dao;

import com.example.weather.model.Session;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SessionDao {

    void createSession(UUID uuid, int userId, Instant expiresAt);

    Optional<Session> findValid(UUID uuid, Instant now);

    void deleteSession(UUID uuid);

    int purgeExpired(Instant now);

    int updateExpiry(UUID id, Instant newExpiry);

}
