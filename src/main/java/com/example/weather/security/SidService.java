package com.example.weather.security;

import com.example.weather.dao.SessionDao;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


@Service

public class SidService {

    private static final String SID_COOKIE = "SID";
    private static final Duration DEFAULT_TTL = Duration.ofDays(7);

    private final SessionDao sessionDao;

    public SidService(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    /** Прочитать SID из cookie как UUID */
    public Optional<UUID> readSid(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return Optional.empty();
        for (Cookie c : cookies) {
            if (SID_COOKIE.equals(c.getName())) {
                try { return Optional.of(UUID.fromString(c.getValue())); }
                catch (IllegalArgumentException ignored) { return Optional.empty(); }
            }
        }
        return Optional.empty();
    }

    /** Создать новый SID пользователю, удалить старый (если есть), выставить cookie */
    public void rotateSidForUser(HttpServletRequest request, HttpServletResponse response, int userId) {

        readSid(request).ifPresent(old -> {
            try { sessionDao.deleteSession(old); } catch (Exception ignored) {}
        });

        UUID newSid = UUID.randomUUID();
        Instant exp = Instant.now().plus(DEFAULT_TTL);
        sessionDao.createSession(newSid, userId, exp);

        setSidCookie(response, request, newSid.toString(), DEFAULT_TTL);
    }

    /** Погасить SID cookie и (если надо) удалить запись в БД снаружи */
    public void expireSidCookie(HttpServletResponse response, HttpServletRequest request) {
        String set = SID_COOKIE + "=; Path=/; Max-Age=0" +
                (isHttps(request) ? "; Secure" : "") + "; HttpOnly; SameSite=Lax";
        response.addHeader("Set-Cookie", set);

        Cookie dead = new Cookie(SID_COOKIE, "");
        dead.setPath("/");
        dead.setHttpOnly(true);
        dead.setMaxAge(0);
        dead.setSecure(isHttps(request));
        response.addCookie(dead);
    }

    public void refreshSidCookie(HttpServletResponse response, HttpServletRequest request, UUID sid, Duration ttl) {
        setSidCookie(response, request, sid.toString(), ttl);
        sessionDao.updateExpiry(sid, Instant.now().plus(ttl)); // синхронизация с БД
    }

    private void setSidCookie(HttpServletResponse response, HttpServletRequest request, String value, Duration ttl) {
        String set = SID_COOKIE + "=" + value +
                "; Path=/" +
                "; Max-Age=" + ttl.toSeconds() +
                (isHttps(request) ? "; Secure" : "") +
                "; HttpOnly; SameSite=Lax";
        response.addHeader("Set-Cookie", set);
    }

    private boolean isHttps(HttpServletRequest request) {
        String proto = request.getHeader("X-Forwarded-Proto");
        return "https".equalsIgnoreCase(proto) || request.isSecure();
    }
}
