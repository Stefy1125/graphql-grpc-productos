package com.stefhany.graphql_grpc_firebase.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/graphiql/**", "/graphiql", "/vendor/**").permitAll() // UI de prueba
            .requestMatchers("/actuator/**").permitAll()
            .requestMatchers("/graphql").permitAll() // Permitimos acceso; el filtro añadirá autenticación si hay token
            .anyRequest().permitAll()
        )
        .addFilterBefore(new FirebaseAuthFilter(), org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}