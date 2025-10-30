package com.example.weather.jobs;

import com.example.weather.dao.SessionDao;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SessionCleanupJob {
    private final SessionDao sessionDao;

    public SessionCleanupJob(SessionDao dao) {
        this.sessionDao = dao;
    }


    @Scheduled(fixedDelay = 60 * 60 * 1000L)
    public void purge() {
        sessionDao.purgeExpired(Instant.now());
    }
}
