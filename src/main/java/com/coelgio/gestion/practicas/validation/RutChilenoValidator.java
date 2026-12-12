package com.coelgio.gestion.practicas.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Calcula el dígito verificador con el algoritmo módulo 11 y lo compara con el
 * que viene en el RUT. Los valores nulos se consideran válidos: de la
 * obligatoriedad se encarga @NotBlank.
 */
public class RutChilenoValidator implements ConstraintValidator<RutChileno, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        if (valor == null) {
            return true;
        }
        // Se aceptan puntos (12.345.678-5) y minúsculas (k)
        String rut = valor.replace(".", "").trim().toUpperCase();
        if (!rut.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }
        String cuerpo = rut.substring(0, rut.length() - 2);
        char digitoIngresado = rut.charAt(rut.length() - 1);
        return calcularDigito(cuerpo) == digitoIngresado;
    }

    /** Módulo 11: se multiplica cada dígito (de derecha a izquierda) por 2,3,4,5,6,7,2,3... */
    static char calcularDigito(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }
}
