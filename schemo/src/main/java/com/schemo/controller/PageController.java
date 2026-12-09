package com.schemo.controller;

import com.schemo.entity.User;
import com.schemo.entity.UserProfile;
import com.schemo.entity.Scheme;
import com.schemo.repository.RecommendationRepository;
import com.schemo.repository.SavedSchemeRepository;
import com.schemo.repository.SchemeRepository;
import com.schemo.service.ProfileService;
import com.schemo.service.SchemeService;
import com.schemo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Serves the Thymeleaf page views. No business logic here —
 * data comes from services/repositories.
 */
@Controller
public class PageController {

    private final UserService userService;
    private final ProfileService profileService;
    private final SchemeRepository schemeRepository;
    private final RecommendationRepository recommendationRepository;
    private final SavedSchemeRepository savedSchemeRepository;
    private final SchemeService schemeService;
    private final com.schemo.ai.GeminiService geminiService;

    public PageController(UserService userService, ProfileService profileService,
                          SchemeRepository schemeRepository,
                          RecommendationRepository recommendationRepository,
                          SavedSchemeRepository savedSchemeRepository, SchemeService schemeService,
                          com.schemo.ai.GeminiService geminiService) {
        this.userService = userService;
        this.profileService = profileService;
        this.schemeRepository = schemeRepository;
        this.recommendationRepository = recommendationRepository;
        this.savedSchemeRepository = savedSchemeRepository;
        this.schemeService = schemeService;
        this.geminiService = geminiService;
    }

    @GetMapping("/")
    public String landing() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = userService.currentUser();
        if (user == null) return "redirect:/login";

        UserProfile profile = profileService.getOrCreate(user.getId());
        model.addAttribute("fullName", profile.getFullName());
        model.addAttribute("totalSchemes", schemeRepository.countByActiveTrue());
        model.addAttribute("eligibleCount",
                recommendationRepository.countByUserIdAndStatus(user.getId(),
                        com.schemo.entity.EligibilityStatus.ELIGIBLE));
        model.addAttribute("savedCount", savedSchemeRepository.countByUserId(user.getId()));
        model.addAttribute("profileCompletion", profile.getProfileCompletion());

        // Recent 5 recommendations for the dashboard feed
        var recent = recommendationRepository
                .findByUserIdAndStatusOrderByCreatedAtDesc(user.getId(),
                        com.schemo.entity.EligibilityStatus.ELIGIBLE,
                        org.springframework.data.domain.PageRequest.of(0, 5))
                .stream()
                .map(r -> new RecentView(r.getScheme().getName(),
                        com.schemo.util.StatusLabels.label(r.getStatus().name()),
                        firstReason(r.getReasons())))
                .toList();
        model.addAttribute("recentRecommendations", recent);
        return "dashboard/dashboard";
    }

    /** Small view model for the dashboard's recent list. */
    public record RecentView(String schemeName, String status, String reasonSummary) {}

    private String firstReason(String reasonsJson) {
        // reasons stored as {"status":..,"reasons":[..]} — show the summary line
        try {
            var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(reasonsJson);
            var arr = node.path("reasons");
            return arr.isArray() && !arr.isEmpty() ? arr.get(0).asText() : "";
        } catch (Exception e) {
            return "";
        }
    }

    @GetMapping("/recommendations")
    public String recommendations(Model model, @RequestParam(required = false) String category) {
        User user = userService.currentUser();
        model.addAttribute("categories", com.schemo.util.Categories.ALL);
        model.addAttribute("activeCategory", category);
        model.addAttribute("savedCount", savedSchemeRepository.countByUserId(user.getId()));
        return "recommendations/recommendations";
    }

    @GetMapping("/saved-schemes")
    public String savedSchemes(Model model) {
        return "saved/saved-schemes";
    }

    @GetMapping("/assistant")
    public String assistant(Model model) {
        model.addAttribute("aiConfigured", geminiService.isConfigured());
        return "assistant/assistant";
    }

    @GetMapping("/schemes/{id}")
    public String schemeDetails(@PathVariable Long id, Model model) {
        Scheme scheme = schemeService.findById(id);
        User user = userService.currentUser();
        model.addAttribute("scheme", scheme);
        model.addAttribute("saved", user != null
                && savedSchemeRepository.existsByUserIdAndSchemeId(user.getId(), id));
        model.addAttribute("rules", scheme.getEligibilityRules());
        return "schemes/details";
    }
}
