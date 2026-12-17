package com.flowershop.staff.dto;

import jakarta.validation.constraints.*;

public record StaffPasswordRequest(@NotBlank @Size(min = 12, max = 200) String newPassword) {}
