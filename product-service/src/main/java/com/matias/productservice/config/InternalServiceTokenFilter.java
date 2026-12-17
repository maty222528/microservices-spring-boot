
package com.matias.productservice.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.util.AntPathMatcher;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class InternalServiceTokenFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME =
            "X-Internal-Service-Token";

    private static final AntPathMatcher PATH_MATCHER =
            new AntPathMatcher();

    private final String expectedToken;

    public InternalServiceTokenFilter(
            @Value("${INTERNAL_SERVICE_TOKEN}") String expectedToken) {
        this.expectedToken = expectedToken;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        if (!HttpMethod.POST.matches(request.getMethod())) {
            return true;
        }

        String path = request.getServletPath();

        boolean isReserveEndpoint =
                PATH_MATCHER.match("/products/*/reserve", path);

        boolean isReleaseEndpoint =
                PATH_MATCHER.match("/products/*/release", path);

        return !isReserveEndpoint && !isReleaseEndpoint;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String receivedToken = request.getHeader(HEADER_NAME);

        if (receivedToken == null || !MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                receivedToken.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Operación interna no autorizada");

            return;
        }

        filterChain.doFilter(request, response);
    }
}
