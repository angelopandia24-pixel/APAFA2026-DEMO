# Sistema web de gestión APAFA

Aplicación para la Asociación de Padres de Familia de la I.E. 9 de Diciembre, Ayacucho. La implementación sigue los seis módulos, las 31 clases del diccionario, los 25 requisitos funcionales, los requisitos de calidad y los flujos CU-01 a CU-10 del documento del proyecto.

## Requisitos

- JDK 21 (LTS) y Maven 3.9 o posterior.
- Para desarrollo local se usa H2 en disco; no hace falta instalar una base de datos.
- Para producción: PostgreSQL (Neon), una cuenta Cloudinary para adjuntos y variables de entorno configuradas.

## Inicio local

```powershell
mvn spring-boot:run
```

Abre `http://localhost:8080`. La primera ejecución crea el usuario administrador local:

- Correo: `admin@apafa.local`
- Contraseña inicial: `Cambiar123!`

La contraseña puede sobreescribirse con `APP_ADMIN_PASSWORD`. Cambia la contraseña de inicio desde **Contraseña** antes de cargar datos reales. La base H2 se guarda en `data/apafa` y los adjuntos locales en `uploads/`.

## Módulos y rutas

| Módulo | Funciones incluidas | Ruta |
|---|---|---|
| Usuarios y seguridad | Inicio y cierre de sesión, cuentas, permisos RBAC editables, estudiantes y apoderados, cambio de contraseña, sesiones y auditoría de acceso | `/usuarios`, `/seguridad/roles`, `/usuarios/estudiantes`, `/cuenta/clave` |
| Historial dirigencial | Periodos de dos años sin traslape, activar/concluir, cargos y ceses, evaluaciones, candidaturas y validación de antecedentes | `/historial`, `/historial/gestion` |
| Finanzas y rendición | Ingresos y egresos con comprobante obligatorio, anulaciones trazables, filtros, balances y exportación PDF/Excel | `/finanzas` |
| Programa PAE | Fondo separado con saldo, personal de cocina e inventario de insumos | `/finanzas/pae` |
| Actividades deportivas | Eventos, equipos, inscripciones cobradas y vinculadas al ingreso financiero, presupuesto y comprobantes | `/finanzas/actividades` |
| Catálogo de necesidades | Prioridad, categoría, estado de atención, oficios de Dirección/Subdirección, proveedores y cotizaciones | `/necesidades`, `/necesidades/gestion` |
| Comunicación | Comunicados, actas/convocatorias PDF, borradores y aprobación del Presidente, comentarios y notificaciones | `/publicaciones` |
| Auditoría | Bitácora de solo inserción para operaciones administrativas y financieras | `/auditoria` |

Los perfiles disponibles son Administrador, Tesorero, Fiscal, Asociado, Presidente, Secretario y Delegado de deporte. El Administrador puede ajustar los códigos de permiso por rol desde **Roles**; el control de acceso consulta esas asignaciones al proteger cada módulo. El registro financiero exige un comprobante JPG, PNG o PDF de hasta 5 MB. Las correcciones se hacen anulando el movimiento con un motivo; los movimientos no se borran.

## Producción en Render + Neon

El repositorio incluye `Dockerfile` y `render.yaml`. Crea una base PostgreSQL en Neon y configura en el servicio web:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | URL JDBC de Neon, por ejemplo `jdbc:postgresql://HOST/BASE?sslmode=require` |
| `DATABASE_USERNAME` | Usuario de la base de datos |
| `DATABASE_PASSWORD` | Contraseña de la base de datos |
| `APP_ADMIN_EMAIL` | Correo de la cuenta administradora inicial |
| `APP_ADMIN_PASSWORD` | Contraseña inicial segura, al menos 12 caracteres |
| `CLOUDINARY_CLOUD_NAME` | Nombre de nube de Cloudinary |
| `CLOUDINARY_API_KEY` | Clave API de Cloudinary |
| `CLOUDINARY_API_SECRET` | Secreto API de Cloudinary |

En producción la aplicación requiere HTTPS y Cloudinary: el disco de un servicio web puede ser efímero. Hibernate crea/actualiza las tablas al iniciar (`ddl-auto=update`). Configura en Neon las copias de seguridad automáticas con una frecuencia semanal o mayor para cumplir el requisito de respaldo. El endpoint de salud es `/actuator/health`.

## Estructura

- `pe.edu.apafa.model.Domain`: entidades de dominio por módulos y herencia de `TransaccionFinanciera`.
- `pe.edu.apafa.web`: controladores MVC y formularios.
- `pe.edu.apafa.service`: reglas de negocio, archivos y bitácora.
- `pe.edu.apafa.repository`: acceso de usuarios mediante Spring Data JPA.
- `pe.edu.apafa.config`: seguridad, perfiles y carga inicial del administrador.
- `src/main/resources/templates`: vistas Thymeleaf en español.
- `src/main/resources/static`: estilos adaptables.

## Decisiones de implementación

- Las contraseñas usan BCrypt y Spring Security administra sesiones con cierre e invalidación; en producción se fuerza HTTPS.
- El almacenamiento local solo se usa en desarrollo. En producción se suben archivos a Cloudinary y se registra una URL segura.
- Los registros de auditoría son inmutables a nivel de Hibernate; la aplicación no expone una operación de borrado.
- Las credenciales de producción se toman del entorno y no se guardan en el código.
- La aplicación conserva datos personales y escolares; limita las cuentas activas a personal autorizado y comparte los datos solo con usuarios autenticados.
