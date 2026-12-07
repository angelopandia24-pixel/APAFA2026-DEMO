package pe.edu.apafa.web;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.apafa.atencion.model.SolicitudAtencion;
import pe.edu.apafa.service.AuditService;
import pe.edu.apafa.service.FileStorageService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class AtencionController {

    private final EntityManager em;
    private final FileStorageService storage;
    private final AuditService audit;

    public AtencionController(EntityManager em, FileStorageService storage, AuditService audit) {
        this.em = em;
        this.storage = storage;
        this.audit = audit;
    }

    // Vista pública para Estudiantes, Docentes y Padres (sin iniciar sesión)
    @GetMapping("/atencion/publica")
    public String portalPublico(@RequestParam(required = false) String dni, Model m) {
        List<SolicitudAtencion> historial = List.of();
        if (dni != null && !dni.isBlank()) {
            historial = em.createQuery("select s from SolicitudAtencion s where s.dni = :dni order by s.fechaRegistro desc", SolicitudAtencion.class)
                    .setParameter("dni", dni.trim())
                    .getResultList();
        }
        m.addAttribute("dniBuscado", dni);
        m.addAttribute("historialSolicitudes", historial);
        return "atencion-publica";
    }

    @PostMapping("/atencion/publica")
    @Transactional
    public String registrarPublico(@RequestParam String tipoSolicitante,
                                   @RequestParam String dni,
                                   @RequestParam String nombresCompletos,
                                   @RequestParam(required = false) String gradoArea,
                                   @RequestParam(required = false) String telefonoContacto,
                                   @RequestParam String asunto,
                                   @RequestParam String descripcion,
                                   @RequestParam("corroborantes") MultipartFile[] corroborantes,
                                   RedirectAttributes flash) {
        try {
            if (corroborantes == null || corroborantes.length == 0 || corroborantes[0].isEmpty()) {
                throw new IllegalArgumentException("Adjunte al menos un archivo corroborante.");
            }
            var urls = new java.util.ArrayList<String>();
            var nombres = new java.util.ArrayList<String>();
            for (MultipartFile f : corroborantes) {
                if (f != null && !f.isEmpty()) {
                    var archivo = storage.store(f);
                    urls.add(archivo.getUrlPublica());
                    nombres.add(archivo.getNombreOriginal());
                }
            }
            SolicitudAtencion s = new SolicitudAtencion();
            s.setCodigoSeguimiento("ATN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            s.setTipoSolicitante(tipoSolicitante);
            s.setDni(dni.trim());
            s.setNombresCompletos(nombresCompletos.trim());
            s.setGradoArea(gradoArea);
            s.setTelefonoContacto(telefonoContacto);
            s.setAsunto(asunto.trim());
            s.setDescripcion(descripcion.trim());
            s.setUrlCorroborante(String.join(";", urls));
            s.setNombreArchivoCorroborante(String.join(";", nombres));
            em.persist(s);
            flash.addFlashAttribute("success", "Despacho enviado con código " + s.getCodigoSeguimiento() + ". Puedes hacer seguimiento con tu DNI.");
            return "redirect:/atencion/publica?dni=" + s.getDni();
        } catch (Exception ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/atencion/publica";
        }
    }

    // Bandeja de Despacho para el Encargado / Presidente (estilo Inbox)
    @GetMapping("/atencion")
    public String bandejaEncargado(@RequestParam(required = false) Long id,
                                   @RequestParam(required = false) String estado,
                                   Model m) {
        String jpql = "select s from SolicitudAtencion s " +
                (estado != null && !estado.isBlank() ? "where s.estado = :est " : "") +
                "order by s.fechaRegistro desc";
        var q = em.createQuery(jpql, SolicitudAtencion.class);
        if (estado != null && !estado.isBlank()) q.setParameter("est", estado);
        List<SolicitudAtencion> lista = q.getResultList();

        SolicitudAtencion seleccionada = null;
        if (!lista.isEmpty()) {
            if (id != null) {
                seleccionada = lista.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(lista.get(0));
            } else {
                seleccionada = lista.get(0);
            }
        }
        m.addAttribute("solicitudes", lista);
        m.addAttribute("seleccionada", seleccionada);
        m.addAttribute("filtroEstado", estado);
        return "atencion-bandeja";
    }

    @PostMapping("/atencion/{id}/responder")
    @Transactional
    public String responder(@PathVariable long id,
                            @RequestParam String estado,
                            @RequestParam String respuestaEncargado,
                            Authentication auth,
                            HttpServletRequest req,
                            RedirectAttributes flash) {
        SolicitudAtencion s = em.find(SolicitudAtencion.class, id);
        if (s != null) {
            s.setEstado(estado);
            s.setRespuestaEncargado(respuestaEncargado);
            s.setAtendidoPor(auth.getName());
            s.setFechaAtencion(LocalDateTime.now());
            audit.record(auth, req, "ATENCION_DESPACHO", "ATENCION", "Despacho " + s.getCodigoSeguimiento() + " actualizado a " + estado);
            flash.addFlashAttribute("success", "Despacho " + s.getCodigoSeguimiento() + " actualizado a " + estado + ".");
        }
        return "redirect:/atencion?id=" + id;
    }

    // Actualizar foto real de perfil desde el sidebar
    @PostMapping("/cuenta/foto")
    @Transactional
    public String actualizarFoto(@RequestParam("foto") MultipartFile foto,
                                 Authentication auth,
                                 HttpServletRequest req,
                                 RedirectAttributes flash) {
        try {
            var archivo = storage.store(foto);
            var lista = em.createQuery("select u from Usuario u where lower(u.correo)=lower(:m)", pe.edu.apafa.usuarios.model.Usuario.class)
                    .setParameter("m", auth.getName()).getResultList();
            if (!lista.isEmpty()) {
                lista.get(0).setFotoPerfilUrl(archivo.getUrlPublica());
                audit.record(auth, req, "FOTO_PERFIL", "CUENTA", "Foto de perfil actualizada");
                flash.addFlashAttribute("success", "Foto de perfil actualizada correctamente.");
            }
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        String ref = req.getHeader("Referer");
        return "redirect:" + (ref != null && !ref.isBlank() ? ref : "/dashboard");
    }

    // Descarga pública de Auditoría y Transparencia por Ley de Acceso a la Información (PDF)
    @GetMapping("/publico/auditoria.pdf")
    public void descargarAuditoriaPublica(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"Auditoria_Publica_APAFA_9Diciembre.pdf\"");

        var doc = new com.lowagie.text.Document(com.lowagie.text.PageSize.A4, 36, 36, 42, 42);
        try {
            com.lowagie.text.pdf.PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();

            var fTitle = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 16);
            var fSub = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 11);
            var fBody = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 9);

            doc.add(new com.lowagie.text.Paragraph("INFORME DE AUDITORÍA PÚBLICA Y TRANSPARENCIA", fTitle));
            doc.add(new com.lowagie.text.Paragraph("APAFA I.E. \"9 de Diciembre\" - Ayacucho | Emitido por derecho de acceso a la información pública", fBody));
            doc.add(new com.lowagie.text.Paragraph("Fecha de emisión: " + java.time.LocalDateTime.now().toString().replace('T', ' ').substring(0, 16), fBody));
            doc.add(new com.lowagie.text.Paragraph(" "));

            java.math.BigDecimal ing = em.createQuery("select coalesce(sum(i.monto),0) from IngresoEconomico i where i.estado='REGISTRADO'", java.math.BigDecimal.class).getSingleResult();
            java.math.BigDecimal egr = em.createQuery("select coalesce(sum(e.monto),0) from EgresoEconomico e where e.estado='REGISTRADO'", java.math.BigDecimal.class).getSingleResult();
            doc.add(new com.lowagie.text.Paragraph("1. RESUMEN ECONÓMICO VIGENTE", fSub));
            doc.add(new com.lowagie.text.Paragraph("• Total Ingresos Registrados: S/ " + ing + "   |   Total Egresos: S/ " + egr + "   |   Saldo Neto: S/ " + ing.subtract(egr), fBody));
            doc.add(new com.lowagie.text.Paragraph(" "));

            doc.add(new com.lowagie.text.Paragraph("2. CARGOS Y DIRECTIVA VIGENTE", fSub));
            var miembros = em.createQuery("select i from IntegranteDirectiva i order by i.periodo.fechaInicio desc", pe.edu.apafa.historial.model.IntegranteDirectiva.class).getResultList();
            if (miembros.isEmpty()) {
                doc.add(new com.lowagie.text.Paragraph("• No hay directivos asignados aún.", fBody));
            } else {
                for (var m : miembros) {
                    doc.add(new com.lowagie.text.Paragraph("• " + m.getCargo() + ": " + m.getUsuario().getNombres() + " " + m.getUsuario().getApellidos() + " (" + m.getEstadoCargo() + ")", fBody));
                }
            }
            doc.add(new com.lowagie.text.Paragraph(" "));

            doc.add(new com.lowagie.text.Paragraph("3. BITÁCORA DE AUDITORÍA DEL SISTEMA (ÚLTIMOS 25 EVENTOS)", fSub));
            var eventos = em.createQuery("select b from BitacoraAuditoria b order by b.fechaHora desc", pe.edu.apafa.auditoria.model.BitacoraAuditoria.class).setMaxResults(25).getResultList();
            for (var ev : eventos) {
                doc.add(new com.lowagie.text.Paragraph("[" + ev.getFechaHora() + "] " + ev.getModuloAfectado() + " - " + ev.getTipoOperacion() + ": " + ev.getDescripcionDetallada(), fBody));
            }
            doc.close();
        } catch (Exception e) {
            throw new java.io.IOException("Error generando PDF público", e);
        }
    }

    @PostMapping("/sugerencias/modulo")
    @Transactional
    public String registrarSugerenciaModulo(@RequestParam String moduloOrigen,
                                            @RequestParam String asuntoSugerencia,
                                            @RequestParam String detalleSugerencia,
                                            Authentication auth,
                                            HttpServletRequest req,
                                            RedirectAttributes flash) {
        var lista = em.createQuery("select u from Usuario u where lower(u.correo)=lower(:m)", pe.edu.apafa.usuarios.model.Usuario.class)
                .setParameter("m", auth.getName()).getResultList();
        SolicitudAtencion s = new SolicitudAtencion();
        s.setCodigoSeguimiento("SUG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        s.setTipoSolicitante("ESTUDIANTE");
        s.setDni(lista.isEmpty() ? "00000000" : lista.get(0).getDni());
        s.setNombresCompletos(lista.isEmpty() ? auth.getName() : lista.get(0).getNombres() + " " + lista.get(0).getApellidos());
        s.setGradoArea("Módulo: " + moduloOrigen);
        s.setAsunto("[SUGERENCIA · " + moduloOrigen + "] " + asuntoSugerencia.trim());
        s.setDescripcion(detalleSugerencia.trim());
        em.persist(s);
        audit.record(auth, req, "SUGERENCIA_ESTUDIANTIL", moduloOrigen, "Sugerencia enviada (" + s.getCodigoSeguimiento() + ")");
        flash.addFlashAttribute("success", "Sugerencia enviada al despacho directivo con código " + s.getCodigoSeguimiento() + ".");
        String ref = req.getHeader("Referer");
        return "redirect:" + (ref != null && !ref.isBlank() ? ref : "/dashboard");
    }
}