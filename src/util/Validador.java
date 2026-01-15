package util;

import excepciones.DatoInvalidoException;

public class Validador {

    public static String noVacio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede estar vacío.");
        }
        return valor.trim();
    }

    public static String correoValido(String correo) {
        correo = noVacio(correo, "Correo");
        if (!correo.contains("@") || correo.startsWith("@") || correo.endsWith("@")) {
            throw new DatoInvalidoException("Correo inválido. Ejemplo: usuario@dominio.com");
        }
        return correo;
    }

    // 🔽 MÉTODO MODIFICADO
    public static String cedulaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new DatoInvalidoException(
                    "La cédula debe contener exactamente 10 dígitos numéricos."
            );
        }
        return cedula;
    }
}
