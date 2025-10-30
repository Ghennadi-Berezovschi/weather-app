// CsrfValidationFilter.java (обнови)
package com.example.weather.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

import static com.example.weather.security.CsrfTokenFilter.CSRF_ATTR;

public class CsrfValidationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String m = request.getMethod();
        boolean unsafe = "POST".equalsIgnoreCase(m)
                || "PUT".equalsIgnoreCase(m)
                || "PATCH".equalsIgnoreCase(m)
                || "DELETE".equalsIgnoreCase(m);

        if (unsafe) {
            HttpSession session = request.getSession(false);
            String sessionToken = (session == null) ? null : (String) session.getAttribute(CSRF_ATTR);

            // токен принимаем из параметра ИЛИ из заголовка (на будущее)
            String formToken = request.getParameter("_csrf");
            if (formToken == null || formToken.isBlank()) {
                formToken = request.getHeader("X-CSRF-Token");
            }

            System.out.println("[CSRF] sessionToken=" + sessionToken + " formToken=" + formToken +
                    " JSESSIONID=" + request.getRequestedSessionId());

            if (sessionToken == null || formToken == null || !sessionToken.equals(formToken)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
