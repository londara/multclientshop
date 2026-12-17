package com.flowershop.me.controller;

import com.flowershop.image.ImageResponse;
import com.flowershop.me.dto.ChangePasswordRequest;
import com.flowershop.me.dto.ChangeProfileRequest;
import com.flowershop.me.dto.MeResponse;
import com.flowershop.me.service.AdminAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;

@Tag(name = "Admin: my account")
@RestController
@RequestMapping("/api/admin/me")
public class AdminMeController {
    private final AdminAccountService account;

    public AdminMeController(AdminAccountService account) { this.account = account; }

    @Operation(summary = "Get my profile")
    @GetMapping
    public MeResponse me(Principal user) {
        return account.me(id(user));
    }

    @Operation(summary = "Change my name and email", description = """
            Needs the current password. A new email logs you out. Codes: WRONG_PASSWORD, EMAIL_USED.""")
    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> changeProfile(Principal user, @Valid @RequestBody ChangeProfileRequest req) {
        return account.changeProfile(id(user), req) ? loggedOut() : ResponseEntity.noContent().build();
    }

    @Operation(summary = "Change my password", description = """
            12 characters or more. Logs you out everywhere. Code: WRONG_PASSWORD.""")
    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> changePassword(Principal user, @Valid @RequestBody ChangePasswordRequest req) {
        account.changePassword(id(user), req);
        return loggedOut();
    }

    @Operation(summary = "Change my photo", description = """
            JPG, PNG or WebP, up to 5 MB. Codes: INVALID_IMAGE, IMAGE_TOO_LARGE, FILE_TOO_LARGE.""")
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageResponse changeAvatar(Principal user, @RequestParam MultipartFile file) {
        return account.changeAvatar(id(user), file);
    }

    /** The name of a JWT user is the account id. */
    private static long id(Principal user) {
        return Long.parseLong(user.getName());
    }

    private ResponseEntity<Void> loggedOut() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, account.logout().toString()).build();
    }
}
