package pe.edu.apafa.config;

import pe.edu.apafa.comun.model.EstadoCuenta;
import pe.edu.apafa.usuarios.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pe.edu.apafa.service.SessionAuditService;
import pe.edu.apafa.service.PermissionAuthorization;
import org.springframework.security.authorization.AuthorizationDecision;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(12); }
    @Bean UserDetailsService userDetailsService(UsuarioRepository usuarios,jakarta.persistence.EntityManager em){
        return identificador -> usuarios.findByCorreoIgnoreCase(identificador.trim()).or(() -> usuarios.findAll().stream().filter(u -> u.getDni() != null && u.getDni().equals(identificador.trim())).findFirst()).map(u -> {
            if(u.getEstado()!=EstadoCuenta.ACTIVO) throw new DisabledException("La cuenta está inactiva o bloqueada.");
            var authorities=new java.util.ArrayList<org.springframework.security.core.GrantedAuthority>();
            u.getRoles().forEach(r->authorities.add(new SimpleGrantedAuthority("ROLE_"+r)));
            if(!u.getRoles().isEmpty())em.createQuery("select distinct p.codigoPermiso from Rol r join r.permisos p where r.estado=true and r.nombreRol in :roles",String.class).setParameter("roles",u.getRoles()).getResultList().forEach(code->authorities.add(new SimpleGrantedAuthority("PERM_"+code)));
            return User.withUsername(u.getCorreo()).password(u.getPasswordHash()).authorities(authorities).build();
        }).orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Usuario no encontrado"));
    }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http,@Value("${spring.profiles.active:dev}") String profile,SessionAuditService sessionAudit,UsuarioRepository usuarios,PermissionAuthorization permissionAuthorization) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/","/login","/atencion/publica","/atencion/publica/**","/publico/**","/archivos/**","/css/**","/js/**","/images/**","/actuator/health").permitAll()
                .anyRequest().access((authentication,context)->new AuthorizationDecision(permissionAuthorization.canAccess(authentication.get(),context.getRequest().getRequestURI().substring(context.getRequest().getContextPath().length()),context.getRequest().getMethod()))))
            .formLogin(f -> f.loginPage("/login").successHandler((request,response,auth) -> { sessionAudit.login(request,auth); response.sendRedirect("/dashboard"); }).permitAll())
            .logout(l -> l.addLogoutHandler(sessionAudit).logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .sessionManagement(s -> s.sessionFixation(f -> f.migrateSession()).maximumSessions(3))
            .headers(h -> h.frameOptions(frame -> frame.sameOrigin()).contentTypeOptions(c -> {}))
            .addFilterBefore(new AccountStatusFilter(usuarios),UsernamePasswordAuthenticationFilter.class);
        if(profile.contains("prod")) http.requiresChannel(channel -> channel.anyRequest().requiresSecure());
        return http.build();
    }
}
