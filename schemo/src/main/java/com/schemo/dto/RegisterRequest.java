package com.schemo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registration form payload (shared by the web form and the REST endpoint). */
public record RegisterRequest(

        @NotBlank @Size(min = 3, max = 100)
        String fullName,

        @NotBlank @Email @Size(max = 150)
        String email,

        @NotBlank @Size(min = 8, max = 100)
        String password,

        @NotBlank @Size(min = 8, max = 100)
        String confirmPassword
) {
}
