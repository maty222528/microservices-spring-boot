
package com.matias.user_service.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Obtener el header Authorization
        final String authHeader =
                request.getHeader("Authorization");

        // 2. Verificar que sea un Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraer el JWT
        String jwt = authHeader.substring(7);

        try {

            // 4. Extraer el email del token
            String email = jwtService.extractUsername(jwt);

            // 5. Verificar si todavía no existe autenticación
            if (email != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                // 6. Buscar el usuario en la base de datos
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);

                // 7. Validar el token
                if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {

                    // 8. Crear la autenticación
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // 9. Registrar autenticación
                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);
                }
            }

        } catch (io.jsonwebtoken.JwtException |
                    AuthenticationException |
                    IllegalArgumentException ex) {

            // Token inválido, expirado o mal formado.
            // No autenticamos la solicitud.
            SecurityContextHolder.clearContext();
        }

        // 10. Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
