package cl.guaumiau.ventas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey clave;

    public JwtService(@Value("${jwt.secreto}") String secreto) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public Claims validar(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public UsuarioToken leerUsuario(Claims claims) {
        Number id = (Number) claims.get("id");
        return new UsuarioToken(id.longValue(), claims.getSubject(), claims.get("rol", String.class));
    }

    public String tokenServicio() {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject("ms-ventas")
                .claim("id", 0)
                .claim("rol", "SERVICIO")
                .claim("tipo", "servicio")
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(Duration.ofMinutes(1))))
                .signWith(clave)
                .compact();
    }
}
