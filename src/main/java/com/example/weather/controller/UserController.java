package com.example.weather.controller;

import com.example.weather.dto.UserUpdateDto;
import com.example.weather.service.LocationService;
import com.example.weather.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final LocationService locationService;

    @Autowired
    public UserController(UserService userService, LocationService locationService) {
        this.userService = userService;
        this.locationService = locationService;
    }


    @GetMapping
    public String list(Model model) {
        model.addAttribute("allUsers", userService.findAllUsers());
        return "users/list";
    }


    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        return userService.findById(id)
                .map(user -> {
                    model.addAttribute("user", user);
                    model.addAttribute("userLocations", locationService.list(id));
                    model.addAttribute("nextUrl", "/users/" + id);
                    return "users/detail";
                })
                .orElse("redirect:/users");
    }


    @GetMapping("/{id}/update")
    public String updateForm(@PathVariable("id") int id, Model model) {
        return userService.findDtoById(id)
                .map(u -> {
                    if (!model.containsAttribute("form")) {
                        model.addAttribute("form", new UserUpdateDto(u.login(), ""));
                    }
                    model.addAttribute("userId", u.id());
                    return "users/update";
                })
                .orElse("redirect:/users");
    }

    @PostMapping("/{id}/update")
    public String doUpdate(@PathVariable("id") int id,
                           @Valid @ModelAttribute("form") UserUpdateDto form,
                           BindingResult br,
                           RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("form", form);
            return "redirect:/users/{id}/update";
        }

        try {
            userService.updateUser(id, form);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            br.rejectValue("login", "login.taken", "Login is already taken");
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("form", form);
            return "redirect:/users/{id}/update";
        }

        ra.addFlashAttribute("msg", "User updated");
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        userService.deleteUser(id);
        ra.addFlashAttribute("msg", "User deleted");
        return "redirect:/users";
    }
}
