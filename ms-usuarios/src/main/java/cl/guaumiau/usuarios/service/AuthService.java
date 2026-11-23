package cl.guaumiau.usuarios.service;

import cl.guaumiau.usuarios.dto.LoginRequest;
import cl.guaumiau.usuarios.dto.RegistroRequest;
import cl.guaumiau.usuarios.dto.TokenResponse;
import cl.guaumiau.usuarios.dto.UsuarioResponse;
import cl.guaumiau.usuarios.exception.CredencialesInvalidasException;
import cl.guaumiau.usuarios.model.Rol;
import cl.guaumiau.usuarios.model.Usuario;
import cl.guaumiau.usuarios.repository.UsuarioRepository;
import cl.guaumiau.usuarios.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String MENSAJE_LOGIN = "Correo o contraseña incorrectos";

    private final UsuarioRepository repositorio;
    private final UsuarioService usuarioService;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository repositorio, UsuarioService usuarioService,
                       PasswordEncoder encoder, JwtService jwtService) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest datos) {
        Usuario usuario = repositorio.findByCorreoIgnoreCase(datos.correo().trim())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_LOGIN));
        if (!encoder.matches(datos.password(), usuario.getPassword())) {
            throw new CredencialesInvalidasException(MENSAJE_LOGIN);
        }
        return generarTokens(usuario);
    }

    @Transactional
    public TokenResponse registrar(RegistroRequest datos) {
        String run = usuarioService.validarRunYCorreo(datos.run(), datos.correo(), null);
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(datos.correo().trim().toLowerCase());
        usuario.setPassword(encoder.encode(datos.password()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion().trim());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        return generarTokens(repositorio.save(usuario));
    }

    public TokenResponse renovar(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.validar(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new CredencialesInvalidasException("La sesión expiró, vuelve a iniciar sesión");
        }
        if (!JwtService.TIPO_REFRESH.equals(claims.get("tipo", String.class))) {
            throw new CredencialesInvalidasException("Para renovar la sesión se necesita un refresh token");
        }
        Long id = jwtService.leerUsuario(claims).id();
        Usuario usuario = repositorio.findById(id)
                .orElseThrow(() -> new CredencialesInvalidasException("La cuenta ya no existe"));
        return generarTokens(usuario);
    }

    private TokenResponse generarTokens(Usuario usuario) {
        return new TokenResponse(
                jwtService.generarAccessToken(usuario),
                jwtService.generarRefreshToken(usuario),
                "Bearer",
                jwtService.segundosAcceso(),
                UsuarioResponse.desde(usuario));
    }
}
