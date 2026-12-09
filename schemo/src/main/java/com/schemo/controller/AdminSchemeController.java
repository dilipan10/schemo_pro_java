package com.schemo.controller;

import com.schemo.entity.Scheme;
import com.schemo.entity.User;
import com.schemo.service.SchemeService;
import com.schemo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin-only scheme management UI (read + form pages). The actual
 * create/update/delete happens through /api/admin/schemes via fetch.
 */
@Controller
@RequestMapping("/admin/schemes")
public class AdminSchemeController {

    private final SchemeService schemeService;
    private final UserService userService;

    public AdminSchemeController(SchemeService schemeService, UserService userService) {
        this.schemeService = schemeService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        User admin = userService.currentUser();
        model.addAttribute("adminEmail", admin != null ? admin.getEmail() : "");
        model.addAttribute("schemes", schemeService.findAll());
        return "admin/schemes";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("scheme", new Scheme());
        model.addAttribute("isNew", true);
        return "admin/scheme-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Scheme scheme = schemeService.findById(id);
        model.addAttribute("scheme", scheme);
        model.addAttribute("isNew", false);
        return "admin/scheme-form";
    }
}
