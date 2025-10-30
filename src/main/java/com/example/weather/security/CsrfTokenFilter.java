package com.example.weather.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;

public class CsrfTokenFilter implements Filter {
    public static final String CSRF_ATTR = "CSRF_TOKEN";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(true);
        if (session.getAttribute(CSRF_ATTR) == null) {
            String token = UUID.randomUUID().toString();
            session.setAttribute(CSRF_ATTR, token);
            System.out.println("[CsrfGen] new token: " + token);
        } else {
            System.out.println("[CsrfGen] existing token: " + session.getAttribute(CSRF_ATTR));
        }
        chain.doFilter(req, res);
    }
}
