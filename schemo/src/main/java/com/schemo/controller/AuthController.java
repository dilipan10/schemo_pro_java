package com.schemo.controller;

import com.schemo.dto.RegisterRequest;
import com.schemo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles the Thymeleaf registration form (web flow).
 * Login/logout are handled entirely by the Spring Security filter chain.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@Valid RegisterRequest request,
                           BindingResult binding,
                           Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "auth/register";
        }
        try {
            userService.register(request);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered";
    }
}
