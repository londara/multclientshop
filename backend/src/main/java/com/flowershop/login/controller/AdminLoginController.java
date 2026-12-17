package com.flowershop.login.controller;

import com.flowershop.login.dto.LoginRequest;
import com.flowershop.login.dto.LoginResponse;
import com.flowershop.me.service.AdminAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin: login")
@RestController
@RequestMapping("/api/admin")
public class AdminLoginController {
    private final AdminAccountService account;

    public AdminLoginController(AdminAccountService account) { this.account = account; }

    @Operation(summary = "Log in", description = """
            Returns the JWT. Send it with every admin request: "Authorization: Bearer (token)". It ends after
            8 hours. The website gets the same token in a cookie. Code: WRONG_LOGIN.""")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        LoginResponse login = account.login(req);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, account.loginCookie(login.token()).toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(login);
    }

    @Operation(summary = "Log out", description = "Removes the login cookie. Also delete any token you saved yourself.")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, account.logout().toString()).build();
    }
}
