package com.example.weather.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.example.weather.controller")
public class WebMvcConfig {
    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        SpringResourceTemplateResolver r = new SpringResourceTemplateResolver();
        r.setPrefix("classpath:/templates/"); // <--- ВАЖНО: classpath!
        r.setSuffix(".html");
        r.setCharacterEncoding("UTF-8");
        r.setTemplateMode("HTML");
        r.setCacheable(false);
        return r;
    }

    @Bean
    public SpringTemplateEngine templateEngine(SpringResourceTemplateResolver resolver) {
        var e = new SpringTemplateEngine();
        e.setTemplateResolver(resolver);
        e.setEnableSpringELCompiler(true);
        return e;
    }
    @Bean
    public ThymeleafViewResolver viewResolver(SpringTemplateEngine engine) {
        var v = new ThymeleafViewResolver();
        v.setTemplateEngine(engine);
        v.setCharacterEncoding("UTF-8");
        return v;
    }
}
