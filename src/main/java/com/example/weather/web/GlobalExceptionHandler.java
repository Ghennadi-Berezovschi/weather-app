package com.example.weather.web;

import com.example.weather.service.ex.InvalidCoordinatesException;
import com.example.weather.service.ex.LocationAlreadyExistsException;
import com.example.weather.service.ex.UserInUseException;
import com.example.weather.service.ex.UserNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex, RedirectAttributes ra) {
        ra.addFlashAttribute("msg", "User not found");
        return "redirect:/users";
    }

    @ExceptionHandler(UserInUseException.class)
    public String handleUserInUse(UserInUseException ex, RedirectAttributes ra) {
        ra.addFlashAttribute("msg", "Cannot delete user: in use");
        return "redirect:/users";
    }

    @ExceptionHandler(Exception.class)
    public String handleAny(Exception ex, RedirectAttributes ra) {
        ra.addFlashAttribute("msg", "Unexpected error");
        return "redirect:/users";
    }
    @ExceptionHandler(LocationAlreadyExistsException.class)
    public String handleLocationExists(LocationAlreadyExistsException ex, RedirectAttributes ra) {
        ra.addFlashAttribute("err", "Location already exists");
        return "redirect:/profile";
    }

    @ExceptionHandler(InvalidCoordinatesException.class)
    public String handleInvalidCoordinates(InvalidCoordinatesException ex, RedirectAttributes ra) {
        ra.addFlashAttribute("err", "Invalid coordinates (lat must be -90..90, lon -180..180)");
        return "redirect:/profile";
    }


}
