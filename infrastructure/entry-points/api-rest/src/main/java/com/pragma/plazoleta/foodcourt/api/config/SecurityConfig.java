package com.pragma.plazoleta.foodcourt.api.config;

import com.pragma.plazoleta.foodcourt.api.error.SecurityErrorHandler;
import com.pragma.plazoleta.foodcourt.api.router.DishRouterRest;
import com.pragma.plazoleta.foodcourt.api.router.OrderRouterRest;
import com.pragma.plazoleta.foodcourt.api.router.RestaurantRouterRest;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    private static final String ROLE_CLAIM = "role";
    private static final String NO_AUTHORITY_PREFIX = "";
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String[] PUBLIC_PATHS = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/health/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityErrorHandler securityErrorHandler) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        .requestMatchers(HttpMethod.POST, RestaurantRouterRest.RESTAURANTS_PATH)
                        .hasAuthority(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.GET, RestaurantRouterRest.RESTAURANTS_PATH)
                        .hasAuthority(Role.CLIENT.name())
                        .requestMatchers(HttpMethod.GET, RestaurantRouterRest.RESTAURANT_BY_ID_PATH)
                        .hasAuthority(Role.OWNER.name())
                        .requestMatchers(HttpMethod.POST, DishRouterRest.DISHES_PATH)
                        .hasAuthority(Role.OWNER.name())
                        .requestMatchers(HttpMethod.GET, DishRouterRest.DISHES_PATH)
                        .hasAuthority(Role.CLIENT.name())
                        .requestMatchers(
                                HttpMethod.PATCH, DishRouterRest.DISH_BY_ID_PATH, DishRouterRest.DISH_STATUS_PATH)
                        .hasAuthority(Role.OWNER.name())
                        .requestMatchers(HttpMethod.POST, OrderRouterRest.ORDERS_PATH)
                        .hasAuthority(Role.CLIENT.name())
                        .requestMatchers(HttpMethod.GET, OrderRouterRest.ORDERS_PATH)
                        .hasAuthority(Role.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, OrderRouterRest.ORDER_ASSIGN_PATH,
                                OrderRouterRest.ORDER_READY_PATH, OrderRouterRest.ORDER_DELIVER_PATH)
                        .hasAuthority(Role.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, OrderRouterRest.ORDER_CANCEL_PATH)
                        .hasAuthority(Role.CLIENT.name())
                        .requestMatchers(HttpMethod.GET, OrderRouterRest.ORDER_TRACES_PATH)
                        .hasAuthority(Role.CLIENT.name())
                        .requestMatchers(HttpMethod.GET, OrderRouterRest.ORDER_EFFICIENCY_PATH)
                        .hasAuthority(Role.OWNER.name())
                        .anyRequest().denyAll())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
        SecretKey secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    private static JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix(NO_AUTHORITY_PREFIX);

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return authenticationConverter;
    }
}
