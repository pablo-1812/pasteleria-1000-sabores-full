package com.duoc.pasteleria.security;

import com.duoc.pasteleria.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Reglas de acceso por rol para TODOS los endpoints del backend.
 *   Público ............ login/registro/refresh, ver productos, categorías y cupones, Swagger
 *   ADMIN .............. CRUD de usuarios, productos, categorías; editar/eliminar boletas y detalles
 *   ADMIN, VENDEDOR .... ver todas las boletas y detalles
 *   CLIENTE, ADMIN ..... comprar y ver "mis boletas"
 * Sin token o token vencido -> 401. Token válido pero rol sin permiso -> 403.
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "API Pastelería 1000 Sabores", version = "v1",
        description = "Usuarios, categorías, productos, boletas y detalles de boleta. "
                + "Para probar endpoints protegidos: haz login, copia el accessToken y pégalo en Authorize."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/", "/error").permitAll()
                .requestMatchers("/doc/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Autenticación
                .requestMatchers("/api/v1/auth/**").permitAll()

                // Catálogo: cualquiera lo ve, solo ADMIN lo modifica
                .requestMatchers(HttpMethod.GET, "/api/v1/productos/**", "/api/v1/categorias/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/cupones/**").permitAll()
                .requestMatchers("/api/v1/productos/**", "/api/v1/categorias/**").hasRole("ADMIN")

                // Usuarios
                .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")

                // Boletas
                .requestMatchers(HttpMethod.POST, "/api/v1/boletas").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/mias").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/*").authenticated() // CLIENTE solo la suya (lo valida el service)
                .requestMatchers("/api/v1/boletas/**").hasRole("ADMIN")

                // Detalles de boleta
                .requestMatchers(HttpMethod.GET, "/api/v1/detalles-boleta/**").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers("/api/v1/detalles-boleta/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        escribirError(req, res, 401, "Unauthorized", "Token ausente, inválido o vencido"))
                .accessDeniedHandler((req, res, ex) ->
                        escribirError(req, res, 403, "Forbidden", "No tienes permisos para esta operación")))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Evita que Spring cree un usuario en memoria con contraseña generada. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return email -> usuarioRepository.findByEmail(email)
                .map(u -> User.withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRol()).build())
                .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    /** CORS: solo los orígenes del frontend definidos en cors.origins. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${cors.origins}") List<String> origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private static void escribirError(HttpServletRequest req, HttpServletResponse res, int status, String error,
                                      String mensaje) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + mensaje + "\",\"path\":\""
                + req.getRequestURI() + "\"}");
    }
}
