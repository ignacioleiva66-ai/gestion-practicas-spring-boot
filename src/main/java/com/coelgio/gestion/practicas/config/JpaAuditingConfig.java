package com.coelgio.gestion.practicas.config;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Activa la auditoría de JPA. Además de las fechas (@CreatedDate y
 * @LastModifiedDate), registra QUIÉN hizo el cambio (@CreatedBy y
 * @LastModifiedBy).
 *
 * Como el proyecto no tiene login, el usuario se toma del encabezado HTTP
 * "X-Usuario" (por ejemplo "profesor.soto"). Si no viene, se guarda "sistema".
 * Con Spring Security bastaría reemplazar esto por el usuario autenticado.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    private static final String ENCABEZADO_USUARIO = "X-Usuario";
    private static final String USUARIO_POR_DEFECTO = "sistema";

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos) {
                String usuario = atributos.getRequest().getHeader(ENCABEZADO_USUARIO);
                if (usuario != null && !usuario.isBlank()) {
                    String limpio = usuario.trim();
                    // La columna admite 100 caracteres
                    return Optional.of(limpio.length() > 100 ? limpio.substring(0, 100) : limpio);
                }
            }
            return Optional.of(USUARIO_POR_DEFECTO);
        };
    }
}
