package com.flowershop.redis;

import com.flowershop.common.ApiException;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.time.Duration;

@Configuration
public class RateLimitConfig implements WebMvcConfigurer {
    private final RateLimiter limiter;

    RateLimitConfig(RateLimiter limiter) { this.limiter = limiter; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(limit("login", 10, Duration.ofMinutes(15))).addPathPatterns("/api/admin/login");
        registry.addInterceptor(limit("checkout", 30, Duration.ofMinutes(1))).addPathPatterns("/api/store/orders");
        registry.addInterceptor(limit("tracking", 60, Duration.ofMinutes(1))).addPathPatterns("/api/store/orders/*");
        // Order history by phone or number: few tries, so nobody can look through many orders
        registry.addInterceptor(limit("history", 10, Duration.ofMinutes(15))).addPathPatterns("/api/store/order-history");
    }

    private HandlerInterceptor limit(String name, int max, Duration time) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                if (limiter.allow(name + ":" + visitorAddress(req), max, time)) return true;
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS",
                        "អ្នកបានព្យាយាមច្រើនដងពេក សូមរង់ចាំ ហើយព្យាយាមម្តងទៀត");
            }
        };
    }

    /** Next.js adds the visitor address at the end of this header. */
    private static String visitorAddress(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded == null || forwarded.isBlank()) return req.getRemoteAddr();
        return forwarded.substring(forwarded.lastIndexOf(',') + 1).trim();
    }
}
