package com.example.gym.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RestLoggingFilter.class);

    private static final String TRANSACTION_ID = "transactionId";
    private static final String TRANSACTION_HEADER = "X-Transaction-Id";
    private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9-]{1,64}");
    private static final Pattern BODY_SECRETS = Pattern.compile(
            "(\"(?:password|oldPassword|newPassword)\"\\s*:\\s*\")[^\"]*(\")", Pattern.CASE_INSENSITIVE);
    private static final Pattern QUERY_SECRETS = Pattern.compile(
            "((?:^|&)(?:password|oldPassword|newPassword)=)[^&]*", Pattern.CASE_INSENSITIVE);
    private static final int MAX_BODY_LENGTH = 2000;
    private static final int MAX_CACHED_REQUEST_BYTES = 10_000;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                      FilterChain chain) throws ServletException, IOException {
        String transactionId = resolveTransactionId(request);
        MDC.put(TRANSACTION_ID, transactionId);
        response.setHeader(TRANSACTION_HEADER, transactionId);

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, MAX_CACHED_REQUEST_BYTES);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            logCall(wrappedRequest, wrappedResponse, System.currentTimeMillis() - start);
            wrappedResponse.copyBodyToResponse();
            MDC.remove(TRANSACTION_ID);
        }
    }

    private String resolveTransactionId(HttpServletRequest request) {
        String incoming = request.getHeader(TRANSACTION_HEADER);
        if (incoming != null && VALID_ID.matcher(incoming).matches()) {
            return incoming;
        }
        return UUID.randomUUID().toString();
    }

    private void logCall(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response,
                         long millis) {
        int status = response.getStatus();
        String line = String.format("%s %s | request: %s | response: %d %s | %d ms",
                request.getMethod(), maskedUrl(request),
                maskedBody(request.getContentAsByteArray()),
                status, maskedBody(response.getContentAsByteArray()), millis);
        if (status >= 500) {
            log.error(line);
        } else if (status >= 400) {
            log.warn(line);
        } else {
            log.info(line);
        }
    }

    private String maskedUrl(HttpServletRequest request) {
        String query = request.getQueryString();
        if (query == null) {
            return request.getRequestURI();
        }
        return request.getRequestURI() + "?" + QUERY_SECRETS.matcher(query).replaceAll("$1***");
    }

    private String maskedBody(byte[] content) {
        if (content.length == 0) {
            return "-";
        }
        String body = new String(content, StandardCharsets.UTF_8).replaceAll("\\s+", " ");
        String masked = BODY_SECRETS.matcher(body).replaceAll("$1***$2");
        return masked.length() > MAX_BODY_LENGTH ? masked.substring(0, MAX_BODY_LENGTH) + "..." : masked;
    }
}
