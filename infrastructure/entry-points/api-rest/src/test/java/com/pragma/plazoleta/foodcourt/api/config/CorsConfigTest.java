package com.pragma.plazoleta.foodcourt.api.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.CorsFilter;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTest {

    private static final String ALLOWED_ORIGIN = "http://localhost:4200";
    private static final String REQUESTED_HEADERS = "Content-Type, Authorization";

    private final FilterRegistrationBean<CorsFilter> corsFilterRegistration =
            new CorsConfig().corsFilter(List.of(ALLOWED_ORIGIN));

    private static MockHttpServletRequest preflightRequest(String origin, String method) {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/restaurants");
        request.addHeader(HttpHeaders.ORIGIN, origin);
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method);
        return request;
    }

    private MockHttpServletResponse sendThroughFilter(MockHttpServletRequest request)
            throws ServletException, IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        corsFilterRegistration.getFilter().doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void shouldRegisterFilterWithHighestPrecedence() {
        assertThat(corsFilterRegistration.getOrder()).isEqualTo(Ordered.HIGHEST_PRECEDENCE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "GET", "PATCH"})
    void shouldAllowPreflightFromAllowedOriginWithAnyRequestedHeader(String method)
            throws ServletException, IOException {
        MockHttpServletRequest request = preflightRequest(ALLOWED_ORIGIN, method);
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, REQUESTED_HEADERS);

        MockHttpServletResponse response = sendThroughFilter(request);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
        assertThat(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)).isEqualTo(ALLOWED_ORIGIN);
        assertThat(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS)).isEqualTo("true");
        assertThat(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS))
                .containsIgnoringCase("Content-Type")
                .containsIgnoringCase("Authorization");
    }

    @Test
    void shouldRejectPreflightFromUnknownOrigin() throws ServletException, IOException {
        MockHttpServletResponse response = sendThroughFilter(preflightRequest("http://unknown.com", "POST"));

        assertThat(response.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldRejectPreflightForMethodNotAllowed() throws ServletException, IOException {
        MockHttpServletResponse response = sendThroughFilter(preflightRequest(ALLOWED_ORIGIN, "DELETE"));

        assertThat(response.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }
}
