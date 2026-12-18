package com.flowershop.login.config;

import com.flowershop.login.service.JwtService;
import com.flowershop.staff.repository.AdminUserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {
    private final SecretKey key;

    /** The old example key. It is on GitHub, so it is never safe on a real server. */
    private static final String PUBLIC_EXAMPLE = "8f2c9a7d4e1b6f03c5a8d2e9f7b1c6049e3a6d8f2b5c1a7e0d4f9b6c3a2e8157";

    JwtConfig(@Value("${app.jwt.secret}") String secret,
              @Value("${app.jwt.secure-cookie}") boolean realServer) {
        if (secret.isBlank()) throw new IllegalStateException("Set JWT_SECRET in .env, see README.md");
        if (realServer && secret.strip().equals(PUBLIC_EXAMPLE))
            throw new IllegalStateException("JWT_SECRET is the public example key. Make your own, see README.md");
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(secret.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("JWT_SECRET must be written in Base64, see README.md");
        }
        if (bytes.length < 32) throw new IllegalStateException("JWT_SECRET needs at least 32 random bytes");
        this.key = new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    /** Checks the signature, the end time, the issuer and that the account is active with the same token version. */
    @Bean
    JwtDecoder jwtDecoder(AdminUserRepository admins) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> notCancelled = jwt -> {
            Number version = jwt.getClaim("version");
            String id = jwt.getSubject();
            boolean valid = version != null && id != null && id.matches("[0-9]{1,18}")
                    && admins.findById(Long.valueOf(id))
                    .filter(a -> a.isActive() && a.getTokenVersion() == version.intValue()).isPresent();
            return valid ? OAuth2TokenValidatorResult.success()
                         : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(JwtService.ISSUER), notCancelled));
        return decoder;
    }
}
