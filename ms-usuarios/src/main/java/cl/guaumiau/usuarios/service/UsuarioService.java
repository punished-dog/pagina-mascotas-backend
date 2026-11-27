package cl.guaumiau.usuarios.service;

import cl.guaumiau.usuarios.dto.PerfilRequest;
import cl.guaumiau.usuarios.dto.UsuarioRequest;
import cl.guaumiau.usuarios.dto.UsuarioResponse;
import cl.guaumiau.usuarios.exception.DatosInvalidosException;
import cl.guaumiau.usuarios.exception.RecursoNoEncontradoException;
import cl.guaumiau.usuarios.exception.ReglaNegocioException;
import cl.guaumiau.usuarios.model.Usuario;
import cl.guaumiau.usuarios.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private static final List<String> DOMINIOS = List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    private final UsuarioRepository repositorio;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder encoder) {
        this.repositorio = repositorio;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar() {
        return repositorio.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        String run = validarRunYCorreo(datos.run(), datos.correo(), null);
        validarPassword(datos.password(), true);
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        copiarDatos(usuario, datos);
        usuario.setPassword(encoder.encode(datos.password()));
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = buscar(id);
        String run = validarRunYCorreo(datos.run(), datos.correo(), id);
        validarPassword(datos.password(), false);
        usuario.setRun(run);
        copiarDatos(usuario, datos);
        if (datos.password() != null && !datos.password().isBlank()) {
            usuario.setPassword(encoder.encode(datos.password()));
        }
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, Long idSesion) {
        if (id.equals(idSesion)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        repositorio.delete(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        validarPassword(datos.password(), false);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion().trim());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        if (datos.password() != null && !datos.password().isBlank()) {
            usuario.setPassword(encoder.encode(datos.password()));
        }
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    public String validarRunYCorreo(String runIngresado, String correoIngresado, Long idActual) {
        String run = ValidadorUsuario.normalizar(runIngresado);
        if (!ValidadorUsuario.esValido(run)) {
            throw new DatosInvalidosException("run", "El run no es válido, revisa el dígito verificador");
        }
        String correo = correoIngresado.trim().toLowerCase();
        if (DOMINIOS.stream().noneMatch(correo::endsWith)) {
            throw new DatosInvalidosException("correo", "Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com");
        }
        repositorio.findByRun(run)
                .filter(otro -> !otro.getId().equals(idActual))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con ese run");
                });
        repositorio.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(idActual))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
                });
        return run;
    }

    private void validarPassword(String password, boolean obligatoria) {
        boolean vacia = password == null || password.isBlank();
        if (vacia && obligatoria) {
            throw new DatosInvalidosException("password", "La contraseña es obligatoria");
        }
        if (!vacia && (password.length() < 4 || password.length() > 10)) {
            throw new DatosInvalidosException("password", "La contraseña debe tener entre 4 y 10 caracteres");
        }
    }

    private void copiarDatos(Usuario usuario, UsuarioRequest datos) {
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(datos.correo().trim().toLowerCase());
        usuario.setRol(datos.rol());
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion().trim());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
    }

    private Usuario buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con id " + id));
    }
}
