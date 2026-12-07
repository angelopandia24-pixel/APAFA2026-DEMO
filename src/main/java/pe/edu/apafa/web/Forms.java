package pe.edu.apafa.web;

import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal; import java.time.LocalDate;

public final class Forms {
    private Forms() {}
    @Getter @Setter public static class UsuarioForm { private String dni,nombres,apellidos,correo,password; private java.util.Set<String> roles=new java.util.HashSet<>(java.util.Set.of("ASOCIADO")); }
    @Getter @Setter public static class TransactionForm { private LocalDate fecha=LocalDate.now(); private BigDecimal monto; private String concepto,categoria,tipoIngreso="CUOTA_ORDINARIA",origenAporte,numeroRecibo,destinoGasto,autorizadoPor,tipoComprobante="RECIBO",numeroSerie,rucEmisor; private Long asociadoId,actividadId; private boolean pae; }
    @Getter @Setter public static class NeedForm { private String titulo,descripcion,categoria="INFRAESTRUCTURA",nivelPrioridad="MEDIA"; }
    @Getter @Setter public static class PeriodForm { private LocalDate fechaInicio,fechaFin; }
    @Getter @Setter public static class MemberForm { private Long periodoId,usuarioId; private String cargo; private LocalDate fechaAsuncion=LocalDate.now(); }
    @Getter @Setter public static class PostForm { private String titulo,contenido,tipo="COMUNICADO",numeroActa,tipoAsamblea,lugar; private java.time.LocalDate fechaAsamblea; private java.time.LocalDateTime fechaConvocatoria; }
    @Getter @Setter public static class CommentForm { private String contenido; }
}
