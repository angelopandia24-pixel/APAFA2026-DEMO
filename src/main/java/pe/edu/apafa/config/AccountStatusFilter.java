package pe.edu.apafa.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.apafa.comun.model.EstadoCuenta;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** Immediately ends an authenticated session when an administrator disables its account. */
public class AccountStatusFilter extends OncePerRequestFilter {
    private final UsuarioRepository users;
    public AccountStatusFilter(UsuarioRepository users){this.users=users;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth!=null&&auth.isAuthenticated()&&users.findByCorreoIgnoreCase(auth.getName()).map(u->u.getEstado()!=EstadoCuenta.ACTIVO).orElse(true)){
            SecurityContextHolder.clearContext();if(request.getSession(false)!=null)request.getSession(false).invalidate();response.sendRedirect(request.getContextPath()+"/login?disabled");return;
        }
        chain.doFilter(request,response);
    }
}
