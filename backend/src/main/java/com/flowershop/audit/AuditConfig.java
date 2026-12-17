package com.flowershop.audit;

import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.repository.AdminUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.Optional;

@Configuration
@EnableJpaAuditing
public class AuditConfig {

    /** The person who is logged in. Customers do not log in, so their changes have no author. */
    @Bean
    AuditorAware<AdminUser> currentUser(AdminUserRepository users) {
        return () -> SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken login
                ? Optional.of(users.getReferenceById(Long.valueOf(login.getName())))
                : Optional.empty();
    }
}
