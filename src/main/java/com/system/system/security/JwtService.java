package com.system.system.security;

import com.system.system.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration}") long expiration) {

        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.expiration = expiration;
    }

    // Gerar token
    public String gerarToken(Usuario usuario) {

        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expiration);

        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("idUsuario", usuario.getIdUsuario().toString())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(secretKey)
                .compact();
    }

    // Extrair e-mail do token
    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    // Extrair ID do usuário
    public String extrairIdUsuario(String token) {
        return extrairClaim(
                token,
                claims -> claims.get("idUsuario", String.class)
        );
    }

    // Extrair informações do token
    private <T> T extrairClaim(
            String token,
            Function<Claims, T> resolver) {

        Claims claims = extrairTodosClaims(token);
        return resolver.apply(claims);
    }

    private Claims extrairTodosClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validar token
    public boolean tokenValido(
            String token,
            UserDetails usuario) {

        String email = extrairEmail(token);

        return email.equals(usuario.getUsername())
                && extrairTodosClaims(token)
                .getExpiration()
                .after(new Date());
    }
}
