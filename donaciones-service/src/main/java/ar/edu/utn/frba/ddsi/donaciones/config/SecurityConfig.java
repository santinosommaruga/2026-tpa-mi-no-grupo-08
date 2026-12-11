package ar.edu.utn.frba.ddsi.donaciones.config;

import ar.edu.utn.frba.ddsi.donaciones.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.ddsi.donaciones.utils.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado")
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado")
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        // 1. Endpoints públicos de métricas y donaciones destacadas para la Landing Page
                        .requestMatchers("/metricas/**").permitAll()

                        // 2. Endpoints públicos de autenticación
                        .requestMatchers("/api/auth/**").permitAll()

                        // 3. Documentación Swagger / OpenAPI
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // 4. Endpoints de donantes, entidades beneficiarias y representantes consumidos entre servicios
                        .requestMatchers(HttpMethod.GET, "/donantes/*/donaciones/segmentadas", "/subcategorias/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/donaciones/segmentadas/*/estado").permitAll()
                        .requestMatchers("/donantes/**", "/entidades-beneficiarias/**", "/representantes/**").permitAll()

                        // 5. Actuator para Prometheus
                        .requestMatchers("/actuator/**").permitAll()

                        // 6. GraphQL
                        .requestMatchers("/graphql", "/graphiql/**").permitAll()

                        // 7. Solo la persona administradora puede ejecutar o confirmar el matchmaking
                        .requestMatchers(HttpMethod.POST, "/donaciones/segmentadas/propuestas-asignacion").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/donaciones/segmentadas/propuestas-asignacion/*").hasRole("ADMIN")

                        // 8. Cualquier otra petición requiere autenticación con JWT
                        .anyRequest().authenticated()
                    )
                .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
