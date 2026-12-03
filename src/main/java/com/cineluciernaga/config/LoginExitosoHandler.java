package com.cineluciernaga.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

//Después del login: ADMIN va al panel de administración y USUARIO a la cartelera
@Component
public class LoginExitosoHandler implements AuthenticationSuccessHandler {

    private static final String ROL_ADMIN = "ROLE_ADMIN";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(permiso -> ROL_ADMIN.equals(permiso.getAuthority()));
        String destino = esAdmin ? "/admin" : "/cartelera";
        response.sendRedirect(request.getContextPath() + destino);
    }
}
