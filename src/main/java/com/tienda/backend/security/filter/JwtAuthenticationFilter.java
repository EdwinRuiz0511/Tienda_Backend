package com.tienda.backend.security.filter;

import com.tienda.backend.security.serviceSecurity.CustomUserDetailsService;
import com.tienda.backend.security.serviceSecurity.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // 1. IGNORAR ENDPOINTS PÚBLICOS: Endpoints bajo "/auth" son públicos, se omite validación de token
        String endpoint = request.getServletPath();
        if (endpoint.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Obtiene el header Authorization y valida que tenga formato "Bearer <token>".
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);                                                               // Extrae el JWT puro, sin el prefijo "Bearer "
        if (jwtService.tokenEsValido(token)) {                                                                          // Primero valida de forma segura que el token no esté vencido ni falsificado.(ya tiene try/catch adentro)
            String username = jwtService.extraerUsername(token);                                                        // Solo si es válido, extrae el username

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {                   // Seguridad: Solo autenticamos si el contexto está vacío. Si ya hay un usuario, no volvemos a consultar la BD ni sobrescribimos la sesión.
                try {
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);                    // Carga los datos reales del usuario desde la base de datos

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken             // Aquí es donde se recibe tu carnet de identidad oficial. El carnet dice: "Edwin, con roles ROLE_USER
                            (userDetails, null, userDetails.getAuthorities());

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));                   // Asocia detalles de la petición (IP, sesión) a la autenticación
                    SecurityContextHolder.getContext().setAuthentication(authToken);                                    // Guarda la autenticación: de acá en adelante, el usuario queda identificado

                } catch (UsernameNotFoundException e) {
                    log.warn("Token valido de un usuario que ya no existe: {}", username);
                }
            }
        }
        filterChain.doFilter(request, response);                                                                        // Continuar con la petición                                                                      // Continuar con la petición
    }
}

/**

request → lo que entra del cliente.
response → lo que sale hacia el cliente.
filterChain → el mecanismo para decidir si la petición sigue adelante o se corta en tu filtro.

getServletPath() → te dice qué endpoint se está llamando.
            Ejemplo: Si el cliente pide http://localhost:8080/auth/login → getServletPath() devuelve /auth/login.
                     Si pide http://localhost:8080/productos/123 → devuelve /productos/123.

startsWith("/auth") → es un método de String en Java que verifica si una cadena empieza con un texto específico.
            Ejemplo: "/auth/login".startsWith("/auth") // true
                     "/auth/register".startsWith("/auth") // true
                     "/productos/123".startsWith("/auth") // false

Authorization → el header estándar donde viaja el token.

Bearer → el esquema que define que el contenido del header es un JWT válido.

*/
