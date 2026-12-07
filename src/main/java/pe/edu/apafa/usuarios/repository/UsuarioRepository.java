package pe.edu.apafa.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.apafa.usuarios.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByDni(String dni);
}
