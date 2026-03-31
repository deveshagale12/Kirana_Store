package com.example.Kirana_Store;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;



public class ApiKeyFilter extends OncePerRequestFilter {

    private final String headerName;
    private final String validKey;

    public ApiKeyFilter(String headerName, String validKey) {
        this.headerName = headerName;
        this.validKey = validKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // 1. Skip API Key check for Auth endpoints (Register/Login)
        // Use .contains or .startsWith depending on your context path
        if (path.contains("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extract the key from the custom header
        String requestApiKey = request.getHeader(headerName);

        // 3. Proper Validations with specific JSON responses
        if (requestApiKey == null || requestApiKey.isEmpty()) {
            sendErrorResponse(response, "API Key is missing. Please provide '" + headerName + "' in headers.", HttpStatus.BAD_REQUEST);
            return;
        }

        if (!requestApiKey.equals(validKey)) {
            sendErrorResponse(response, "Invalid API Key provided. Access Denied.", HttpStatus.UNAUTHORIZED);
            return;
        }

        // 4. If valid, continue to the next filter
        filterChain.doFilter(request, response);
    }

    /**
     * Helper method defined at CLASS level to send clean JSON error responses
     */
    private void sendErrorResponse(HttpServletResponse response, String message, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        // Using a clean JSON structure
        String jsonResponse = String.format("{\"status\": \"error\", \"code\": %d, \"message\": \"%s\"}", 
                                            status.value(), message);
        response.getWriter().write(jsonResponse);
    }
}