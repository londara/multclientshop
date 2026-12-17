package com.flowershop.me.dto;

import jakarta.validation.constraints.*;

public record ChangeProfileRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(max = 200) String currentPassword) {}
