package com.coelgio.gestion.practicas.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validación propia: el texto debe ser un RUT chileno válido (con guion y
 * dígito verificador correcto). Ejemplo válido: 12345678-5
 */
@Documented
@Constraint(validatedBy = RutChilenoValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface RutChileno {

    String message() default "El RUT no es válido (formato 12345678-5 y dígito verificador correcto)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
