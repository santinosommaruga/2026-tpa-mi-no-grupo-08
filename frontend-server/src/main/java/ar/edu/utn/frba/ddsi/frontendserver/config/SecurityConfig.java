package ar.edu.utn.frba.ddsi.frontendserver.config;

import ar.edu.utn.frba.ddsi.frontendserver.providers.CustomAuthProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Seguridad para el Frontend Server (DonaTrack).
 * - Autenticación con CustomAuthProvider y soporte para Social Login (Google).
 * - Redirección inteligente post-login: Administradores a /admin/dashboard, demás usuarios a /mapa-donaciones.html.
 * - Persistencia de sesión con cookies HTTP y soporte para 'Recordarme' (Remember-Me) durante 30 días.
 * - Cierre de sesión limpio (/logout) que invalida sesión y elimina cookies de forma nativa sin dependencias extra.
 */
@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(provider)
                .build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> User.builder()
                .username(username)
                .password("")
                .authorities("ROLE_USER")
                .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Deshabilitar la protección CSRF específicamente para el endpoint de Google Login
                .csrf(csrf -> csrf.ignoringRequestMatchers("/auth/google"))
                .authorizeHttpRequests(auth -> auth
                        // 1. Rutas públicas de la aplicación
                        .requestMatchers("/", "/index", "/index.html", "/mapa-donaciones.html", "/registro.html", "/registro", "/templates/registro.html", "/legal.html").permitAll()

                        // 2. Rutas de autenticación y manejo de errores
                        .requestMatchers("/login", "/auth/google", "/error", "/404", "/403").permitAll()

                        // 3. Recursos estáticos (CSS, JS, Imágenes, Favicon, Webjars) y fotos de evidencia de las entregas
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/img/**", "/favicon.ico", "/webjars/**", "/fotos/**").permitAll()

                        // 4. Secciones según rol
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // 5. Cualquier otra ruta requiere estar autenticado
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean isAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                            if (isAdmin) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                              String rol = (String) request.getSession().getAttribute("rol");
                              if ("DONANTE".equalsIgnoreCase(rol)) {
                                response.sendRedirect("/donante/dashboard");
                              } else if ("ENTIDAD".equalsIgnoreCase(rol)) {
                                response.sendRedirect("/entidad/dashboard");
                              } else {
                                response.sendRedirect("/mapa-donaciones.html");
                              }
                            }
                        })
                        .permitAll()
                )
                .rememberMe(remember -> remember
                        .key("donatrack-remember-me-key-2026")
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(60 * 60 * 24 * 30) // 30 días de persistencia
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID", "remember-me")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendRedirect("/login?unauthorized")
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendRedirect("/403")
                        )
                );

        return http.build();
    }
}