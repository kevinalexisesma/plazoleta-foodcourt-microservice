package com.pragma.plazoleta.foodcourt.api.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.util.Map;

@Configuration
@WebFilter("/**")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityHeadersFilter implements Filter {

    private static final Map<String, String> SECURITY_HEADERS = Map.of(
            "Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'",
            "Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload",
            "X-Content-Type-Options", "nosniff",
            "Referrer-Policy", "strict-origin-when-cross-origin",
            HttpHeaders.SERVER, "",
            HttpHeaders.CACHE_CONTROL, "no-store",
            HttpHeaders.PRAGMA, "no-cache"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        SECURITY_HEADERS.forEach(httpResponse::setHeader);
        chain.doFilter(request, response);
    }
}
