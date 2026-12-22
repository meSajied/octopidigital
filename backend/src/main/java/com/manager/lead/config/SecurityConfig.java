package com.manager.lead.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  return http.csrf(AbstractHttpConfigurer::disable)
   .httpBasic(AbstractHttpConfigurer::disable).formLogin(AbstractHttpConfigurer::disable)
   .logout(AbstractHttpConfigurer::disable).cors(cors -> {})
   .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()).build();
 }
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.frontend.origin}") String origin) {
  CorsConfiguration c = new CorsConfiguration();
  c.setAllowedOrigins(List.of(origin));
  c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
  c.setAllowedHeaders(List.of("Content-Type","Accept"));
  UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
  source.registerCorsConfiguration("/api/**",c);
  return source;
 }
}
