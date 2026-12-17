package com.flowershop.staff.controller;

import com.flowershop.staff.dto.CreateStaffRequest;
import com.flowershop.staff.dto.StaffPasswordRequest;
import com.flowershop.staff.dto.StaffResponse;
import com.flowershop.staff.dto.UpdateStaffRequest;
import com.flowershop.staff.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Admin: staff")
@RestController
@RequestMapping("/api/admin/staff")
public class AdminStaffController {
    private final StaffService staff;

    public AdminStaffController(StaffService staff) { this.staff = staff; }

    @Operation(summary = "List the staff")
    @GetMapping
    public List<StaffResponse> findAll() {
        return staff.findAll();
    }

    @Operation(summary = "Add a staff account", description = """
            The role is always STAFF. The password needs 12 characters or more. Code: EMAIL_USED.""")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse add(@Valid @RequestBody CreateStaffRequest req) {
        return staff.add(req);
    }

    @Operation(summary = "Change or stop a staff account", description = """
            Set active to false when the person leaves. They are logged out immediately. Code: EMAIL_USED.""")
    @PutMapping("/{id}")
    public StaffResponse update(@PathVariable long id, @Valid @RequestBody UpdateStaffRequest req) {
        return staff.update(id, req);
    }

    @Operation(summary = "Set a new password for a staff account", description = "They are logged out immediately.")
    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@PathVariable long id, @Valid @RequestBody StaffPasswordRequest req) {
        staff.changePassword(id, req);
    }
}
