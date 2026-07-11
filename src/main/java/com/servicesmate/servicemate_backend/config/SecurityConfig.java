package com.servicesmate.servicemate_backend.config;

import com.servicesmate.servicemate_backend.jwt.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ✅ Allow all preflight OPTIONS requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ✅ Auth endpoints — public
                        .requestMatchers("/api/auth/**").permitAll()

                        // ✅ Provider self profile — JWT required (must be before public /api/providers/**)
                        .requestMatchers(HttpMethod.GET,    "/api/providers/me").authenticated()

                        // ✅ Providers — public GET
                        .requestMatchers(HttpMethod.GET,    "/api/providers/**").permitAll()
                        .requestMatchers(HttpMethod.PUT,    "/api/providers/**").permitAll()

                        // ✅ Services — all methods public (was only GET before — this was the bug)
                        .requestMatchers(HttpMethod.GET,    "/api/services/**").permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/services/**").permitAll()
                        .requestMatchers(HttpMethod.PUT,    "/api/services/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/services/**").permitAll()

                        // ✅ Categories — all methods public
                        .requestMatchers(HttpMethod.GET,    "/api/categories/**").permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/categories/**").permitAll()
                        .requestMatchers(HttpMethod.PUT,    "/api/categories/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").permitAll()

                        // ✅ Admin stats — public for now
                        .requestMatchers(HttpMethod.GET,    "/api/admin/**").permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/admin/**").permitAll()

                        // 🔒 Everything else requires a valid JWT token
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }
}