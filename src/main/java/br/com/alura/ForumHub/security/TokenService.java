package br.com.alura.ForumHub.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${api.security.token.expiration}")
    private long expirationMinutes;

    /** Retorna o algoritmo configurado */
    private Algorithm getAlgorithm() {
        return Algorithm.HMAC256(secret);
    }

    /** Retorna o verificador de tokens */
    private JWTVerifier getVerifier() {
        return JWT.require(getAlgorithm()).build();
    }

    /** Gera token JWT para o usuário */
    public String gerarToken(String subject) {
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expirationMinutes * 60);

        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiration))
                .sign(getAlgorithm());
    }

    /** Extrai o subject (email) do token */
    public String getSubject(String token) {
        try {
            return getVerifier().verify(token).getSubject();
        } catch (JWTVerificationException e) {
            throw new RuntimeException("Token inválido ou expirado", e);
        }
    }

    /** Verifica se o token ainda é válido */
    public boolean isTokenValido(String token) {
        try {
            getVerifier().verify(token);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }

    /** Retorna autenticação pronta (usada em testes) */
    @SuppressWarnings("unchecked")
    public UsernamePasswordAuthenticationToken getAuthentication(String token, Object principal, Object authorities) {
        return new UsernamePasswordAuthenticationToken(principal, null, (java.util.Collection) authorities);
    }
}
