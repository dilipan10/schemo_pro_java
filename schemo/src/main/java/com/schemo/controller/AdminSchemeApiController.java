package com.schemo.controller;

import com.schemo.dto.SchemeRequest;
import com.schemo.dto.SchemeResponse;
import com.schemo.service.SchemeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Admin scheme CRUD (JSON). Guarded by SecurityConfig: /api/** requires
 * authentication, and the @PreAuthorize below restricts writes to ADMIN.
 */
@RestController
@RequestMapping("/api/admin/schemes")
@org.springframework.security.access.annotation.Secured("ROLE_ADMIN")
public class AdminSchemeApiController {

    private final SchemeService schemeService;

    public AdminSchemeApiController(SchemeService schemeService) {
        this.schemeService = schemeService;
    }

    @PostMapping
    public ResponseEntity<SchemeResponse> create(@Valid @RequestBody SchemeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SchemeResponse.from(schemeService.create(request), true));
    }

    @PutMapping("/{id}")
    public SchemeResponse update(@PathVariable Long id, @Valid @RequestBody SchemeRequest request) {
        return SchemeResponse.from(schemeService.update(id, request), true);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        schemeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
