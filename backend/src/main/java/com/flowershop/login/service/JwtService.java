package com.flowershop.login.service;

import com.flowershop.login.dto.LoginResponse;
import com.flowershop.staff.entity.AdminUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.*;

@Service
public class JwtService {
    public static final String COOKIE = "admin_token";
    public static final String ISSUER = "flower-shop";

    private final JwtEncoder encoder;
    private final Duration life;
    private final boolean secureCookie;

    JwtService(JwtEncoder encoder, @Value("${app.jwt.hours}") long hours,
               @Value("${app.jwt.secure-cookie}") boolean secureCookie) {
        this.encoder = encoder;
        this.life = Duration.ofHours(hours);
        this.secureCookie = secureCookie;
    }

    /** Creates a signed token for one person. */
    public LoginResponse createToken(AdminUser admin) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(admin.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(life))
                .claim("version", admin.getTokenVersion())
                .claim("role", admin.getRole().getName().name())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(token, "Bearer", life.toSeconds(), admin.getRole().getName());
    }

    /** Keeps the same token in a cookie for the website. */
    public ResponseCookie loginCookie(String token) {
        return cookie(token, life);
    }

    /** An empty cookie that ends immediately. The browser deletes the token. */
    public ResponseCookie logoutCookie() {
        return cookie("", Duration.ZERO);
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true)            // page scripts cannot read it
                .secure(secureCookie)      // sent only over HTTPS when true
                .sameSite("Strict")        // other websites cannot use it
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
