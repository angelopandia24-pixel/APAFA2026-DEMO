package pe.edu.apafa.service;

import jakarta.persistence.EntityManager;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
public class PermissionAuthorization {
    private final EntityManager em;
    public PermissionAuthorization(EntityManager em){this.em=em;}
    @Transactional(readOnly=true)
    public boolean has(Authentication auth,String code){
        if(auth==null||!auth.isAuthenticated()||"anonymousUser".equals(auth.getName()))return false;
        if(auth.getAuthorities().stream().anyMatch(g->g.getAuthority().equals("ROLE_ADMINISTRADOR")||g.getAuthority().equals("ROLE_PRESIDENTE")))return true;
        var users=em.createQuery("select u from Usuario u where lower(u.correo)=lower(:mail)",pe.edu.apafa.usuarios.model.Usuario.class).setParameter("mail",auth.getName()).setMaxResults(1).getResultList();
        if(users.isEmpty()||users.get(0).getRoles().isEmpty())return false;
        Set<String> names=users.get(0).getRoles();
        return em.createQuery("select count(r) from Rol r join r.permisos p where r.estado=true and r.nombreRol in :roles and p.codigoPermiso=:code",Long.class).setParameter("roles",names).setParameter("code",code).getSingleResult()>0;
    }
    public boolean canAccess(Authentication auth,String path,String method){
        if("/logout".equals(path))return true;
        if(path.startsWith("/seguridad/"))return auth!=null&&auth.getAuthorities().stream().anyMatch(g->g.getAuthority().equals("ROLE_ADMINISTRADOR")||g.getAuthority().equals("ROLE_PRESIDENTE")); if(path.equals("/usuarios")||path.startsWith("/usuarios/"))return has(auth,"USUARIOS_GESTIONAR");
        if(path.startsWith("/auditoria"))return has(auth,"AUDITORIA_CONSULTAR");
        if(path.equals("/finanzas/pae")||path.startsWith("/finanzas/pae/"))return has(auth,"PAE_GESTIONAR");
        if(path.equals("/finanzas/actividades")||path.startsWith("/finanzas/actividades/"))return has(auth,"ACTIVIDADES_GESTIONAR");
        if(path.equals("/finanzas")||path.startsWith("/finanzas/")){
            boolean write=method.equalsIgnoreCase("POST")||path.endsWith("/nuevo");
            return has(auth,write?"FINANZAS_REGISTRAR":"FINANZAS_CONSULTAR");
        }
        if(path.equals("/necesidades"))return has(auth,"NECESIDADES_CONSULTAR");
        if(path.startsWith("/necesidades/"))return has(auth,"NECESIDADES_GESTIONAR");
        if(path.equals("/historial"))return has(auth,"HISTORIAL_CONSULTAR");
        if(path.startsWith("/historial/"))return has(auth,"HISTORIAL_GESTIONAR");
        if(path.startsWith("/publicaciones")){
            if(method.equalsIgnoreCase("GET")&&path.equals("/publicaciones"))return has(auth,"COMUNICACION_CONSULTAR");
            if(path.endsWith("/comentarios"))return has(auth,"COMUNICACION_COMENTAR");
            if(path.endsWith("/aprobar"))return has(auth,"COMUNICACION_APROBAR");
            return has(auth,"COMUNICACION_PUBLICAR");
        }
        if(path.startsWith("/notificaciones"))return has(auth,"COMUNICACION_CONSULTAR");
        if(path.equals("/")||path.equals("/dashboard"))return has(auth,"PANEL_CONSULTAR");
        return auth!=null&&auth.isAuthenticated()&&has(auth,"PANEL_CONSULTAR");
    }
}
