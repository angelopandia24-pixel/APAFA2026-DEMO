package pe.edu.apafa.config;

import pe.edu.apafa.auditoria.model.*;
import pe.edu.apafa.comun.model.*;
import pe.edu.apafa.comunicacion.model.*;
import pe.edu.apafa.finanzas.model.*;
import pe.edu.apafa.historial.model.*;
import pe.edu.apafa.necesidades.model.*;
import pe.edu.apafa.usuarios.model.*;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pe.edu.apafa.service.AuditService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean WebMvcConfigurer auditReads(AuditService audit){return new WebMvcConfigurer(){@Override public void addInterceptors(InterceptorRegistry registry){registry.addInterceptor(new AuditReadInterceptor(audit)).addPathPatterns("/**").excludePathPatterns("/login","/css/**","/js/**","/images/**","/actuator/**");}};}
    @Bean @Profile("dev") CommandLineRunner developmentBootstrap(UsuarioRepository users, PasswordEncoder encoder,
            @Value("${app.admin.email}") String email, @Value("${app.admin.password:Cambiar123!}") String password) {
        return args -> {
            if(!users.existsByCorreoIgnoreCase(email)) {
                Usuario admin=new Usuario(); admin.setDni("00000000"); admin.setNombres("Administrador");
                admin.setApellidos("del sistema"); admin.setCorreo(email); admin.setPasswordHash(encoder.encode(password));
                admin.setRoles(Set.of("ADMINISTRADOR","PRESIDENTE","TESORERO","FISCAL","SECRETARIO","ASOCIADO"));
                users.save(admin);
            }
        };
    }
    @Bean @Profile("prod") CommandLineRunner productionBootstrap(UsuarioRepository users, PasswordEncoder encoder,
            EntityManager em, @Value("${app.admin.email:}") String email, @Value("${app.admin.password:}") String password) {
        return args -> {
            if(email.isBlank() || password.length()<12) throw new IllegalStateException("Configure APP_ADMIN_EMAIL y una APP_ADMIN_PASSWORD de al menos 12 caracteres antes de iniciar en producción.");
            if(!users.existsByCorreoIgnoreCase(email)) {
                Usuario admin=new Usuario(); admin.setDni("00000000"); admin.setNombres("Administrador"); admin.setApellidos("del sistema");
                admin.setCorreo(email); admin.setPasswordHash(encoder.encode(password)); admin.setRoles(Set.of("ADMINISTRADOR")); users.save(admin);
            }
        };
    }
}
