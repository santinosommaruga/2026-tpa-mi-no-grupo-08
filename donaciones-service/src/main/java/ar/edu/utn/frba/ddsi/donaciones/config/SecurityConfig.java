package ar.edu.utn.frba.ddsi.donaciones.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos y login público
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                // Ejemplo: Acceso a alumnos: ADMIN Y DOCENTE
                //.requestMatchers("/alumnos/**").hasAnyRole("ADMIN", "DOCENTE")
                // Lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .defaultSuccessUrl("/index", true)
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                // Usuario no autenticado -> redirigir a login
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
