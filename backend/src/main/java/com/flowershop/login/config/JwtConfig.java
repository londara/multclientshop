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

    JwtConfig(@Value("${app.jwt.secret}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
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
