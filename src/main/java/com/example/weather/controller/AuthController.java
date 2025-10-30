// src/main/java/com/example/weather/controller/AuthController.java
package com.example.weather.controller;

import com.example.weather.dao.SessionDao;
import com.example.weather.dto.UserLoginAndRegisterDto;
import com.example.weather.security.SidService;
import com.example.weather.service.LocationService;
import com.example.weather.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер аутентификации/регистрации и профиль пользователя.
 * ВАЖНО: эндпоинтов /locations здесь НЕТ — они вынесены в LocationWebController.
 */
@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final SessionDao sessionDao;
    private final SidService sidService;
    private final LocationService locationService;

    public AuthController(UserService userService,
                          SessionDao sessionDao,
                          SidService sidService,
                          LocationService locationService) {
        this.userService = userService;
        this.sessionDao = sessionDao;
        this.sidService = sidService;
        this.locationService = locationService;
    }

    // ---------- REGISTER ----------

    @GetMapping("/register")
    public String registerForm(@RequestParam(value = "next", required = false) String next,
                               @RequestParam(value = "autoLogin", required = false, defaultValue = "true") boolean autoLogin,
                               Model model,
                               @RequestAttribute(name = "currentUserId", required = false) Integer userId) {
        // Если уже залогинен — можно сразу в профиль (по желанию оставь редирект)
        // if (userId != null) return "redirect:/profile";

        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new UserLoginAndRegisterDto("", ""));
        }
        model.addAttribute("next", next);
        model.addAttribute("autoLogin", autoLogin);
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerForm") UserLoginAndRegisterDto dto,
                             BindingResult br,
                             @RequestParam(value = "next", required = false) String next,
                             @RequestParam(value = "autoLogin", defaultValue = "true") boolean autoLogin,
                             HttpServletRequest request,
                             HttpServletResponse response,
                             Model model) {
        if (br.hasErrors()) {
            // Вернёмся на форму с ошибками валидации
            model.addAttribute("next", next);
            model.addAttribute("autoLogin", autoLogin);
            return "register";
        }

        try {
            var user = userService.registerUser(dto);

            if (autoLogin) {
                // Создадим новую сессию/куку SID
                sidService.rotateSidForUser(request, response, user.id());
            }

            // Вернуться по next или на профиль
            return (next != null && !next.isBlank()) ? "redirect:" + next : "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            // Превратим бизнес-ошибки в глобальную ошибку формы
            br.reject("register.error", ex.getMessage());
            model.addAttribute("next", next);
            model.addAttribute("autoLogin", autoLogin);
            return "register";
        } catch (Exception e) {
            log.error("Registration failed", e);
            br.reject("register.error", "Registration failed. Try again later.");
            model.addAttribute("next", next);
            model.addAttribute("autoLogin", autoLogin);
            return "register";
        }
    }

    // ---------- LOGIN ----------

    @GetMapping("/login")
    public String loginForm(Model model,
                            @RequestAttribute(name = "currentUserId", required = false) Integer userId) {
        if (userId != null) return "redirect:/profile";
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new UserLoginAndRegisterDto("", ""));
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@Valid @ModelAttribute("loginForm") UserLoginAndRegisterDto dto,
                          BindingResult br,
                          HttpServletRequest request,
                          HttpServletResponse response,
                          Model model) {
        if (br.hasErrors()) return "login";

        try {
            return userService.authenticate(dto)
                    .map(uid -> {
                        sidService.rotateSidForUser(request, response, uid);
                        return "redirect:/profile";
                    })
                    .orElseGet(() -> {
                        br.reject("badCredentials", "Invalid login or password");
                        return "login";
                    });
        } catch (Exception e) {
            log.error("Login failed", e);
            br.reject("login.error", "Login failed. Try again later.");
            return "login";
        }
    }

    // ---------- PROFILE (защищённая страница) ----------

    @GetMapping("/profile")
    public String profile(Model model,
                          @RequestAttribute(name = "currentUserId", required = false) Integer userId) {
        if (userId == null) return "redirect:/login";

        return userService.findDtoById(userId)
                .map(u -> {
                    model.addAttribute("user", u);
                    // Показать «My locations» текущего пользователя
                    model.addAttribute("myLocations", locationService.list(userId));
                    return "profile";
                })
                .orElse("redirect:/login");
    }

    // ---------- LOGOUT ----------

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        sidService.readSid(request).ifPresent(sid -> {
            try {
                sessionDao.deleteSession(sid);
            } catch (Exception e) {
                log.warn("Failed to delete SID {} on logout", sid, e);
            }
        });

        // Стереть cookie
        sidService.expireSidCookie(response, request);

        // Сбросить HttpSession (на всякий случай)
        var httpSession = request.getSession(false);
        if (httpSession != null) {
            httpSession.invalidate();
        }

        return "redirect:/login";
    }
}
