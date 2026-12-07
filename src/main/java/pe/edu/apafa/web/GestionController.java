package pe.edu.apafa.web;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import pe.edu.apafa.auditoria.model.*;
import pe.edu.apafa.comun.model.*;
import pe.edu.apafa.comunicacion.model.*;
import pe.edu.apafa.finanzas.model.*;
import pe.edu.apafa.historial.model.*;
import pe.edu.apafa.necesidades.model.*;
import pe.edu.apafa.usuarios.model.*;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;
import pe.edu.apafa.service.ApafaService;
import pe.edu.apafa.service.FileStorageService;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.apafa.service.RbacService;
import pe.edu.apafa.web.Forms.UsuarioForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
public class GestionController {
    private final EntityManager em; private final ApafaService app;
    @org.springframework.beans.factory.annotation.Autowired private FileStorageService storage; private final UsuarioRepository users; private final RbacService rbac;
    public GestionController(EntityManager em,ApafaService app,UsuarioRepository users,RbacService rbac){this.em=em;this.app = app; this.users=users;this.rbac=rbac;}
    @GetMapping("/cuenta/clave") String passwordForm(){return "password-form";}
    @PostMapping("/cuenta/clave") String password(@RequestParam String actual,@RequestParam String nueva,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/",()->app.changePassword(actual,nueva,a,r),"Contraseña actualizada.");}

    @GetMapping("/usuarios/{id}/editar") String editUser(@PathVariable long id,Model m){Usuario u=users.findById(id).orElseThrow();UsuarioForm f=new UsuarioForm();f.setDni(u.getDni());f.setNombres(u.getNombres());f.setApellidos(u.getApellidos());f.setCorreo(u.getCorreo());f.setRoles(new HashSet<>(u.getRoles()));m.addAttribute("form",f);m.addAttribute("id",id);return "usuario-edit";}
    @PostMapping("/usuarios/{id}") String updateUser(@PathVariable long id,@ModelAttribute UsuarioForm f,Authentication a,HttpServletRequest r,RedirectAttributes flash){return run(flash,"/usuarios",()->app.updateUser(id,f,a,r),"Datos del usuario actualizados.");}
    @GetMapping("/usuarios/estudiantes") String students(Model m){m.addAttribute("estudiantes",em.createQuery("select s from Estudiante s order by s.apellidos,s.nombres",Estudiante.class).getResultList());m.addAttribute("usuarios",users.findAll());return "estudiantes";}
                        @PostMapping("/usuarios/estudiantes") @org.springframework.transaction.annotation.Transactional
    String student(@RequestParam String dni,
                   @RequestParam String nombres,
                   @RequestParam String apellidos,
                   @RequestParam String grado,
                   @RequestParam String seccion,
                   @RequestParam String dniPadre,
                   @RequestParam String nombrePadre,
                   @RequestParam(required = false) String telefonoPadre,
                   @RequestParam(required = false) String firmaDigitalEstudiante,
                   @RequestParam("archivoAutorizacionPadre") MultipartFile archivoAutorizacionPadre,
                   Authentication a,
                   HttpServletRequest r,
                   RedirectAttributes f) {
        try {
            if (firmaDigitalEstudiante == null || firmaDigitalEstudiante.length() < 100) {
                throw new IllegalArgumentException("El estudiante debe registrar su firma digital.");
            }
            if (archivoAutorizacionPadre == null || archivoAutorizacionPadre.isEmpty()) {
                throw new IllegalArgumentException("Anexe el documento de autorización firmado por el padre/tutor.");
            }
            storage.store(archivoAutorizacionPadre);

            Long apoderadoId = users.findAll().get(0).getId();
            app.registerStudent(dni, nombres, apellidos, grado, seccion, apoderadoId, a, r);

            String nomLimpio = java.text.Normalizer.normalize(nombres.trim().split("\\s+")[0], java.text.Normalizer.Form.NFD)
                    .replaceAll("[^\\p{ASCII}]", "").toLowerCase().replaceAll("[^a-z0-9]", "");
            String apeLimpio = java.text.Normalizer.normalize(apellidos.trim().split("\\s+")[0], java.text.Normalizer.Form.NFD)
                    .replaceAll("[^\\p{ASCII}]", "").toLowerCase().replaceAll("[^a-z0-9]", "");
            String sufijoDni = dni.trim().substring(Math.max(0, dni.trim().length() - 3));
            String correoEst = "est." + nomLimpio + "." + apeLimpio + "." + sufijoDni + "@apafa.local";
            String claveEst = "Apafa2026#" + sufijoDni + "X!";

            UsuarioForm uf = new UsuarioForm();
            uf.setDni(dni.trim());
            uf.setNombres(nombres.trim());
            uf.setApellidos(apellidos.trim());
            uf.setCorreo(correoEst);
            uf.setPassword(claveEst);
            uf.setRoles(Set.of("REPRESENTANTE_ESTUDIANTIL"));
            app.createUser(uf, a, r);

            f.addFlashAttribute("success", "Cuenta creada · Usuario (DNI): " + dni.trim() + " | Clave inicial: " + claveEst);
        } catch (Exception e) {
            f.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios/estudiantes";
    }
    @GetMapping("/seguridad/roles") String rolePermissions(Model m){m.addAttribute("roles",rbac.roles());m.addAttribute("permissions",rbac.permissions());m.addAttribute("usuarios",users.findAll());m.addAttribute("userForm",new UsuarioForm());return "roles";}
    @GetMapping("/seguridad/roles/{id}") String redirectRole(@PathVariable long id){return "redirect:/seguridad/roles";}
    @PostMapping("/seguridad/roles/{id}") String updateRole(@PathVariable long id,@RequestParam(required=false) Set<Long> permissionIds,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/seguridad/roles",()->rbac.updatePermissions(id,permissionIds,a,r),"Permisos del rol actualizados.");}
        @PostMapping("/seguridad/roles/crear-usuario")
    String createUserFromRoles(@ModelAttribute UsuarioForm form,
                                 @RequestParam(required = false) Set<Long> permissionIds,
                                 Authentication a,
                                 HttpServletRequest r,
                                 RedirectAttributes f) {
        try {
            if (form.getRoles() != null && !form.getRoles().isEmpty()) {
                String rolNombre = form.getRoles().iterator().next();
                rbac.roles().stream()
                    .filter(rol -> rol.getNombreRol().equalsIgnoreCase(rolNombre))
                    .findFirst()
                    .ifPresent(rol -> rbac.updatePermissions(rol.getId(), permissionIds, a, r));
            }
            String nomLimpio = java.text.Normalizer.normalize(form.getNombres().trim().split("\\s+")[0], java.text.Normalizer.Form.NFD)
                    .replaceAll("[^\\p{ASCII}]", "").toLowerCase().replaceAll("[^a-z0-9]", "");
            String apeLimpio = java.text.Normalizer.normalize(form.getApellidos().trim().split("\\s+")[0], java.text.Normalizer.Form.NFD)
                    .replaceAll("[^\\p{ASCII}]", "").toLowerCase().replaceAll("[^a-z0-9]", "");
            String sufijoDni = form.getDni().trim().substring(Math.max(0, form.getDni().trim().length() - 3));
            String correoAuto = nomLimpio + "." + apeLimpio + "." + sufijoDni + "@apafa.local";
            String claveAuto = "Apafa2026#" + sufijoDni + "X!";

            form.setCorreo(correoAuto);
            form.setPassword(claveAuto);
            app.createUser(form, a, r);

            f.addFlashAttribute("success", "Cuenta autogenerada correctamente · Correo: " + correoAuto + " | Contraseña inicial: " + claveAuto);
        } catch (Exception e) {
            f.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seguridad/roles";
    }

    @GetMapping("/historial/gestion") String historyManagement(Model m){m.addAttribute("periodos",em.createQuery("select p from PeriodoGestion p order by p.fechaInicio desc",PeriodoGestion.class).getResultList());m.addAttribute("usuarios",users.findAll());m.addAttribute("candidatos",em.createQuery("select c from CandidatoDirectiva c order by c.fechaPostulacion desc",CandidatoDirectiva.class).getResultList());m.addAttribute("evaluaciones",em.createQuery("select e from EvaluacionDesempeno e order by e.fechaEvaluacion desc",EvaluacionDesempeno.class).getResultList());return "historial-gestion";}

    @GetMapping("/necesidades/gestion") String needManagement(Model m){m.addAttribute("necesidades",em.createQuery("select n from NecesidadInstitucional n order by n.fechaRegistro desc",NecesidadInstitucional.class).getResultList());m.addAttribute("proveedores",em.createQuery("select p from Proveedor p order by p.razonSocial",Proveedor.class).getResultList());m.addAttribute("requerimientos",em.createQuery("select r from RequerimientoDireccion r order by r.fechaRecepcion desc",RequerimientoDireccion.class).getResultList());m.addAttribute("cotizaciones",em.createQuery("select c from Cotizacion c order by c.fechaCotizacion desc",Cotizacion.class).getResultList());return "necesidades-gestion";}
    @PostMapping("/necesidades/requerimientos") String requirement(@RequestParam long necesidadId,@RequestParam String codigo,@RequestParam String emisor,@RequestParam String detalle,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/necesidades/gestion",()->app.addRequirement(necesidadId,codigo,emisor,detalle,a,r),"Requerimiento vinculado al catálogo.");}
    @PostMapping("/necesidades/proveedores") String supplier(@RequestParam String ruc,@RequestParam String razonSocial,@RequestParam String telefono,@RequestParam String direccion,Authentication a,HttpServletRequest req,RedirectAttributes f){return run(f,"/necesidades/gestion",()->app.addSupplier(ruc,razonSocial,telefono,direccion,a,req),"Proveedor registrado.");}
    @PostMapping("/necesidades/cotizaciones") String quote(@RequestParam long necesidadId,@RequestParam long proveedorId,@RequestParam BigDecimal monto,@RequestParam int diasEntrega,@RequestParam String observacion,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/necesidades/gestion",()->app.addQuote(necesidadId,proveedorId,monto,diasEntrega,observacion,a,r),"Cotización registrada.");}
    @PostMapping("/necesidades/cotizaciones/{id}/seleccionar") String selectQuote(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/necesidades/gestion",()->app.selectQuote(id,a,r),"Cotización seleccionada.");}

    @GetMapping("/finanzas/pae") String pae(Model m){m.addAttribute("fondos",em.createQuery("select f from FondoPAE f",FondoPae.class).getResultList());m.addAttribute("personal",em.createQuery("select p from PersonalCocina p order by p.nombresCompletos",PersonalCocina.class).getResultList());m.addAttribute("insumos",em.createQuery("select i from InsumoPAE i order by i.nombreInsumo",InsumoPae.class).getResultList());return "pae";}
    @PostMapping("/finanzas/pae/personal") String staff(@RequestParam String nombres,@RequestParam String dni,@RequestParam String cargo,@RequestParam BigDecimal sueldo,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/pae",()->app.addKitchenStaff(nombres,dni,cargo,sueldo,a,r),"Personal de cocina registrado.");}
    @PostMapping("/finanzas/pae/insumos") String supply(@RequestParam String nombre,@RequestParam BigDecimal cantidad,@RequestParam String unidad,@RequestParam BigDecimal costo,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/pae",()->app.addSupply(nombre,cantidad,unidad,costo,a,r),"Insumo PAE agregado.");}

    @GetMapping("/finanzas/actividades") String activities(Model m){m.addAttribute("actividades",em.createQuery("select a from ActividadInstitucional a order by a.fechaInicio desc",ActividadInstitucional.class).getResultList());m.addAttribute("equipos",em.createQuery("select t from EquipoDeportivo t order by t.nombreEquipo",EquipoDeportivo.class).getResultList());m.addAttribute("inscripciones",em.createQuery("select i from InscripcionDeportiva i order by i.fechaInscripcion desc",InscripcionDeportiva.class).getResultList());m.addAttribute("ingresosEvento",em.createQuery("select x from IngresoEconomico x where x.actividad is not null order by x.fecha desc",IngresoEconomico.class).getResultList());m.addAttribute("egresosEvento",em.createQuery("select x from EgresoEconomico x where x.actividad is not null order by x.fecha desc",EgresoEconomico.class).getResultList());return "actividades";}
    @PostMapping("/finanzas/actividades") String activity(@RequestParam String nombre,@RequestParam LocalDate inicio,@RequestParam LocalDate fin,@RequestParam BigDecimal presupuesto,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/actividades",()->app.addActivity(nombre,inicio,fin,presupuesto,a,r),"Actividad institucional creada.");}
    @PostMapping("/finanzas/actividades/equipos") String team(@RequestParam long actividadId,@RequestParam String nombre,@RequestParam String disciplina,@RequestParam String delegado,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/actividades",()->app.addTeam(actividadId,nombre,disciplina,delegado,a,r),"Equipo inscrito.");}
    @PostMapping("/finanzas/actividades/inscripciones") String enrollment(@RequestParam long equipoId,@RequestParam BigDecimal costo,@RequestParam("comprobante") MultipartFile evidence,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/actividades",()->app.registerTeam(equipoId,costo,evidence,a,r),"Inscripción cobrada, comprobante archivado e ingreso vinculado al evento.");}
    @PostMapping("/finanzas/actividades/{id}/cerrar") String closeActivity(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas/actividades",()->app.closeActivity(id,a,r),"Actividad cerrada; su rendición queda consolidada.");}

    @PostMapping("/historial/periodos/{id}/activar") String activate(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.activatePeriod(id,a,r),"Periodo activado.");}
    @PostMapping("/historial/periodos/{id}/concluir") String closePeriod(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.closePeriod(id,a,r),"Periodo concluido. Ya puede registrar su evaluación.");}
    @PostMapping("/historial/integrantes/{id}/cesar") String cease(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.ceaseMember(id,a,r),"Cese de cargo registrado.");}
    @PostMapping("/historial/periodos/{id}/evaluacion") String evaluation(@PathVariable long id,@RequestParam String calificacion,@RequestParam String informe,@RequestParam String observaciones,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.evaluatePeriod(id,calificacion,informe,observaciones,a,r),"Evaluación de desempeño guardada.");}
    @PostMapping("/historial/candidatos") String candidate(@RequestParam long usuarioId,@RequestParam String cargo,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.registerCandidate(usuarioId,cargo,a,r),"Candidatura registrada.");}
    @PostMapping("/historial/candidatos/{id}") String validateCandidate(@PathVariable long id,@RequestParam boolean valido,@RequestParam String observaciones,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.validateCandidate(id,valido,observaciones,a,r),"Antecedentes del candidato revisados.");}
    private String run(RedirectAttributes flash,String target,Runnable task,String success){try{task.run();flash.addFlashAttribute("success",success);}catch(Exception e){flash.addFlashAttribute("error",Objects.requireNonNullElse(e.getMessage(),"No se pudo completar la operación."));}return "redirect:"+target;}
}
