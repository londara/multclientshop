package com.flowershop.staff.dto;

import jakarta.validation.constraints.*;

public record CreateStaffRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(min = 12, max = 200) String password) {}
