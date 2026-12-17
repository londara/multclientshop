package com.flowershop.login.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Size(max = 200) String email,
        @NotBlank @Size(max = 200) String password) {}
