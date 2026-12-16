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
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

/**
 * Configuración de Seguridad para el Frontend Server (DonaTrack).
 * - Autenticación con CustomAuthProvider y soporte para Social Login (Google).
 * - Redirección inteligente post-login según el rol del usuario.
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
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/auth/google", "/donantes/importacion/**",
                        "/entidad/**", "/donante/**", "/admin/**", "/registro/**"
                ))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index", "/index.html",
                                "/mapa-donaciones.html", "/mapa-donaciones",
                                "/registro.html", "/registro", "/registro/**", "/templates/registro.html",
                                "/registro-google.html", "/registro-google", "/templates/registro-google.html",
                                "/legal.html", "/legal", "/privacidad", "/terminos",
                                "/landing/**"
                        ).permitAll()
                        .requestMatchers("/login", "/auth/google", "/error", "/404", "/403").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/img/**", "/favicon.ico", "/webjars/**", "/fotos/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/chofer/**").hasRole("REPARTIDOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            SavedRequest pedidoGuardado = new HttpSessionRequestCache().getRequest(request, response);
                            if (pedidoGuardado != null && pedidoGuardado.getRedirectUrl().contains("/mapa/")) {
                                response.sendRedirect(pedidoGuardado.getRedirectUrl());
                                return;
                            }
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
                                } else if ("REPARTIDOR".equalsIgnoreCase(rol)) {
                                    response.sendRedirect("/chofer/ruta");
                                }else {
                                    response.sendRedirect("/mapa-donaciones");
                                }
                            }
                        })
                        .permitAll()
                )
                .rememberMe(remember -> remember
                        .key("donatrack-remember-me-key-2026")
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(60 * 60 * 24 * 30)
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
