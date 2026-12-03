package com.cineluciernaga.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    //Rutas que puede ver cualquier visitante sin iniciar sesión
    private static final String[] RUTAS_PUBLICAS = {
        "/", "/inicio", "/cartelera", "/contacto", "/registro/**", "/login",
        "/acceso_denegado", "/css/**", "/js/**", "/img/**", "/webjars/**", "/error"
    };

    //Este método genera el proceso de autorización; las reglas se evalúan en orden
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginExitosoHandler loginExitosoHandler)
            throws Exception {
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers(RUTAS_PUBLICAS).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reservas/**").hasRole("USUARIO")
                .anyRequest().authenticated()
        ).formLogin(form -> form //Formulario de login propio, se autentica con el correo
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(loginExitosoHandler)
                .failureHandler((request, response, exception) -> {
                    //Una cuenta desactivada recibe un mensaje distinto al de clave incorrecta
                    String motivo = exception instanceof DisabledException ? "inactiva" : "error";
                    response.sendRedirect(request.getContextPath() + "/login?" + motivo + "=true");
                })
                .permitAll()
        ).logout(logout -> logout //Cierre de sesión con invalidación
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions //Página amigable para accesos no permitidos
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );
        //CSRF queda activado por defecto: Thymeleaf agrega el token en cada formulario con th:action
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService) throws Exception {
        build.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}
