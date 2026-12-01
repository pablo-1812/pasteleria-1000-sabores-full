package com.duoc.pasteleria.usuario.config.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Seguridad por roles, sin sesión (stateless).
 *
 * Los otros servicios copian TODO el paquete config/security y solo cambian el método
 * {@link #reglasDeRutas}. El resto de la clase queda igual.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
            @Value("${app.internal-key:}") String internalKey) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())   // usa el CorsConfig (WebMvcConfigurer) del servicio
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new RestAuthenticationEntryPoint())  // 401
                        .accessDeniedHandler(new RestAccessDeniedHandler()))           // 403
                .authorizeHttpRequests(SecurityConfig::reglasDeRutas)
                .addFilterBefore(new InternalKeyFilter(internalKey), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // =====================================================================
    //  ÚNICA PARTE QUE CAMBIA EN CADA SERVICIO: reglas de rutas
    //  (versión de usuario-service)
    // =====================================================================
    private static void reglasDeRutas(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry rutas) {
        rutas
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()               // preflight CORS
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/v1/auth/**").permitAll()                       // register, login, refresh
                .requestMatchers("/api/v1/internal/**").permitAll()                   // protegido por InternalKeyFilter
                .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")              // CRUD de usuarios
                .anyRequest().authenticated();
    }
}
