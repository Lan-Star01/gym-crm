package com.example.gym.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RestLoggingFilterTest {
    private final RestLoggingFilter filter = new RestLoggingFilter();
    private final AtomicReference<String> transactionIdSeenByServlet = new AtomicReference<>();
    private Logger logger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        logger = (Logger) LoggerFactory.getLogger(RestLoggingFilter.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        MDC.clear();
    }

    private MockHttpServletResponse run(MockHttpServletRequest request, int status, String responseBody)
            throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain(new HttpServlet() {
            @Override
            protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                req.getInputStream().readAllBytes();
                transactionIdSeenByServlet.set(MDC.get("transactionId"));
                resp.setStatus(status);
                resp.setContentType("application/json");
                resp.getWriter().write(responseBody);
            }
        });
        filter.doFilter(request, response, chain);
        return response;
    }

    @Test
    void generatesTransactionIdAndExposesItInMdcAndResponseHeader() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest("GET", "/api/training-types"), 200, "[]");

        String header = response.getHeader("X-Transaction-Id");
        assertNotNull(header);
        assertDoesNotThrow(() -> UUID.fromString(header));
        assertEquals(header, transactionIdSeenByServlet.get());
    }

    @Test
    void reusesValidIncomingTransactionId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/training-types");
        request.addHeader("X-Transaction-Id", "abc-123");

        assertEquals("abc-123", run(request, 200, "[]").getHeader("X-Transaction-Id"));
    }

    @Test
    void replacesInvalidIncomingTransactionId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/training-types");
        request.addHeader("X-Transaction-Id", "bad id with spaces");

        String header = run(request, 200, "[]").getHeader("X-Transaction-Id");

        assertNotEquals("bad id with spaces", header);
        assertDoesNotThrow(() -> UUID.fromString(header));
    }

    @Test
    void clearsTransactionIdFromMdcAfterTheRequest() throws Exception {
        run(new MockHttpServletRequest("GET", "/api/training-types"), 200, "[]");

        assertNull(MDC.get("transactionId"));
    }

    @Test
    void masksPasswordsInQueryRequestAndResponse() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/login");
        request.setQueryString("username=anna&password=secret1");
        request.setContent("{\"oldPassword\":\"secret2\",\"newPassword\":\"secret3\"}"
                .getBytes(StandardCharsets.UTF_8));

        run(request, 200, "{\"username\":\"anna\",\"password\":\"secret4\"}");

        String message = appender.list.get(0).getFormattedMessage();
        assertTrue(message.contains("PUT /api/login"));
        assertTrue(message.contains("200"));
        assertTrue(message.contains("***"));
        assertFalse(message.contains("secret"));
    }

    @Test
    void logsTheStatusAtTheMatchingLevel() throws Exception {
        run(new MockHttpServletRequest("GET", "/api/training-types"), 201, "{}");
        run(new MockHttpServletRequest("GET", "/api/training-types"), 404, "{}");
        run(new MockHttpServletRequest("GET", "/api/training-types"), 500, "{}");

        assertEquals(Level.INFO, appender.list.get(0).getLevel());
        assertEquals(Level.WARN, appender.list.get(1).getLevel());
        assertEquals(Level.ERROR, appender.list.get(2).getLevel());
    }

    @Test
    void deliversTheResponseBodyToTheClient() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest("GET", "/api/training-types"),
                200, "[\"yoga\"]");

        assertEquals("[\"yoga\"]", response.getContentAsString());
    }

    @Test
    void ignoresRequestsOutsideTheApi() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest("GET", "/swagger-ui/index.html"),
                200, "{}");

        assertTrue(appender.list.isEmpty());
        assertNull(response.getHeader("X-Transaction-Id"));
    }
}
