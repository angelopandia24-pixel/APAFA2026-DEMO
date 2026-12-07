package pe.edu.apafa.web;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.edu.apafa.usuarios.model.Usuario;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;

@ControllerAdvice
public class GlobalUserAdvice {

    private final UsuarioRepository users;

    public GlobalUserAdvice(UsuarioRepository users) {
        this.users = users;
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return users.findByCorreoIgnoreCase(auth.getName()).orElse(null);
    }
}