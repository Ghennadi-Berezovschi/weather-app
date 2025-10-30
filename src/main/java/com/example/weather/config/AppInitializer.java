package com.example.weather.config;

import jakarta.servlet.Filter;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{ RootConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{ WebMvcConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };
    }

    @Override
    protected Filter[] getServletFilters() {
        var encoding = new CharacterEncodingFilter("UTF-8", true);
        var hidden   = new HiddenHttpMethodFilter();
        var csrfGen  = new com.example.weather.security.CsrfTokenFilter();
        var csrfVal  = new com.example.weather.security.CsrfValidationFilter();

        // Подключаем бин фильтра из Spring-контекста по имени "currentUserFilter"
        var current  = new DelegatingFilterProxy("currentUserFilter");
        ((DelegatingFilterProxy) current).setTargetFilterLifecycle(true);

        return new Filter[]{ encoding, csrfGen, csrfVal, hidden, current };
    }
}
