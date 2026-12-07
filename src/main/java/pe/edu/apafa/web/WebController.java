package pe.edu.apafa.web;

import pe.edu.apafa.auditoria.model.*;
import pe.edu.apafa.comun.model.*;
import pe.edu.apafa.comunicacion.model.*;
import pe.edu.apafa.finanzas.model.*;
import pe.edu.apafa.historial.model.*;
import pe.edu.apafa.necesidades.model.*;
import pe.edu.apafa.usuarios.model.*;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;
import pe.edu.apafa.service.ApafaService;
import pe.edu.apafa.web.Forms.*;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Controller
public class WebController {
    private final EntityManager em; private final ApafaService app; private final UsuarioRepository users;
    public WebController(EntityManager em,ApafaService app,UsuarioRepository users){this.em=em;this.app=app;this.users=users;}
    @GetMapping("/login") String login(Model m){
        BigDecimal ing = app.total("IngresoEconomico");
        BigDecimal egr = app.total("EgresoEconomico");
        m.addAttribute("aforoEstudiantes", em.createQuery("select count(e) from Estudiante e", Long.class).getSingleResult());
        m.addAttribute("totalAsociados", users.count());
        m.addAttribute("necesidadesActivas", em.createQuery("select count(n) from NecesidadInstitucional n where n.estadoAtencion <> 'ATENDIDO'", Long.class).getSingleResult());
        m.addAttribute("publicacionesAbiertas", em.createQuery("select count(p) from PublicacionOficial p where p.estado='PUBLICADA'", Long.class).getSingleResult());
        m.addAttribute("saldoPublico", ing.subtract(egr));
        m.addAttribute("listaEstudiantes", em.createQuery("select e from Estudiante e order by e.grado, e.seccion", Estudiante.class).setMaxResults(8).getResultList());
        m.addAttribute("listaNecesidades", em.createQuery("select n from NecesidadInstitucional n order by n.fechaRegistro desc", NecesidadInstitucional.class).setMaxResults(6).getResultList());
        m.addAttribute("listaHistorial", em.createQuery("select i from IntegranteDirectiva i order by i.periodo.fechaInicio desc", IntegranteDirectiva.class).setMaxResults(6).getResultList());
        m.addAttribute("listaComunicados", em.createQuery("select p from PublicacionOficial p where p.estado='PUBLICADA' order by p.fechaPublicacion desc", PublicacionOficial.class).setMaxResults(5).getResultList());
        return "login";
    }
    @GetMapping("/") String index(){return "redirect:/login";}
    @GetMapping("/dashboard") String dashboard(Model m,Authentication a){
        boolean puedeConsultarFinanzas=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("PERM_FINANZAS_CONSULTAR"));
        BigDecimal ingresos=puedeConsultarFinanzas?app.total("IngresoEconomico"):BigDecimal.ZERO;
        BigDecimal egresos=puedeConsultarFinanzas?app.total("EgresoEconomico"):BigDecimal.ZERO;
        m.addAttribute("puedeConsultarFinanzas",puedeConsultarFinanzas);
        m.addAttribute("ingresos",ingresos);m.addAttribute("egresos",egresos);
        m.addAttribute("saldo",ingresos.subtract(egresos));
        m.addAttribute("usuarios",users.count());m.addAttribute("necesidades",em.createQuery("select count(n) from NecesidadInstitucional n where n.estadoAtencion <> 'ATENDIDO'",Long.class).getSingleResult());
        m.addAttribute("publicaciones",em.createQuery("select count(p) from PublicacionOficial p where p.estado='PUBLICADA'",Long.class).getSingleResult());
        m.addAttribute("movimientos",puedeConsultarFinanzas?app.recentTransactions():List.of());m.addAttribute("username",a.getName());return "dashboard";
    }
    @GetMapping("/usuarios") public String redirUsuarios(){return "redirect:/seguridad/roles";}
    @GetMapping("/usuarios/nuevo") public String redirUsuariosNuevo(){return "redirect:/seguridad/roles";}
    @PostMapping("/usuarios") String createUser(@ModelAttribute UsuarioForm form,Authentication a,HttpServletRequest r,RedirectAttributes flash){return run(flash,"/usuarios",()->app.createUser(form,a,r),"Usuario creado.");}
    @PostMapping("/usuarios/{id}/estado") String userState(@PathVariable long id,@RequestParam boolean activo,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/usuarios",()->app.setUserState(id,activo,a,r),"Estado de usuario actualizado.");}
    @GetMapping("/finanzas") String finance(Model m,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,@RequestParam(required=false) String categoria,@RequestParam(required=false) String tipo,@RequestParam(required=false) String comprobante){
        var ingresos=app.ingresos(desde,hasta,tipo,comprobante);var egresos=app.egresos(desde,hasta,categoria,comprobante);m.addAttribute("desde",desde);m.addAttribute("hasta",hasta);m.addAttribute("categoria",categoria);m.addAttribute("tipo",tipo);m.addAttribute("comprobante",comprobante);m.addAttribute("ingresos",ingresos);m.addAttribute("egresos",egresos);m.addAttribute("totalIngresos",ingresos.stream().filter(x->x.getEstado()!=EstadoTransaccion.ANULADO).map(IngresoEconomico::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add));m.addAttribute("totalEgresos",egresos.stream().filter(x->x.getEstado()!=EstadoTransaccion.ANULADO).map(EgresoEconomico::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add));return "finanzas";
    }
    @GetMapping("/finanzas/ingresos/nuevo") String incomeForm(Model m){m.addAttribute("form",new TransactionForm());m.addAttribute("asociados",users.findAll());m.addAttribute("actividades",em.createQuery("select a from ActividadInstitucional a order by a.fechaInicio desc",ActividadInstitucional.class).getResultList());return "ingreso-form";}
    @PostMapping("/finanzas/ingresos") String income(@ModelAttribute TransactionForm form,@RequestParam("comprobante") MultipartFile evidence,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas",()->app.registerIncome(form,evidence,a,r),"Ingreso registrado con comprobante.");}
    @GetMapping("/finanzas/egresos/nuevo") String expenseForm(Model m){m.addAttribute("form",new TransactionForm());m.addAttribute("actividades",em.createQuery("select a from ActividadInstitucional a order by a.fechaInicio desc",ActividadInstitucional.class).getResultList());return "egreso-form";}
    @PostMapping("/finanzas/egresos") String expense(@ModelAttribute TransactionForm form,@RequestParam("comprobante") MultipartFile evidence,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas",()->app.registerExpense(form,evidence,a,r),"Egreso registrado con comprobante.");}
    @PostMapping("/finanzas/anular/{tipo}/{id}") String cancel(@PathVariable String tipo,@PathVariable long id,@RequestParam String motivo,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/finanzas",()->app.cancelTransaction(tipo,id,motivo,a,r),"TransacciÃ³n anulada con trazabilidad.");}
    @GetMapping("/finanzas/exportar.xlsx") void excel(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,HttpServletResponse response)throws IOException{
        try(var workbook=new XSSFWorkbook()){var sheet=workbook.createSheet("RendiciÃ³n APAFA");var head=sheet.createRow(0);String[] labels={"Tipo","Fecha","Concepto","CategorÃ­a","Monto (S/)","Estado","Comprobante"};for(int i=0;i<labels.length;i++)head.createCell(i).setCellValue(labels[i]);int row=1;
            for(var x:app.ingresos(desde,hasta)){var rr=sheet.createRow(row++);rr.createCell(0).setCellValue("Ingreso");rr.createCell(1).setCellValue(x.getFecha().toString());rr.createCell(2).setCellValue(x.getConcepto());rr.createCell(3).setCellValue(String.valueOf(x.getTipoIngreso()));rr.createCell(4).setCellValue(x.getMonto().doubleValue());rr.createCell(5).setCellValue(String.valueOf(x.getEstado()));rr.createCell(6).setCellValue(x.getComprobante().getUrlArchivoDigital());}
            for(var x:app.egresos(desde,hasta)){var rr=sheet.createRow(row++);rr.createCell(0).setCellValue("Egreso");rr.createCell(1).setCellValue(x.getFecha().toString());rr.createCell(2).setCellValue(x.getConcepto());rr.createCell(3).setCellValue(x.getCategoriaGasto());rr.createCell(4).setCellValue(x.getMonto().doubleValue());rr.createCell(5).setCellValue(String.valueOf(x.getEstado()));rr.createCell(6).setCellValue(x.getComprobante().getUrlArchivoDigital());}
            for(int c=0;c<labels.length;c++)sheet.autoSizeColumn(c);response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");response.setHeader(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=rendicion-apafa.xlsx");workbook.write(response.getOutputStream());}
    }
    @GetMapping("/finanzas/exportar.pdf") void pdf(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,HttpServletResponse response)throws IOException{
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);response.setHeader(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=rendicion-apafa.pdf");Document doc=new Document(PageSize.A4.rotate());try{PdfWriter.getInstance(doc,response.getOutputStream());doc.open();doc.add(new Paragraph("APAFA - I.E. 9 de Diciembre | RendiciÃ³n de cuentas",FontFactory.getFont(FontFactory.HELVETICA_BOLD,16)));doc.add(new Paragraph("Periodo: "+(desde==null?"inicio":desde)+" a "+(hasta==null?"hoy":hasta)));doc.add(new Paragraph("Generado: "+LocalDate.now()));doc.add(new Paragraph(" "));PdfPTable table=new PdfPTable(new float[]{1,1.2f,3,2,1.3f,1.4f});table.setWidthPercentage(100);for(String h:List.of("Tipo","Fecha","Concepto","CategorÃ­a","Monto (S/)","Estado"))table.addCell(header(h));for(var x:app.ingresos(desde,hasta))addRow(table,"Ingreso",x.getFecha().toString(),x.getConcepto(),String.valueOf(x.getTipoIngreso()),x.getMonto(),x.getEstado());for(var x:app.egresos(desde,hasta))addRow(table,"Egreso",x.getFecha().toString(),x.getConcepto(),x.getCategoriaGasto(),x.getMonto(),x.getEstado());doc.add(table);doc.add(new Paragraph(" "));doc.add(new Paragraph("Ingresos: S/ "+app.ingresos(desde,hasta).stream().filter(x->x.getEstado()!=EstadoTransaccion.ANULADO).map(IngresoEconomico::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add)));doc.add(new Paragraph("Egresos: S/ "+app.egresos(desde,hasta).stream().filter(x->x.getEstado()!=EstadoTransaccion.ANULADO).map(EgresoEconomico::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add)));}catch(DocumentException e){throw new IOException(e);}finally{doc.close();}
    }
    private PdfPCell header(String text){PdfPCell c=new PdfPCell(new Phrase(text,FontFactory.getFont(FontFactory.HELVETICA_BOLD,9)));c.setBackgroundColor(new java.awt.Color(229,238,248));return c;}
    private void addRow(PdfPTable t,String type,String date,String concept,String category,BigDecimal amount,EstadoTransaccion state){for(String s:List.of(type,date,concept,category,amount.toPlainString(),state.name()))t.addCell(new Phrase(s,FontFactory.getFont(FontFactory.HELVETICA,8)));}
    @GetMapping("/necesidades") String needs(Model m){m.addAttribute("necesidades",em.createQuery("select n from NecesidadInstitucional n order by case n.nivelPrioridad when 'ALTA' then 1 when 'MEDIA' then 2 else 3 end, n.fechaRegistro desc",NecesidadInstitucional.class).getResultList());return "necesidades";}
    @GetMapping("/necesidades/nueva") String needForm(Model m){m.addAttribute("form",new NeedForm());return "necesidad-form";}
    @PostMapping("/necesidades") String need(@ModelAttribute NeedForm form,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/necesidades",()->app.createNeed(form,a,r),"Necesidad registrada.");}
    @PostMapping("/necesidades/{id}/estado") String needState(@PathVariable long id,@RequestParam String estado,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/necesidades",()->app.updateNeedState(id,estado,a,r),"Estado actualizado.");}
    @GetMapping("/historial") String history(Model m){m.addAttribute("periodos",em.createQuery("select p from PeriodoGestion p order by p.fechaInicio desc",PeriodoGestion.class).getResultList());m.addAttribute("usuarios",users.findAll());m.addAttribute("miembros",em.createQuery("select i from IntegranteDirectiva i order by i.periodo.fechaInicio desc",IntegranteDirectiva.class).getResultList());m.addAttribute("evaluaciones",em.createQuery("select e from EvaluacionDesempeno e order by e.fechaEvaluacion desc",EvaluacionDesempeno.class).getResultList());m.addAttribute("candidatos",em.createQuery("select c from CandidatoDirectiva c order by c.fechaPostulacion desc",CandidatoDirectiva.class).getResultList());m.addAttribute("periodForm",new PeriodForm());m.addAttribute("memberForm",new MemberForm());return "historial";}
    @PostMapping("/historial/periodos") String period(@ModelAttribute PeriodForm form,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.createPeriod(form,a,r),"Periodo registrado.");}
    @PostMapping("/historial/integrantes") String member(@ModelAttribute MemberForm form,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/historial",()->app.addMember(form,a,r),"Integrante asignado.");}
    @GetMapping("/publicaciones") String posts(Model m){var posts=em.createQuery("select p from PublicacionOficial p where p.estado='PUBLICADA' order by p.fechaPublicacion desc",PublicacionOficial.class).getResultList();m.addAttribute("posts",posts);m.addAttribute("borradores",em.createQuery("select p from PublicacionOficial p where p.estado='BORRADOR' order by p.creadoEn desc",PublicacionOficial.class).getResultList());Map<Long,List<Comentario>> comments=new HashMap<>();for(var c:em.createQuery("select c from Comentario c order by c.fechaComentario",Comentario.class).getResultList())comments.computeIfAbsent(c.getPublicacion().getId(),key->new ArrayList<>()).add(c);m.addAttribute("comentariosPorPost",comments);return "publicaciones";}
    @GetMapping("/publicaciones/nueva") String postForm(Model m){m.addAttribute("form",new PostForm());return "publicacion-form";}
    @PostMapping("/publicaciones") String post(@ModelAttribute PostForm form,@RequestParam(value="archivo",required=false) MultipartFile file,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/publicaciones",()->app.createPost(form,file,a,r),"PublicaciÃ³n registrada.");}
    @PostMapping("/publicaciones/{id}/aprobar") String approve(@PathVariable long id,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/publicaciones",()->app.approvePost(id,a,r),"PublicaciÃ³n aprobada y asociados notificados.");}
    @PostMapping("/publicaciones/{id}/comentarios") String comment(@PathVariable long id,@RequestParam String contenido,Authentication a,HttpServletRequest r,RedirectAttributes f){return run(f,"/publicaciones",()->app.comment(id,contenido,a,r),"Comentario agregado.");}
    @GetMapping("/notificaciones") String notifications(Model m,Authentication a){m.addAttribute("notificaciones",em.createQuery("select n from Notificacion n where n.usuario.correo=:mail order by n.fechaEmision desc",Notificacion.class).setParameter("mail",a.getName()).getResultList());return "notificaciones";}
    @PostMapping("/notificaciones/{id}/leer") String markRead(@PathVariable long id,Authentication a,RedirectAttributes f){return run(f,"/notificaciones",()->app.markNotificationRead(id,a),"NotificaciÃ³n marcada como leÃ­da.");}
    @GetMapping("/auditoria") String audit(Model m){m.addAttribute("eventos",app.auditEvents());return "auditoria";}
    @GetMapping("/archivos/{name:.+}") ResponseEntity<byte[]> localFile(@PathVariable String name,@org.springframework.beans.factory.annotation.Value("${app.storage.local-dir:./uploads}") String directory)throws IOException{if(name.contains("..")||name.contains("/")||name.contains("\\"))return ResponseEntity.badRequest().build();Path root=Path.of(directory).toAbsolutePath().normalize();Path p=root.resolve(name).normalize();if(!p.startsWith(root)||!Files.isRegularFile(p))return ResponseEntity.notFound().build();String type = java.nio.file.Files.probeContentType(p); if (type == null) type = "application/octet-stream";return ResponseEntity.ok().contentType(MediaType.parseMediaType(type)).header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\""+name+"\"").body(Files.readAllBytes(p));}
    private String run(RedirectAttributes flash,String target,Runnable task,String success){try{task.run();flash.addFlashAttribute("success",success);}catch(Exception e){flash.addFlashAttribute("error",Objects.requireNonNullElse(e.getMessage(),"No se pudo completar la operaciÃ³n."));}return "redirect:"+target;}
}


