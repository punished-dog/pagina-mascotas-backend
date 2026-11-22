package cl.guaumiau.usuarios.config;

import cl.guaumiau.usuarios.model.Rol;
import cl.guaumiau.usuarios.model.Usuario;
import cl.guaumiau.usuarios.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder encoder;

    public DatosIniciales(UsuarioRepository repositorio, PasswordEncoder encoder) {
        this.repositorio = repositorio;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        repositorio.save(crear("190110222", "Ana", "Soto Perez", "admin@duoc.cl", "admin123", Rol.ADMIN,
                "Region Metropolitana de Santiago", "Puente Alto", "Av. Don Ramon 1234", "1995-04-12"));
        repositorio.save(crear("123456785", "Pedro", "Gonzalez Rojas", "vendedor@duoc.cl", "vende123", Rol.VENDEDOR,
                "Region Metropolitana de Santiago", "Maipu", "Los Alerces 45", "1999-08-02"));
        repositorio.save(crear("111111111", "Camila", "Diaz Munoz", "camila@gmail.com", "cami2024", Rol.CLIENTE,
                "Region de Valparaiso", "Vina del Mar", "Calle Arturo Prat 88", "2001-01-20"));
    }

    private Usuario crear(String run, String nombre, String apellidos, String correo, String password, Rol rol,
                          String region, String comuna, String direccion, String nacimiento) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setPassword(encoder.encode(password));
        u.setRol(rol);
        u.setRegion(region);
        u.setComuna(comuna);
        u.setDireccion(direccion);
        u.setFechaNacimiento(LocalDate.parse(nacimiento));
        return u;
    }
}
