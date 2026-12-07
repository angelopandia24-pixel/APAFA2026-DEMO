package pe.edu.apafa.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.apafa.service.AuditService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

/** Audits authenticated consultations as required by the project traceability rules. */
public class AuditReadInterceptor implements HandlerInterceptor {
    private final AuditService audit;
    public AuditReadInterceptor(AuditService audit){this.audit=audit;}
    @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler){
        if(!"GET".equalsIgnoreCase(request.getMethod()))return true;
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null||!auth.isAuthenticated()||"anonymousUser".equals(auth.getName()))return true;
        String path=request.getRequestURI().substring(request.getContextPath().length());
        String module=path.startsWith("/finanzas")?"finanzas":path.startsWith("/historial")?"historial":path.startsWith("/necesidades")?"necesidades":path.startsWith("/publicaciones")?"comunicacion":path.startsWith("/usuarios")?"usuarios":path.startsWith("/notificaciones")?"comunicacion":path.startsWith("/auditoria")?"auditoria":"sistema";
        audit.record(auth,request,"READ",module,"Consulta de "+path);
        return true;
    }
}
