package com.flowershop.staff.dto;

import jakarta.validation.constraints.*;

/** active = false stops the account. The person cannot log in, and is logged out now. */
public record UpdateStaffRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 200) String email,
        @NotNull Boolean active) {}
