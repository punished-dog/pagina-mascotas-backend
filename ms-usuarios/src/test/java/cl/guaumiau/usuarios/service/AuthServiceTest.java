package cl.guaumiau.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cl.guaumiau.usuarios.dto.LoginRequest;
import cl.guaumiau.usuarios.dto.RegistroRequest;
import cl.guaumiau.usuarios.dto.TokenResponse;
import cl.guaumiau.usuarios.exception.CredencialesInvalidasException;
import cl.guaumiau.usuarios.model.Rol;
import cl.guaumiau.usuarios.model.Usuario;
import cl.guaumiau.usuarios.repository.UsuarioRepository;
import cl.guaumiau.usuarios.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123";

    @Mock
    private UsuarioRepository repositorio;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService(SECRETO, 15, 7);
    private AuthService authService;

    @BeforeEach
    void preparar() {
        UsuarioService usuarioService = new UsuarioService(repositorio, encoder);
        authService = new AuthService(repositorio, usuarioService, encoder, jwtService);
    }

    @Test
    void elRegistroGuardaLaPasswordEncriptadaYSiempreCreaUnCliente() {
        when(repositorio.findByRun("19000015K")).thenReturn(Optional.empty());
        when(repositorio.findByCorreoIgnoreCase("juan@gmail.com")).thenReturn(Optional.empty());
        when(repositorio.save(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            u.setId(10L);
            return u;
        });
        RegistroRequest datos = new RegistroRequest("19000015K", "Juan", "Perez", "juan@gmail.com", "juan123",
                "Region Metropolitana de Santiago", "Maipu", "Calle 1", null, "ADMIN");

        TokenResponse respuesta = authService.registrar(datos);

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        org.mockito.Mockito.verify(repositorio).save(guardado.capture());
        assertEquals(Rol.CLIENTE, guardado.getValue().getRol());
        assertNotEquals("juan123", guardado.getValue().getPassword());
        assertTrue(encoder.matches("juan123", guardado.getValue().getPassword()));
        assertEquals("CLIENTE", respuesta.usuario().rol());
        assertNotNull(respuesta.accessToken());
    }

    @Test
    void elLoginConPasswordIncorrectaYConCorreoInexistenteDaElMismoMensaje() {
        when(repositorio.findByCorreoIgnoreCase("admin@duoc.cl")).thenReturn(Optional.of(usuario(1L, "admin123")));
        when(repositorio.findByCorreoIgnoreCase("nadie@duoc.cl")).thenReturn(Optional.empty());

        CredencialesInvalidasException malaPassword = assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("admin@duoc.cl", "otra")));
        CredencialesInvalidasException sinCuenta = assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("nadie@duoc.cl", "admin123")));

        assertEquals(malaPassword.getMessage(), sinCuenta.getMessage());
    }

    @Test
    void elLoginCorrectoEntregaDosTokensDistintos() {
        when(repositorio.findByCorreoIgnoreCase("admin@duoc.cl")).thenReturn(Optional.of(usuario(1L, "admin123")));

        TokenResponse respuesta = authService.login(new LoginRequest("admin@duoc.cl", "admin123"));

        assertNotEquals(respuesta.accessToken(), respuesta.refreshToken());
        assertEquals("access", jwtService.validar(respuesta.accessToken()).get("tipo"));
        assertEquals("refresh", jwtService.validar(respuesta.refreshToken()).get("tipo"));
    }

    @Test
    void unAccessTokenNoSirveParaRenovarLaSesion() {
        String access = jwtService.generarAccessToken(usuario(1L, "admin123"));

        assertThrows(CredencialesInvalidasException.class, () -> authService.renovar(access));
    }

    @Test
    void unRefreshTokenValidoEntregaTokensNuevos() {
        Usuario admin = usuario(1L, "admin123");
        when(repositorio.findById(1L)).thenReturn(Optional.of(admin));

        TokenResponse respuesta = authService.renovar(jwtService.generarRefreshToken(admin));

        assertEquals("admin@duoc.cl", respuesta.usuario().correo());
    }

    @Test
    void unTokenAlteradoNoSirveParaRenovar() {
        String refresh = jwtService.generarRefreshToken(usuario(1L, "admin123"));

        String[] partes = refresh.split("\\.");
        String alterado = partes[0] + "." + partes[1] + "." + new StringBuilder(partes[2]).reverse();

        assertThrows(CredencialesInvalidasException.class, () -> authService.renovar(alterado));
    }

    private Usuario usuario(Long id, String password) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setRun("190110222");
        u.setNombre("Ana");
        u.setApellidos("Soto");
        u.setCorreo("admin@duoc.cl");
        u.setPassword(encoder.encode(password));
        u.setRol(Rol.ADMIN);
        return u;
    }
}
