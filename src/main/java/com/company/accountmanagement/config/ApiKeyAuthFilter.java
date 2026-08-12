package com.company.accountmanagement.config;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.util.JwtUtil;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;

@WebFilter(filterName = "apiKeyAuthFilter", urlPatterns = "/*")
@ApplicationScoped
public class ApiKeyAuthFilter implements jakarta.servlet.Filter {

    @ConfigProperty(name = "app.security.api-key")
    String configuredApiKey;

    private final JwtUtil jwtUtil;
    private final ResponseHeaderBuilder headerBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Inject
    public ApiKeyAuthFilter(JwtUtil jwtUtil, ResponseHeaderBuilder headerBuilder) {
        this.jwtUtil = jwtUtil;
        this.headerBuilder = headerBuilder;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws ServletException, IOException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String uri = request.getRequestURI();
        if (uri.equals("/api/service/health")
                || uri.contains("/auth/login")
                || uri.contains("/auth/refresh")
                || uri.contains("/auth/register")
                || uri.contains("/branches")
                || request.getMethod().equalsIgnoreCase("OPTIONS")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 1. Static API key — allows Postman / backend-to-backend calls to keep working
        String apiKeyHeader = request.getHeader("apikey");
        if (configuredApiKey.equals(apiKeyHeader)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. JWT Bearer token — issued by /v1/auth/login
        String authHeader = request.getHeader("authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // 2a. Fall back to static key check (frontend env var still works)
            if (configuredApiKey.equals(token)) {
                filterChain.doFilter(request, response);
                return;
            }

            // 2b. Validate as JWT
            try {
                Claims claims = jwtUtil.parse(token);
                request.setAttribute("jwtUserId", Long.parseLong(claims.getSubject()));
                request.setAttribute("jwtRole", claims.get("role", String.class));
                filterChain.doFilter(request, response);
                return;
            } catch (JwtException | IllegalArgumentException ignored) {
                // fall through to reject
            }
        }

        reject(request, response);
    }

    private void reject(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String requestId = request.getParameter("requestId");
        ResponseWrapper<Object> body = ResponseWrapper.builder()
                .responseHeader(headerBuilder.unauthorized(requestId != null ? requestId : ""))
                .responseDetails(null)
                .build();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
