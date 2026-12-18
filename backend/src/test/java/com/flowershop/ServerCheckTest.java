package com.flowershop;

import com.flowershop.common.ErrorAlerts;
import com.flowershop.login.config.JwtConfig;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The health check, the request id, and the checks of the private settings. */
class ServerCheckTest extends ApiTest {

    @Test
    void healthSaysOnlyUp() throws Exception {
        admin = null;
        String body = getUrl("/actuator/health").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals("{\"status\":\"UP\"}", body);        // no database name, no versions, no details
    }

    @Test
    void otherActuatorPagesAreClosed() throws Exception {
        for (String page : new String[] {"/actuator", "/actuator/env", "/actuator/beans", "/actuator/loggers"}) {
            int code = getUrl(page).andReturn().getResponse().getStatus();
            assertTrue(code == 401 || code == 403 || code == 404, page + " gave " + code);
        }
    }

    @Test
    void everyAnswerHasItsOwnRequestId() throws Exception {
        String first = getUrl("/api/store/products").andReturn().getResponse().getHeader("X-Request-Id");
        String second = mvcWithFakeId();
        assertTrue(first.matches("[0-9a-f]{12}"), first);
        assertTrue(second.matches("[0-9a-f]{12}"), "a visitor's own id is never used: " + second);
        assertNotEquals(first, second);
    }

    private String mvcWithFakeId() throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .request(HttpMethod.GET, "/api/store/products")
                        .header("X-Request-Id", "fake\nERROR admin logged in"))
                .andReturn().getResponse().getHeader("X-Request-Id");
    }

    @Test
    void alertsNeedHttps() {
        assertThrows(IllegalStateException.class, () -> newAlerts("http://chat.example.com/hook"));
        assertThrows(IllegalStateException.class, () -> newAlerts("not a link"));
        assertDoesNotThrow(() -> newAlerts(""));
        assertDoesNotThrow(() -> newAlerts("https://chat.example.com/hook"));
    }

    @Test
    void jwtSecretIsChecked() {
        String example = "8f2c9a7d4e1b6f03c5a8d2e9f7b1c6049e3a6d8f2b5c1a7e0d4f9b6c3a2e8157";
        assertThrows(IllegalStateException.class, () -> newJwt("", false));
        assertThrows(IllegalStateException.class, () -> newJwt("short", false));
        assertThrows(IllegalStateException.class, () -> newJwt("not base64 !!!", false));
        assertThrows(IllegalStateException.class, () -> newJwt(example, true));   // public key on a real server
        assertDoesNotThrow(() -> newJwt(java.util.Base64.getEncoder().encodeToString(new byte[32]), true));
    }

    private static void newAlerts(String url) throws Exception {
        make(ErrorAlerts.class.getDeclaredConstructor(String.class, long.class, String.class), url, 10L, "Asia/Phnom_Penh");
    }

    private static void newJwt(String secret, boolean realServer) throws Exception {
        make(JwtConfig.class.getDeclaredConstructor(String.class, boolean.class), secret, realServer);
    }

    /** The constructors are package-private, as Spring needs them. Errors come out as themselves. */
    private static void make(Constructor<?> constructor, Object... args) throws Exception {
        constructor.setAccessible(true);
        try {
            constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception cause) throw cause;
            throw e;
        }
    }
}
