package com.example.weather.config;

import com.example.weather.security.SidService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.time.Clock;


import jakarta.servlet.Filter;
import com.example.weather.dao.SessionDao;
import com.example.weather.dao.UserDao;
import com.example.weather.security.CurrentUserFilter;

@Configuration
@EnableTransactionManagement
@EnableScheduling
@PropertySource(value = "classpath:application.properties", ignoreResourceNotFound = true)

@ComponentScan(basePackages = {
        "com.example.weather.dao",
        "com.example.weather.service",
        "com.example.weather.jobs",
        "com.example.weather.security"
})
public class RootConfig {

    /** Берём значение из ENV → application.properties → default */
    private static String get(Environment env, String key, String def) {
        String v = System.getenv(key);
        if (v != null && !v.isBlank()) return v;
        v = env.getProperty(key);
        return (v == null || v.isBlank()) ? def : v;
    }

    /** DataSource (HikariCP) */
    @Bean
    public DataSource dataSource(Environment env) {
        HikariConfig cfg = new HikariConfig();

        // === Настройки подключения к PostgreSQL ===
        String url = get(env, "DB_URL", "jdbc:postgresql://127.0.0.1:5434/weather_app");
        String user = get(env, "DB_USER", "weather_user");
        String pass = get(env, "DB_PASS", "weather_pass");
        String schema = get(env, "DB_SCHEMA", "public");

        // Если в URL нет схемы — добавляем currentSchema=public
        if (!url.matches(".*[?&]currentSchema=.*")) {
            url += (url.contains("?") ? "&" : "?") + "currentSchema=" + schema;
        }

        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setDriverClassName("org.postgresql.Driver");
        cfg.setSchema(schema);

        // === Рекомендуемые параметры пула ===
        cfg.setMaximumPoolSize(5);
        cfg.setConnectionTimeout(10000);
        cfg.setIdleTimeout(60000);
        cfg.setMaxLifetime(1800000);

        System.out.println("✅ DB URL: " + cfg.getJdbcUrl());
        System.out.println("✅ Schema: " + cfg.getSchema());

        return new HikariDataSource(cfg);
    }


    /** Flyway миграции (запуск при старте) */
    @Bean(initMethod = "migrate")
    public Flyway flyway(DataSource ds, Environment env) {
        String schema = env.getProperty("DB_SCHEMA", "public");
        String locations = env.getProperty("FLYWAY_LOCATIONS", "classpath:db/migration");

        return Flyway.configure()
                .dataSource(ds)
                .schemas(schema)                 // гарантируем работу в нужной схеме
                .locations(locations)            // где лежат .sql
                .baselineOnMigrate(true)         // если БД не пустая — поставить baseline и ехать дальше
                .cleanDisabled(true)             // в проде чистку выключаем
                .validateOnMigrate(true)
                .outOfOrder(false)
                .loggers("slf4j")
                .load();
    }

    /** JDBC helpers */
    @Bean public JdbcTemplate jdbcTemplate(DataSource ds) { return new JdbcTemplate(ds); }
    @Bean public NamedParameterJdbcTemplate namedJdbc(DataSource ds) { return new NamedParameterJdbcTemplate(ds); }

    /** Транзакционный менеджер */
    @Bean public DataSourceTransactionManager transactionManager(DataSource ds) { return new DataSourceTransactionManager(ds); }

    /** Утилиты */
    @Bean public org.springframework.web.client.RestTemplate restTemplate() { return new org.springframework.web.client.RestTemplate(); }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public Clock clock() { return Clock.systemUTC(); }

    // ---------- ВАЖНО: бин фильтра текущего пользователя ----------

    /**
     * Фильтр будет создан как Spring-бин с зависимостями.
     * Имя бина "currentUserFilter" используется в DelegatingFilterProxy в AppInitializer.
     */
    @Bean(name = "currentUserFilter")
    public Filter currentUserFilter(SessionDao sessionDao, UserDao userDao, SidService sidService) {
        return new CurrentUserFilter(sessionDao, userDao, sidService);
    }
}
