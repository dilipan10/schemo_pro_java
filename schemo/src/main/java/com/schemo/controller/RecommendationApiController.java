package com.schemo.controller;

import com.schemo.dto.RecommendationDto;
import com.schemo.entity.User;
import com.schemo.service.RecommendationService;
import com.schemo.service.SavedSchemeService;
import com.schemo.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** GET /api/recommendations — stored eligibility results for the user. */
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationApiController {

    private final RecommendationService recommendationService;
    private final SavedSchemeService savedSchemeService;
    private final UserService userService;

    public RecommendationApiController(RecommendationService recommendationService,
                                      SavedSchemeService savedSchemeService,
                                      UserService userService) {
        this.recommendationService = recommendationService;
        this.savedSchemeService = savedSchemeService;
        this.userService = userService;
    }

    @GetMapping
    public List<RecommendationDto> list(@RequestParam(required = false) String category,
                                        @RequestParam(defaultValue = "false") boolean refresh) {
        User user = userService.currentUser();
        if (user == null) throw new IllegalStateException("Not authenticated.");

        var recs = refresh
                ? recommendationService.refreshForCurrentUser(category)
                : recommendationService.latestForCurrentUser(category);

        Set<Long> savedIds = savedSchemeService.listForCurrentUser().stream()
                .map(s -> s.getScheme().getId()).collect(Collectors.toSet());

        return recs.stream()
                .map(r -> RecommendationDto.from(r, savedIds.contains(r.getScheme().getId())))
                .toList();
    }

    @PostMapping("/refresh")
    public List<RecommendationDto> refresh(@RequestParam(required = false) String category) {
        User user = userService.currentUser();
        Set<Long> savedIds = savedSchemeService.listForCurrentUser().stream()
                .map(s -> s.getScheme().getId()).collect(Collectors.toSet());
        return recommendationService.refreshForCurrentUser(category).stream()
                .map(r -> RecommendationDto.from(r, savedIds.contains(r.getScheme().getId())))
                .toList();
    }
}
