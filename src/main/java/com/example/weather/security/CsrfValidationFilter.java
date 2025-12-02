package com.example.weather.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

import static com.example.weather.security.CsrfTokenFilter.CSRF_ATTR;

public class CsrfValidationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String method = request.getMethod();
        boolean unsafe = "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);

        if (unsafe) {
            HttpSession session = request.getSession(false);
            String sessionToken = (session == null)
                    ? null
                    : (String) session.getAttribute(CSRF_ATTR);

            String formToken = request.getParameter("_csrf");
            if (formToken == null || formToken.isBlank()) {
                formToken = request.getHeader("X-CSRF-Token");
            }

            System.out.println("[CSRF] " + method + " " + request.getRequestURI());
            System.out.println("       sessionToken = " + sessionToken);
            System.out.println("       formToken    = " + formToken);

            if (sessionToken == null || formToken == null || !sessionToken.equals(formToken)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
