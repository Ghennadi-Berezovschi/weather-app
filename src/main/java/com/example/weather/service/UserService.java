package com.example.weather.service;

import com.example.weather.dao.UserDao;
import com.example.weather.dto.UserLoginAndRegisterDto;
import com.example.weather.dto.UserResponseDto;
import com.example.weather.dto.UserUpdateDto;
import com.example.weather.model.User;
import com.example.weather.service.ex.UserInUseException;
import com.example.weather.service.ex.UserNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDto registerUser(UserLoginAndRegisterDto userDto) {
        final String login = userDto.getLogin();
        final String rawPassword = userDto.getPassword();

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Login must not be blank");
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }

        if (userDao.existsByLogin(login)) {
            throw new IllegalArgumentException("Login is already taken");
        }

        int id = userDao.createUser(login, passwordEncoder.encode(rawPassword));
        return new UserResponseDto(id, login);
    }

    public Optional<Integer> authenticate(UserLoginAndRegisterDto dto) {
        final String login = dto.getLogin();
        final String rawPassword = dto.getPassword();

        return userDao.findByLogin(login)
                .filter(u -> passwordEncoder.matches(rawPassword, u.passwordHash()))
                .map(User::id);
    }

    public Optional<User> findById(int id) {
        return userDao.findById(id);
    }

    public Optional<UserResponseDto> findDtoById(int id) {
        return userDao.findById(id).map(user ->
                new UserResponseDto(user.id(), user.login()));

    }


    public List<UserResponseDto> findAllUsers() {
        return userDao.findAllUsers().stream()
                .map(user -> new UserResponseDto(user.id(), user.login()))
                .toList();
    }

    @Transactional
    public void updateUser(int id, UserUpdateDto userDto) throws DuplicateKeyException {
        if (userDto.password() == null || userDto.password().isBlank()) {
            userDao.updateLogin(id, userDto.login());
        } else {
            String hashedPassword = passwordEncoder.encode(userDto.password());
            userDao.updateLoginAndPassword(id, userDto.login(), hashedPassword);
        }

    }


    @Transactional
    public void deleteUser(int id) {
        try {
            int rows = userDao.deleteById(id);
            if (rows == 0) throw new UserNotFoundException(id);
        } catch (DataIntegrityViolationException e) {
            throw new UserInUseException(id);
        }

    }
}