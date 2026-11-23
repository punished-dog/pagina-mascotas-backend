package cl.guaumiau.usuarios.security;

import cl.guaumiau.usuarios.model.Usuario;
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

    public static final String TIPO_ACCESO = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final Duration duracionAcceso;
    private final Duration duracionRefresh;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.minutos-acceso:15}") long minutosAcceso,
                      @Value("${jwt.dias-refresh:7}") long diasRefresh) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracionAcceso = Duration.ofMinutes(minutosAcceso);
        this.duracionRefresh = Duration.ofDays(diasRefresh);
    }

    public String generarAccessToken(Usuario usuario) {
        return crear(usuario, TIPO_ACCESO, duracionAcceso);
    }

    public String generarRefreshToken(Usuario usuario) {
        return crear(usuario, TIPO_REFRESH, duracionRefresh);
    }

    public long segundosAcceso() {
        return duracionAcceso.toSeconds();
    }

    public Claims validar(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public UsuarioToken leerUsuario(Claims claims) {
        Number id = (Number) claims.get("id");
        return new UsuarioToken(id.longValue(), claims.getSubject(), claims.get("rol", String.class));
    }

    private String crear(Usuario usuario, String tipo, Duration duracion) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("id", usuario.getId())
                .claim("rol", usuario.getRol().name())
                .claim("tipo", tipo)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(clave)
                .compact();
    }
}
