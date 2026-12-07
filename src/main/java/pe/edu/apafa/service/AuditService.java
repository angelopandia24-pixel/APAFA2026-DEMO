package pe.edu.apafa.service;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.apafa.auditoria.model.BitacoraAuditoria;

@Service
public class AuditService {

    private final EntityManager em;

    public AuditService(EntityManager em) {
        this.em = em;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Authentication auth, HttpServletRequest request, String operation, String module, String detail) {
        String usuario = (auth == null) ? "sistema" : auth.getName();
        String ip = (request == null) ? "" : request.getRemoteAddr();
        BitacoraAuditoria event = BitacoraAuditoria.registrarEvento(usuario, operation, module, detail, ip);
        em.persist(event);
    }
}
