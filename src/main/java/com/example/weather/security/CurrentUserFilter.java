package com.example.weather.security;

import com.example.weather.dao.SessionDao;
import com.example.weather.dao.UserDao;


import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.*;


public class CurrentUserFilter implements Filter {

    public static final String ATTR_USER_ID = "currentUserId";
    public static final String ATTR_USER    = "currentUser";

    private final SessionDao sessionDao;
    private final UserDao userDao;
    private final SidService sidService;

    public CurrentUserFilter(SessionDao sessionDao, UserDao userDao, SidService sidService) {
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.sidService = sidService;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        sidService.readSid(request).ifPresent(sid -> {
            var now = Instant.now();
            sessionDao.findValid(sid, now).ifPresent(sess -> {
                // продление cookie, если осталось мало времени
                var left = Duration.between(now, sess.expiresAt());
                if (left.compareTo(Duration.ofDays(1)) <= 0) {
                    sidService.refreshSidCookie(response, request, sid, Duration.ofDays(7));
                }
                request.setAttribute(ATTR_USER_ID, sess.userId());
                userDao.findById(sess.userId()).ifPresent(u -> request.setAttribute(ATTR_USER, u));
            });
        });

        chain.doFilter(req, res);
    }
}
