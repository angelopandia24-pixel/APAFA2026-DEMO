package pe.edu.apafa.service;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.apafa.usuarios.model.SesionUsuario;
import pe.edu.apafa.usuarios.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class SessionAuditService implements LogoutHandler {
    private final EntityManager em; private final AuditService audit;
    public SessionAuditService(EntityManager em,AuditService audit){this.em=em;this.audit=audit;}
    @Transactional public void login(HttpServletRequest request,Authentication auth){
        Usuario user=em.createQuery("select u from Usuario u where lower(u.correo)=lower(:mail)",Usuario.class).setParameter("mail",auth.getName()).getSingleResult();
        Instant now=Instant.now();em.createQuery("update SesionUsuario s set s.activa=false where s.usuario=:u and s.fechaExpiracion<=:now").setParameter("u",user).setParameter("now",now).executeUpdate();
        SesionUsuario session=new SesionUsuario();session.setUsuario(user);session.setToken(request.getSession(true).getId());session.setDireccionIP(request.getRemoteAddr());session.setFechaInicio(now);session.setFechaExpiracion(now.plusSeconds(1800));session.setActiva(true);em.persist(session);
        audit.record(auth,request,"LOGIN","seguridad","Inicio de sesión registrado.");
    }
    @Override @Transactional public void logout(HttpServletRequest request,HttpServletResponse response,Authentication auth){
        if(request.getSession(false)==null)return;String id=request.getSession(false).getId();
        em.createQuery("update SesionUsuario s set s.activa=false where s.token=:id").setParameter("id",id).executeUpdate();
        audit.record(auth,request,"LOGOUT","seguridad","Sesión invalidada.");
    }
}
