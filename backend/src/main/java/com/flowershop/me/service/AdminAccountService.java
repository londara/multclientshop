package com.flowershop.me.service;

import com.flowershop.common.ApiException;
import com.flowershop.image.ImageFolder;
import com.flowershop.image.ImageResponse;
import com.flowershop.image.ImageService;
import com.flowershop.login.dto.LoginRequest;
import com.flowershop.login.dto.LoginResponse;
import com.flowershop.login.service.JwtService;
import com.flowershop.me.dto.ChangePasswordRequest;
import com.flowershop.me.dto.ChangeProfileRequest;
import com.flowershop.me.dto.MeResponse;
import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.repository.AdminUserRepository;
import com.flowershop.staff.service.StaffService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;

/** Login, and the account of the person who is logged in. */
@Service
public class AdminAccountService {
    private final AuthenticationManager authentication;
    private final AdminUserRepository admins;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final ImageService images;

    public AdminAccountService(AuthenticationManager authentication, AdminUserRepository admins,
                               PasswordEncoder encoder, JwtService jwt, ImageService images) {
        this.authentication = authentication;
        this.admins = admins;
        this.encoder = encoder;
        this.jwt = jwt;
        this.images = images;
    }

    /** Checks the email and password, and returns the JWT. */
    @Transactional
    public LoginResponse login(LoginRequest req) {
        try {
            authentication.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(req.email(), req.password()));
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "WRONG_LOGIN", "អ៊ីមែល ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវ");
        }
        AdminUser admin = admins.findByEmailIgnoreCase(req.email().strip()).orElseThrow();
        admins.saveLogin(admin.getId(), Instant.now());
        return jwt.createToken(admin);
    }

    public ResponseCookie loginCookie(String token) {
        return jwt.loginCookie(token);
    }

    public ResponseCookie logout() {
        return jwt.logoutCookie();
    }

    @Transactional(readOnly = true)
    public MeResponse me(long id) {
        AdminUser a = admins.get(id);
        return new MeResponse(a.getFullName(), a.getEmail(), images.url(a.getAvatarPath()),
                a.getRole().getName());
    }

    /** Returns true if the person must log in again. */
    @Transactional
    public boolean changeProfile(long id, ChangeProfileRequest req) {
        AdminUser admin = admins.get(id);
        checkPassword(admin, req.currentPassword());
        String email = req.email().strip();
        if (admins.existsByEmailIgnoreCaseAndIdNot(email, id)) throw StaffService.emailUsed();
        return admin.changeProfile(req.fullName().strip(), email);
    }

    @Transactional
    public void changePassword(long id, ChangePasswordRequest req) {
        AdminUser admin = admins.get(id);
        checkPassword(admin, req.currentPassword());
        admin.changePassword(encoder.encode(req.newPassword()));     // also cancels all old tokens
    }

    @Transactional
    public ImageResponse changeAvatar(long id, MultipartFile file) {
        AdminUser admin = admins.get(id);
        String oldPath = admin.getAvatarPath();
        String newPath = images.save(file, ImageFolder.ADMIN);
        admin.changeAvatar(newPath);
        images.deleteAfterCommit(oldPath);
        return new ImageResponse(images.url(newPath));
    }

    private void checkPassword(AdminUser admin, String password) {
        if (!encoder.matches(password, admin.getPasswordHash()))
            throw ApiException.badRequest("WRONG_PASSWORD", "ពាក្យសម្ងាត់បច្ចុប្បន្នមិនត្រឹមត្រូវ");
    }
}
