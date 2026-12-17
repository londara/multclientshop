package com.flowershop;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminLoginTest extends ApiTest {
    @Autowired JwtEncoder encoder;

    @Test
    void everyAdminUrlNeedsLogin() throws Exception {
        admin = null;
        for (String url : new String[]{"me", "dashboard", "orders", "orders/1", "orders/pending-count", "products",
                "products/1", "categories", "customers", "customers/1", "settings", "delivery-slots",
                "variants/1/stock-movements", "staff"}) {
            getUrl("/api/admin/" + url).andExpect(status().isUnauthorized());
        }
        send(HttpMethod.POST, "/api/admin/orders/1/complete", Map.of("cashReceivedCents", 1))
                .andExpect(status().isUnauthorized());
        getUrl("/v3/api-docs").andExpect(status().isUnauthorized());
        getUrl("/api/store/shop").andExpect(status().isOk());
    }

    @Test
    void loginSetsASafeCookie() throws Exception {
        String cookie = login(PASSWORD).andExpect(status().isOk())
                .andReturn().getResponse().getHeader("Set-Cookie");
        assertTrue(cookie.contains("HttpOnly") && cookie.contains("SameSite=Strict"));
        getUrl("/api/admin/me").andExpect(jsonPath("$.email").value(EMAIL));
        login("wrong").andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("WRONG_LOGIN"));
        send(HttpMethod.POST, "/api/admin/logout", null).andExpect(cookie().maxAge("admin_token", 0));
    }

    @Test
    void theTokenWorksAsBearer() throws Exception {
        admin = null;                        // no cookie
        var answer = read(login(PASSWORD).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(8 * 3600)));
        String token = answer.get("token").asString();
        useHeader("Bearer " + token, 200);
        useHeader("Bearer " + token.substring(0, token.length() - 6) + "AAAAAA", 401);
        useHeader("Bearer", 401);
        useHeader(token, 401);               // the word Bearer is missing
    }

    @Test
    void badTokensAreRefused() throws Exception {
        Instant now = Instant.now();
        useToken(token(now.plusSeconds(600), "flower-shop"), 200);
        useToken(token(now.minusSeconds(600), "flower-shop"), 401);       // ended
        useToken(token(now.plusSeconds(600), "someone-else"), 401);       // wrong issuer
        String good = token(now.plusSeconds(600), "flower-shop");
        useToken(good.substring(0, good.length() - 6) + "AAAAAA", 401);   // changed signature
        // A broken cookie must not break the shop or the login page
        getUrl("/api/store/shop").andExpect(status().isOk());
        login(PASSWORD).andExpect(status().isOk());
    }

    @Test
    void newPasswordCancelsOldTokens() throws Exception {
        var wrong = Map.of("currentPassword", "nope", "newPassword", "another-horse-2");
        send(HttpMethod.PUT, "/api/admin/me/password", wrong)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("WRONG_PASSWORD"));
        changePassword(PASSWORD, "another-horse-2");
        getUrl("/api/admin/me").andExpect(status().isUnauthorized());
        login(PASSWORD).andExpect(status().isUnauthorized());
        admin = login("another-horse-2").andReturn().getResponse().getCookie("admin_token");
        changePassword("another-horse-2", PASSWORD);
    }

    @Test
    void newEmailNeedsANewLogin() throws Exception {
        var sameEmail = Map.of("fullName", "Dara", "email", EMAIL, "currentPassword", PASSWORD);
        send(HttpMethod.PUT, "/api/admin/me", sameEmail).andExpect(status().isNoContent());
        getUrl("/api/admin/me").andExpect(jsonPath("$.fullName").value("Dara"));
        var newEmail = Map.of("fullName", "Dara", "email", "new@example.com", "currentPassword", PASSWORD);
        send(HttpMethod.PUT, "/api/admin/me", newEmail).andExpect(status().isNoContent());
        getUrl("/api/admin/me").andExpect(status().isUnauthorized());
        db.update("update admin_users set email = ?", EMAIL);
    }

    private void changePassword(String from, String to) throws Exception {
        send(HttpMethod.PUT, "/api/admin/me/password", Map.of("currentPassword", from, "newPassword", to))
                .andExpect(status().isNoContent());
    }

    private void useHeader(String value, int expectedStatus) throws Exception {
        mvc.perform(get("/api/admin/me").header("Authorization", value)).andExpect(status().is(expectedStatus));
    }

    private void useToken(String token, int expectedStatus) throws Exception {
        admin = new Cookie("admin_token", token);
        getUrl("/api/admin/me").andExpect(status().is(expectedStatus));
    }

    private String token(Instant end, String issuer) {
        var claims = JwtClaimsSet.builder().issuer(issuer).subject(String.valueOf(number("select id from admin_users"))).issuedAt(end.minusSeconds(3600))
                .expiresAt(end).claim("version", number("select token_version from admin_users")).claim("role", "ADMIN").build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
