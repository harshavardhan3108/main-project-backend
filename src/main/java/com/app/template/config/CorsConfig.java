package com.app.template.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Mirrors the CORS pattern in medi247-backend:
 * applies CORS headers on the raw response (including error dispatches and OPTIONS preflight).
 */
@Configuration
@EnableConfigurationProperties(CorsConfig.CorsSettings.class)
public class CorsConfig {

    @Bean
    public CorsConfiguration corsConfiguration(CorsSettings settings) {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = new ArrayList<>();
        List<String> patterns = new ArrayList<>();
        for (String value : settings.getAllowedOrigins()) {
            if (value == null || value.isBlank()) {
                continue;
            }
            String trimmed = value.trim();
            if (trimmed.contains("*")) {
                patterns.add(trimmed);
            } else {
                origins.add(trimmed);
            }
        }
        if (!origins.isEmpty()) {
            configuration.setAllowedOrigins(origins);
        }
        if (!patterns.isEmpty()) {
            configuration.setAllowedOriginPatterns(patterns);
        }
        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"
        ));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "X-Total-Count",
                "ETag",
                "Cache-Control"
        ));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        return configuration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsConfiguration corsConfiguration) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return source;
    }

    @Bean
    public FilterRegistrationBean<Filter> corsFilterRegistrationBean(CorsConfiguration corsConfiguration) {
        FilterRegistrationBean<Filter> bean = new FilterRegistrationBean<>(new OriginCorsFilter(corsConfiguration));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        bean.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST, DispatcherType.ERROR, DispatcherType.ASYNC));
        return bean;
    }

    @ConfigurationProperties(prefix = "app.cors")
    public static class CorsSettings {
        private List<String> allowedOrigins = new ArrayList<>(List.of(
                "http://localhost:5172",
                "http://127.0.0.1:5172"
        ));

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    private static final class OriginCorsFilter implements Filter {

        private final CorsConfiguration configuration;

        private OriginCorsFilter(CorsConfiguration configuration) {
            this.configuration = configuration;
        }

        @Override
        public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                throws IOException, ServletException {
            HttpServletRequest request = (HttpServletRequest) req;
            HttpServletResponse response = (HttpServletResponse) res;
            String allowedOrigin = configuration.checkOrigin(request.getHeader(HttpHeaders.ORIGIN));
            if (allowedOrigin != null) {
                response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin);
                response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
                response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
                        "GET,POST,PUT,PATCH,DELETE,OPTIONS,HEAD");
                String requestedHeaders = request.getHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS);
                response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                        requestedHeaders == null || requestedHeaders.isBlank()
                                ? "Authorization,Content-Type,Accept,Origin,X-Requested-With,X-Client"
                                : requestedHeaders);
                response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
                        "Authorization,Content-Type,X-Total-Count,ETag,Cache-Control");
                response.setHeader(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600");
                response.addHeader(HttpHeaders.VARY, HttpHeaders.ORIGIN);
            }
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                response.setStatus(HttpServletResponse.SC_OK);
                return;
            }
            chain.doFilter(request, response);
        }
    }
}
