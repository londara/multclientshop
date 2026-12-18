package com.flowershop.config;

import com.flowershop.common.ApiException;
import com.flowershop.login.service.JwtService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.WebUtils;

/** Decides who can open which URL. */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain security(HttpSecurity http,
                                 @Value("${springdoc.api-docs.enabled}") boolean showApiDocs,
                                 @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) throws Exception {
        http
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())     // safe here because the cookie is SameSite=Strict
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers("/api/store/**").permitAll();
                auth.requestMatchers(HttpMethod.GET, "/images/**").permitAll();
                auth.requestMatchers("/error").permitAll();
                // Only UP or DOWN, for the server to check. Every other /actuator page stays closed
                auth.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll();
                auth.requestMatchers(HttpMethod.POST, "/api/admin/login", "/api/admin/logout").permitAll();
                // Everyone who is logged in
                auth.requestMatchers("/api/admin/me/**").hasAnyRole("ADMIN", "STAFF");
                // STAFF: orders and stock. Products, categories and customers are only for reading
                auth.requestMatchers(HttpMethod.GET, "/api/admin/orders/**", "/api/admin/products/**",
                        "/api/admin/categories", "/api/admin/customers/**").hasAnyRole("ADMIN", "STAFF");
                auth.requestMatchers(HttpMethod.PATCH, "/api/admin/orders/*/status").hasAnyRole("ADMIN", "STAFF");
                auth.requestMatchers(HttpMethod.POST, "/api/admin/orders/*/complete", "/api/admin/orders/*/cancel")
                        .hasAnyRole("ADMIN", "STAFF");
                auth.requestMatchers("/api/admin/variants/**").hasAnyRole("ADMIN", "STAFF");
                // Everything else: refunds, dashboard, products, settings and staff accounts
                auth.requestMatchers("/api/admin/**").hasRole("ADMIN");
                if (showApiDocs) {
                    auth.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                }
                auth.anyRequest().denyAll();
            })
            .oauth2ResourceServer(server -> server
                .bearerTokenResolver(tokenFromHeaderOrCookie())
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .jwt(jwt -> jwt.jwtAuthenticationConverter(token ->
                    new JwtAuthenticationToken(token, AuthorityUtils.createAuthorityList("ROLE_" + token.getClaimAsString("role"))))))
            .exceptionHandling(e -> e
                .accessDeniedHandler((req, res, denied) -> errors.resolveException(req, res, null,
                        new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "អ្នកមិនមានសិទ្ធិធ្វើសកម្មភាពនេះទេ")))
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    /** Reads the JWT from "Authorization: Bearer ...", or from the cookie. Only admin requests need it. */
    private BearerTokenResolver tokenFromHeaderOrCookie() {
        var header = new DefaultBearerTokenResolver();
        return request -> {
            String path = request.getRequestURI();
            if (!path.startsWith("/api/admin/")
                    || path.equals("/api/admin/login") || path.equals("/api/admin/logout")) return null;
            String token = header.resolve(request);
            if (token != null) return token;
            var cookie = WebUtils.getCookie(request, JwtService.COOKIE);
            return cookie == null || cookie.getValue().isBlank() ? null : cookie.getValue();
        };
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
