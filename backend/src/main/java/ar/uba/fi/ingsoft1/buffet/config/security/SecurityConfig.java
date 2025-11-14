package ar.uba.fi.ingsoft1.buffet.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity(debug = false)
public class SecurityConfig {

    public static final String USER_ROLE = "USER";
    public static final String EMPLOYEE_ROLE = "EMPLOYEE";
    public static final String ADMIN_ROLE = "ADMIN";

    public static final String[] PUBLIC_ENDPOINTS = {"/sessions", "/purchasables", "/password-resets"};

    private final JwtAuthFilter authFilter;

    @Autowired
    SecurityConfig(JwtAuthFilter authFilter) {
        this.authFilter = authFilter;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.POST, "/users", "/users/verification-requests", "users/v2").permitAll()
                        .requestMatchers("/users/profile").permitAll()
                        .requestMatchers("users/credit").permitAll()

                        .requestMatchers(HttpMethod.PATCH, "/orders/**").hasAnyRole(EMPLOYEE_ROLE, ADMIN_ROLE)
                        .requestMatchers("/users", "/orders/**").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)

                        .requestMatchers(HttpMethod.GET, "/ingredients", "/ingredients/*").hasAnyRole(EMPLOYEE_ROLE, ADMIN_ROLE)
                        .requestMatchers(HttpMethod.PATCH, "/ingredients/*").hasAnyRole(EMPLOYEE_ROLE, ADMIN_ROLE)

                        .requestMatchers("/purchasables/**").hasRole(ADMIN_ROLE)
                        .requestMatchers("/ingredients/**").hasRole(ADMIN_ROLE)
                        .requestMatchers("/users/**").hasRole(ADMIN_ROLE)

                        // TODO: verificar permisos
//                        .requestMatchers(HttpMethod.GET, "/promos").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)
//                        .requestMatchers(HttpMethod.PUT, "/promos").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)
//                        .requestMatchers(HttpMethod.POST, "/promos/applicables").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)
//                        .requestMatchers(HttpMethod.POST, "/promos").hasRole(ADMIN_ROLE)
//                        .requestMatchers(HttpMethod.DELETE, "/promos/**").hasRole(ADMIN_ROLE)

                        .requestMatchers("/promos").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)
                        .requestMatchers("/promos/**").hasAnyRole(USER_ROLE, EMPLOYEE_ROLE, ADMIN_ROLE)

                        .anyRequest().denyAll())
                .sessionManagement(sessionManager -> sessionManager
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
