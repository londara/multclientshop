package com.flowershop;

import com.flowershop.common.ApiExceptionHandler;
import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class ClosedPageTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/store/products");

    @Test
    void aClosedPageIsNotAnError() {
        assertNull(handler.unexpected(new ClientAbortException(new IOException("connection was aborted")), request));
        assertEquals(500, handler.unexpected(new IllegalStateException("a real problem"), request).getStatus());
    }

    /** The visitor gets the request id to report, never the error text. */
    @Test
    void aServerErrorShowsOnlyTheRequestId() {
        MDC.put("requestId", "0123456789ab");
        try {
            var problem = handler.unexpected(new IllegalStateException("password=secret"), request);
            assertTrue(problem.getDetail().endsWith("(លេខកូដ 0123456789ab)"), problem.getDetail());
            assertFalse(problem.getDetail().contains("secret"));
            assertEquals("0123456789ab", problem.getProperties().get("requestId"));
        } finally {
            MDC.remove("requestId");
        }
    }
}
