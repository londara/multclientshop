package com.flowershop;

import com.flowershop.common.ApiExceptionHandler;
import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class ClosedPageTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void aClosedPageIsNotAnError() {
        assertNull(handler.unexpected(new ClientAbortException(new IOException("connection was aborted"))));
        assertEquals(500, handler.unexpected(new IllegalStateException("a real problem")).getStatus());
    }
}
