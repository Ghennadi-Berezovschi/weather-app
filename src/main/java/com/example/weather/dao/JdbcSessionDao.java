package com.example.weather.dao;

import com.example.weather.model.Session;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.UUID;

@Repository
public class JdbcSessionDao implements SessionDao {
    private final JdbcTemplate jdbc;

    public JdbcSessionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void createSession(UUID id, int userId, Instant expiresAt) {
        jdbc.update(
                "INSERT INTO sessions(id, user_id, expires_at) VALUES (?, ?, ?)",
                id, userId, Timestamp.from(expiresAt)
        );
    }

    @Override
    public Optional<Session> findValid(UUID id, Instant now) {
        var list = jdbc.query(
                "SELECT id, user_id, expires_at FROM sessions WHERE id = ? AND expires_at > ?",
                (rs, i) -> new Session(
                        rs.getObject("id", UUID.class),
                        rs.getInt("user_id"),
                        rs.getTimestamp("expires_at").toInstant()
                ),
                id, Timestamp.from(now)
        );
        return list.stream().findFirst();
    }

    @Override
    public void deleteSession(UUID id) {
        jdbc.update("DELETE FROM sessions WHERE id = ?", id);
    }

    @Override
    public int purgeExpired(Instant now) {
        return jdbc.update("DELETE FROM sessions WHERE expires_at <= ?", Timestamp.from(now));
    }

    @Override
    public int updateExpiry(UUID id, Instant newExpiry) {
        return jdbc.update("UPDATE sessions SET expires_at = ? WHERE id = ?",
                Timestamp.from(newExpiry), id);
    }
}
