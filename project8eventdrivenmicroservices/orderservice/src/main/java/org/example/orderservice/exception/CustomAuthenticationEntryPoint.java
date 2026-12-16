package org.example.orderservice.exception;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
/**
 * Produces JSON responses for authentication and authorization failures.
 */
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint , AccessDeniedHandler {
    @Override
    /**
     * Handles unauthenticated requests with HTTP 401.
     *
     * @param request incoming HTTP request
     * @param response outgoing HTTP response
     * @param authException authentication failure
     * @throws IOException if the JSON response cannot be written
     */
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        response.getWriter().write("""
                {
                    "status": 401,
                    "message": "Authentication required"
                }
                """);
    }

    @Override
    /**
     * Handles denied authenticated requests with HTTP 403.
     *
     * @param request incoming HTTP request
     * @param response outgoing HTTP response
     * @param accessDeniedException authorization failure
     * @throws IOException if the JSON response cannot be written
     * @throws ServletException if servlet processing fails
     */
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");

        response.getWriter().write("""
                {
                    "status": 403,
                    "message": "Access denied"
                }
                """);
    }
}
