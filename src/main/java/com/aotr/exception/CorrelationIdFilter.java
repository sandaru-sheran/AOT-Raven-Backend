package com.aotr.exception;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
    public static final String HEADER_NAME = "X-Correlation-Id";
    public static final String ATTRIBUTE_NAME = CorrelationIdFilter.class.getName() + ".id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String supplied = request.getHeader(HEADER_NAME);
        String correlationId = supplied != null && supplied.matches("[A-Za-z0-9._-]{1,100}")
                ? supplied
                : UUID.randomUUID().toString();
        request.setAttribute(ATTRIBUTE_NAME, correlationId);
        response.setHeader(HEADER_NAME, correlationId);
        if (!isRegistration(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        long started = System.nanoTime();
        log.info("Registration request started id={} method={} path={} dispatcher={}",
                correlationId, request.getMethod(), request.getRequestURI(), request.getDispatcherType());
        try {
            filterChain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException | Error exception) {
            log.error("Registration exception escaped filter chain id={} responseStatusBeforeContainerErrorHandling={}",
                    correlationId, response.getStatus(), exception);
            throw exception;
        } finally {
            log.info("Registration request finished id={} status={} durationMs={}",
                    correlationId, response.getStatus(), (System.nanoTime() - started) / 1_000_000);
        }
    }

    public static boolean isRegistration(HttpServletRequest request) {
        return "/api/v1/auth/register".equals(request.getRequestURI());
    }

    public static String currentId(HttpServletRequest request) {
        Object value = request.getAttribute(ATTRIBUTE_NAME);
        return value == null ? "unavailable" : value.toString();
    }
}
