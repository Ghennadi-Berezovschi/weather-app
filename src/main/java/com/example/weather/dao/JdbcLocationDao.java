package com.example.weather.dao;

import com.example.weather.model.Location;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public  class JdbcLocationDao implements LocationDao {

    private final JdbcTemplate jdbc;

    public JdbcLocationDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int createLocation(int userId, String name, BigDecimal latitude, BigDecimal longitude) {

        // ВАЖНО: только один запрос, который ВСЕГДА возвращает id
        Integer id = jdbc.queryForObject(
                "INSERT INTO public.locations(user_id, name, latitude, longitude) " +
                        "VALUES (?, ?, ?, ?) " +
                        "ON CONFLICT (user_id, latitude, longitude) DO UPDATE " +
                        "    SET name = EXCLUDED.name " +
                        "RETURNING id",
                Integer.class,
                userId, name, latitude, longitude
        );

        return Objects.requireNonNull(id, "Location id not returned");
    }

    @Override
    public List<Location> findByUser(int userId) {
        return jdbc.query(
                "SELECT id, user_id, name, latitude, longitude " +
                        "FROM public.locations WHERE user_id = ? ORDER BY id",
                (rs, i) -> new Location(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("latitude"),
                        rs.getBigDecimal("longitude")
                ),
                userId
        );
    }

    @Override
    public Optional<Location> findByIdAndUser(int id, int userId) {
        var list = jdbc.query(
                "SELECT id, user_id, name, latitude, longitude " +
                        "FROM public.locations WHERE id = ? AND user_id = ?",
                (rs, i) -> new Location(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("latitude"),
                        rs.getBigDecimal("longitude")
                ),
                id, userId
        );
        return list.stream().findFirst();
    }

    @Override
    public int updateLocation(int userId, int locationId, BigDecimal latitude, BigDecimal longitude) {
        return jdbc.update(
                "UPDATE public.locations SET latitude = ?, longitude = ? WHERE id = ? AND user_id = ?",
                latitude, longitude, locationId, userId
        );
    }

    @Override
    public int deleteLocation(int userId, int locationId) {
        return jdbc.update(
                "DELETE FROM public.locations WHERE id = ? AND user_id = ?",
                locationId, userId
        );
    }
}
