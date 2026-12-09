package com.schemo.controller;

import com.schemo.ai.GeminiService;
import com.schemo.entity.User;
import com.schemo.entity.UserResponse;
import com.schemo.repository.UserResponseRepository;
import com.schemo.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * POST /api/ai/chat — Gemini-powered scheme explanations (Module 9).
 * The stored Q&A doubles as chat history for the assistant page.
 */
@RestController
@RequestMapping("/api/ai")
public class AiApiController {

    private final GeminiService geminiService;
    private final UserService userService;
    private final UserResponseRepository responseRepository;

    public AiApiController(GeminiService geminiService, UserService userService,
                          UserResponseRepository responseRepository) {
        this.geminiService = geminiService;
        this.userService = userService;
        this.responseRepository = responseRepository;
    }

    public record ChatRequest(
            @NotBlank @Size(max = 1000) String question,
            @Size(max = 40) String schemeCode,
            @Size(max = 40) String engineVerdict) {}

    public record ChatResponse(String answer, boolean aiConfigured) {}

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        User user = userService.currentUser();
        String answer = geminiService.ask(request.question(), request.schemeCode(), request.engineVerdict());

        if (user != null) {
            UserResponse stored = new UserResponse();
            stored.setUser(user);
            stored.setQuestion(request.question());
            stored.setAnswer(answer);
            responseRepository.save(stored);
        }
        return new ChatResponse(answer, geminiService.isConfigured());
    }

    @GetMapping("/history")
    public List<Map<String, Object>> history() {
        User user = userService.currentUser();
        return responseRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(0, 20))
                .stream()
                .map(r -> Map.<String, Object>of(
                        "question", r.getQuestion(),
                        "answer", r.getAnswer(),
                        "createdAt", r.getCreatedAt().toString()))
                .toList();
    }
}
