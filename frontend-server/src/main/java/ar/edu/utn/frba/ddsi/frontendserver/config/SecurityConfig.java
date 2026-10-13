package ar.edu.utn.frba.ddsi.frontendserver.config;

import ar.edu.utn.frba.ddsi.frontendserver.providers.CustomAuthProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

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
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Deshabilitar la protección CSRF específicamente para el endpoint de Google Login
                .csrf(csrf -> csrf.ignoringRequestMatchers("/auth/google"))
                .authorizeHttpRequests(auth -> auth
                        // 1. Rutas públicas de la aplicación
                        .requestMatchers("/", "/index", "/index.html", "/mapa-donaciones.html", "/registro.html", "/legal.html").permitAll()

                        // 2. Rutas de autenticación y manejo de errores
                        .requestMatchers("/login", "/auth/google", "/error", "/404", "/403").permitAll()

                        // 3. Recursos estáticos (CSS, JS, Imágenes, Favicon, Webjars)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/img/**", "/favicon.ico", "/webjars/**").permitAll()

                        // 4. Secciones según rol
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // 5. Cualquier otra ruta requiere estar autenticado
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/admin/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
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
