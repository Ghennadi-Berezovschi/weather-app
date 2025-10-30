package com.example.weather.service;

import com.example.weather.dao.SessionDao;
import com.example.weather.model.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class SessionService {

    private final SessionDao sessions;
    private final Clock clock;
    private static final Duration TTL = Duration.ofHours(12);

    @Autowired
    public SessionService(SessionDao sessions) {

        this(sessions, Clock.systemUTC());
    }


    SessionService(SessionDao sessions, Clock clock) {
        this.sessions = sessions;
        this.clock = clock;
    }

    @Transactional
    public UUID createSession(int userId) {
        UUID id = UUID.randomUUID();
        Instant expiresAt = Instant.now(clock).plus(TTL);
        sessions.createSession(id, userId, expiresAt);
        return id;
    }

    @Transactional(readOnly = true)
    public Optional<Session> findValid(UUID id) {
        return sessions.findValid(id, Instant.now(clock));
    }

    @Transactional
    public void delete(UUID id) {
        sessions.deleteSession(id);
    }

    public Duration ttl() {
        return TTL;
    }
}
