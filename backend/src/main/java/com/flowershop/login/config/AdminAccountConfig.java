package com.flowershop.login.config;

import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.entity.RoleName;
import com.flowershop.staff.repository.AdminUserRepository;
import com.flowershop.staff.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountConfig {
    private static final Logger log = LoggerFactory.getLogger(AdminAccountConfig.class);
    private static final int MIN_PASSWORD = 12;

    /** Spring Security uses this to find the person at login. */
    @Bean
    UserDetailsService adminLogin(AdminUserRepository admins) {
        return email -> admins.findByEmailIgnoreCase(email.strip())
                .map(a -> User.withUsername(a.getEmail())
                        .password(a.getPasswordHash()).roles(a.getRole().getName().name())
                        .disabled(!a.isActive()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Not found"));
    }

    /** First start: creates the one admin. Later: resets the password, only if asked. */
    @Bean
    ApplicationRunner prepareAdmin(AdminUserRepository admins, RoleRepository roles, PasswordEncoder encoder,
                                   @Value("${app.admin.email}") String email,
                                   @Value("${app.admin.password}") String password,
                                   @Value("${app.admin.reset-password}") String resetPassword) {
        return args -> {
            AdminUser admin = admins.findFirstByRoleName(RoleName.ADMIN).orElse(null);
            if (admin == null) {
                if (email.isBlank() || password.length() < MIN_PASSWORD)
                    throw new IllegalStateException(
                            "Set ADMIN_EMAIL and ADMIN_PASSWORD (12 characters or more) for the first start");
                admins.save(new AdminUser("Admin", email.strip(), encoder.encode(password),
                        roles.get(RoleName.ADMIN)));
                log.info("The admin account was created");
            } else if (!resetPassword.isBlank()) {
                if (resetPassword.length() < MIN_PASSWORD)
                    throw new IllegalStateException("ADMIN_RESET_PASSWORD needs 12 characters or more");
                admin.changePassword(encoder.encode(resetPassword));
                admins.save(admin);
                log.warn("The admin password was reset. Remove ADMIN_RESET_PASSWORD now");
            }
        };
    }
}
