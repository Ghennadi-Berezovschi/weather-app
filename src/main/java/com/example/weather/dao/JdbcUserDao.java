package com.example.weather.dao;

import com.example.weather.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUserDao implements UserDao {
    private final JdbcTemplate jdbc;

    public JdbcUserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int createUser(String login, String passwordHash) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO users(login, password_hash) VALUES (?, ?) RETURNING id",
                Integer.class, login, passwordHash
        );
        return java.util.Objects.requireNonNull(id, "DB returned null id");
    }


    @Override
    public Optional<User> findById(int id) {
        List<User> list = jdbc.query(
                "SELECT id, login, password_hash FROM users WHERE id = ?",
                (rs, i) -> new User(rs.getInt("id"), rs.getString("login"), rs.getString("password_hash")), id);
        return list.stream().findFirst();
    }

    @Override
    public Optional<User> findByLogin(String login) {
        List<User> list = jdbc.query(
                "SELECT id, login, password_hash FROM users WHERE login = ?",
                (rs, i) -> new User(rs.getInt("id"), rs.getString("login"), rs.getString("password_hash")), login);
        return list.stream().findFirst();
    }

    @Override
    public boolean existsByLogin(String login) {
        Boolean b = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM users WHERE login = ?)", Boolean.class, login);
        return Boolean.TRUE.equals(b);
    }

    @Override
    public List<User> findAllUsers() {
        return jdbc.query(
                "SELECT id,login,password_hash FROM users ORDER BY id",
                (resultSet, i) -> new User(
                        resultSet.getInt("id"),
                        resultSet.getString("login"),
                        resultSet.getString("password_hash")));

    }

    @Override
    public int updateLogin(int id, String login) {
        return jdbc.update("UPDATE users SET login = ? WHERE id = ?", login, id);
    }

    @Override
    public int updateLoginAndPassword(int id, String login, String passwordHash) {
        return jdbc.update(
                "UPDATE users SET login = ?, password_hash = ? WHERE id = ?",
                login, passwordHash, id
        );
    }


    @Override
    public int deleteById(int id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id);
    }


}