package pe.edu.apafa.service;

import jakarta.persistence.EntityManager;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import pe.edu.apafa.usuarios.model.Permiso;
import pe.edu.apafa.usuarios.model.Rol;
import pe.edu.apafa.usuarios.model.Usuario;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class RbacService implements ApplicationRunner {
    private static final Map<String,String> DEFINITIONS=Map.ofEntries(
        Map.entry("PANEL_CONSULTAR","Consultar el panel general"),Map.entry("USUARIOS_GESTIONAR","Administrar usuarios y roles"),
        Map.entry("FINANZAS_CONSULTAR","Consultar balances y movimientos"),Map.entry("FINANZAS_REGISTRAR","Registrar ingresos, egresos y anulaciones"),
        Map.entry("NECESIDADES_CONSULTAR","Consultar el catálogo de necesidades"),Map.entry("NECESIDADES_GESTIONAR","Administrar necesidades, oficios y cotizaciones"),
        Map.entry("HISTORIAL_CONSULTAR","Consultar la trayectoria dirigencial"),Map.entry("HISTORIAL_GESTIONAR","Administrar periodos y directivas"),
        Map.entry("COMUNICACION_CONSULTAR","Consultar el muro y avisos"),Map.entry("COMUNICACION_PUBLICAR","Publicar actas y comunicados"),Map.entry("COMUNICACION_APROBAR","Autorizar y publicar comunicados y actas"),Map.entry("COMUNICACION_COMENTAR","Comentar publicaciones"),
        Map.entry("AUDITORIA_CONSULTAR","Consultar la bitácora de auditoría"),Map.entry("PAE_GESTIONAR","Administrar el fondo PAE"),
        Map.entry("ACTIVIDADES_GESTIONAR","Gestionar actividades deportivas"));
    private final EntityManager em; private final AuditService audit;
    public RbacService(EntityManager em,AuditService audit){this.em=em;this.audit=audit;}
    @Override @Transactional public void run(ApplicationArguments args){
        for(var definition:DEFINITIONS.entrySet()){
            var existing=em.createQuery("select p from Permiso p where p.codigoPermiso=:code",Permiso.class).setParameter("code",definition.getKey()).setMaxResults(1).getResultList();
            if(existing.isEmpty()){Permiso p=new Permiso();p.setCodigoPermiso(definition.getKey());p.setModulo(definition.getKey().split("_")[0]);p.setDescripcion(definition.getValue());em.persist(p);}
        }
        Map<String,String> descriptions=Map.of("ADMINISTRADOR","Control total del sistema","TESORERO","Administración financiera y operativa","FISCAL","Fiscalización y consulta","REPRESENTANTE_ESTUDIANTIL", "Veeduría estudiantil de lectura y sugerencias por módulo", "ASOCIADO","Consulta y participación","PRESIDENTE","Autorización y dirección","SECRETARIO","Gestión documental y publicaciones","DELEGADO_DEPORTE","Organización de actividades deportivas");
        for(var entry:descriptions.entrySet())if(em.createQuery("select count(r) from Rol r where r.nombreRol=:name",Long.class).setParameter("name",entry.getKey()).getSingleResult()==0){Rol r=new Rol();r.setNombreRol(entry.getKey());r.setDescripcion(entry.getValue());em.persist(r);}
        em.flush();
        var permissions=em.createQuery("select p from Permiso p",Permiso.class).getResultList();
        for(Rol role:em.createQuery("select r from Rol r",Rol.class).getResultList())if(role.getPermisos().isEmpty()){
            var allowed=switch(role.getNombreRol()){
                case "ADMINISTRADOR"->Set.of("*");
                case "TESORERO"->Set.of("PANEL_CONSULTAR","FINANZAS_CONSULTAR","FINANZAS_REGISTRAR","NECESIDADES_CONSULTAR","NECESIDADES_GESTIONAR","HISTORIAL_CONSULTAR","COMUNICACION_CONSULTAR","PAE_GESTIONAR","ACTIVIDADES_GESTIONAR");
                case "FISCAL"->Set.of("PANEL_CONSULTAR","FINANZAS_CONSULTAR","NECESIDADES_CONSULTAR","HISTORIAL_CONSULTAR","HISTORIAL_GESTIONAR","COMUNICACION_CONSULTAR","AUDITORIA_CONSULTAR");
                case "PRESIDENTE"->Set.of("PANEL_CONSULTAR","FINANZAS_CONSULTAR","FINANZAS_REGISTRAR","NECESIDADES_CONSULTAR","NECESIDADES_GESTIONAR","HISTORIAL_CONSULTAR","HISTORIAL_GESTIONAR","COMUNICACION_CONSULTAR","COMUNICACION_PUBLICAR","COMUNICACION_APROBAR","PAE_GESTIONAR","ACTIVIDADES_GESTIONAR");
                case "SECRETARIO"->Set.of("PANEL_CONSULTAR","NECESIDADES_CONSULTAR","HISTORIAL_CONSULTAR","COMUNICACION_CONSULTAR","COMUNICACION_PUBLICAR","COMUNICACION_COMENTAR");
                case "DELEGADO_DEPORTE"->Set.of("PANEL_CONSULTAR","FINANZAS_CONSULTAR","NECESIDADES_CONSULTAR","COMUNICACION_CONSULTAR","ACTIVIDADES_GESTIONAR");
                default->Set.of("PANEL_CONSULTAR","FINANZAS_CONSULTAR","NECESIDADES_CONSULTAR","HISTORIAL_CONSULTAR","COMUNICACION_CONSULTAR","COMUNICACION_COMENTAR");
            };
            role.setPermisos(new HashSet<>(permissions.stream().filter(p->allowed.contains("*")||allowed.contains(p.getCodigoPermiso())).toList()));
        }
    }
    @Transactional public void updatePermissions(long roleId,Set<Long> ids,Authentication auth,HttpServletRequest request){
        Rol role=em.find(Rol.class,roleId);if(role==null)throw new IllegalArgumentException("Rol no encontrado.");
        role.setPermisos(ids==null?new HashSet<>():new HashSet<>(em.createQuery("select p from Permiso p where p.id in :ids",Permiso.class).setParameter("ids",ids).getResultList()));
        audit.record(auth,request,"UPDATE","seguridad","Permisos actualizados para el rol "+role.getNombreRol());
    }
    public List<Rol> roles(){return em.createQuery("select distinct r from Rol r left join fetch r.permisos order by r.nombreRol",Rol.class).getResultList();}
    public List<Permiso> permissions(){return em.createQuery("select p from Permiso p order by p.modulo,p.codigoPermiso",Permiso.class).getResultList();}
}
