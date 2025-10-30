package com.example.weather.dao;

import com.example.weather.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    int createUser(String login, String passwordHash);

    Optional<User> findById(int id);

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    List<User> findAllUsers();

    int updateLogin(int id, String login);

    int updateLoginAndPassword(int id, String login, String passwordHash);

    int deleteById(int id);


}
