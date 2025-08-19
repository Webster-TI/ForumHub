package br.com.alura.ForumHub.security;

import br.com.alura.ForumHub.domain.usuario.Usuario;
import br.com.alura.ForumHub.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(SecurityFilter.class);

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    // Endpoints públicos
    private static final Set<String> PUBLIC_ENDPOINTS = Set.of(
            "/api/login",
            "/api/register"
    );

    public SecurityFilter(TokenService tokenService,
                          UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();  // usa servletPath em vez de URI

        logger.debug("Interceptando requisição: [{} {}]", request.getMethod(), path);

        // 1) Pula o filtro completamente para endpoints públicos e OPTIONS
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())
                || PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith)) {

            logger.debug("Requisição pública ou OPTIONS liberada: [{} {}]", request.getMethod(), path);
            filterChain.doFilter(request, response);
            return;
        }

        // 2) Extrai o token JWT
        String token = extrairToken(request);
        if (token != null) {
            autenticarUsuario(token, request);
        } else {
            logger.debug("Nenhum token JWT presente no header Authorization");
        }

        // 3) Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }

    private String extrairToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    private void autenticarUsuario(String token, HttpServletRequest request) {
        try {
            if (!tokenService.isTokenValido(token)) {
                logger.warn("Token JWT inválido ou expirado");
                return;
            }

            String email = tokenService.getSubject(token);
            usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                logger.info("Usuário autenticado: {}", usuario.getEmail());
                setAuthentication(usuario, request);
            });

        } catch (Exception e) {
            logger.error("Erro ao autenticar com JWT: {}", e.getMessage(), e);
        }
    }

    private void setAuthentication(Usuario usuario, HttpServletRequest request) {
        var auth = new UsernamePasswordAuthenticationToken(
                usuario, null, usuario.getAuthorities()
        );
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
