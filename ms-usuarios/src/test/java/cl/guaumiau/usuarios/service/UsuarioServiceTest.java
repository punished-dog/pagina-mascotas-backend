package cl.guaumiau.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.guaumiau.usuarios.dto.UsuarioRequest;
import cl.guaumiau.usuarios.exception.DatosInvalidosException;
import cl.guaumiau.usuarios.exception.ReglaNegocioException;
import cl.guaumiau.usuarios.model.Rol;
import cl.guaumiau.usuarios.model.Usuario;
import cl.guaumiau.usuarios.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repositorio;

    private UsuarioService usuarioService;

    @BeforeEach
    void preparar() {
        usuarioService = new UsuarioService(repositorio, new BCryptPasswordEncoder());
    }

    @Test
    void noPermiteUnRunInvalido() {
        UsuarioRequest datos = datos("190110223", "otro@duoc.cl", "clave1");

        assertThrows(DatosInvalidosException.class, () -> usuarioService.crear(datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void noPermiteUnCorreoRepetido() {
        Usuario existente = new Usuario();
        existente.setId(5L);
        when(repositorio.findByRun("123456785")).thenReturn(Optional.empty());
        when(repositorio.findByCorreoIgnoreCase("vendedor@duoc.cl")).thenReturn(Optional.of(existente));

        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(datos("123456785", "vendedor@duoc.cl", "clave1")));
    }

    @Test
    void unAdministradorNoPuedeEliminarseASiMismo() {
        assertThrows(ReglaNegocioException.class, () -> usuarioService.eliminar(1L, 1L));
        verify(repositorio, never()).delete(any());
    }

    @Test
    void alEditarSinPasswordSeMantieneLaAnterior() {
        Usuario actual = new Usuario();
        actual.setId(2L);
        actual.setRun("123456785");
        actual.setPassword("hash-anterior");
        when(repositorio.findById(2L)).thenReturn(Optional.of(actual));
        when(repositorio.findByRun("123456785")).thenReturn(Optional.of(actual));
        when(repositorio.findByCorreoIgnoreCase("vendedor@duoc.cl")).thenReturn(Optional.of(actual));
        when(repositorio.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        usuarioService.actualizar(2L, datos("123456785", "vendedor@duoc.cl", ""));

        assertEquals("hash-anterior", actual.getPassword());
    }

    private UsuarioRequest datos(String run, String correo, String password) {
        return new UsuarioRequest(run, "Pedro", "Gonzalez", correo, password, Rol.VENDEDOR,
                "Region Metropolitana de Santiago", "Maipu", "Los Alerces 45", null);
    }
}
