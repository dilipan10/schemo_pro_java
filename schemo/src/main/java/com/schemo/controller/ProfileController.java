package com.schemo.controller;

import com.schemo.dto.ProfileRequest;
import com.schemo.entity.User;
import com.schemo.entity.UserProfile;
import com.schemo.service.ProfileService;
import com.schemo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Web flow for the multi-step onboarding form (Module 3).
 * The browser posts the whole form once; step navigation is client-side.
 */
@Controller
public class ProfileController {

    private final UserService userService;
    private final ProfileService profileService;

    public ProfileController(UserService userService, ProfileService profileService) {
        this.userService = userService;
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public String profilePage(Model model) {
        User user = userService.currentUser();
        UserProfile profile = profileService.getOrCreate(user.getId());
        model.addAttribute("profile", profile);
        model.addAttribute("completion", profile.getProfileCompletion());
        return "profile/onboarding";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid ProfileRequest request,
                              BindingResult binding,
                              RedirectAttributes redirect) {
        User user = userService.currentUser();
        if (binding.hasErrors()) {
            redirect.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/profile";
        }
        profileService.upsert(user.getId(), request);
        redirect.addFlashAttribute("success", "Profile saved. Eligibility results are now more accurate.");
        return "redirect:/dashboard";
    }
}
