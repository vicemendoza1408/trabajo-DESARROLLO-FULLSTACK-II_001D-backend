package cl.fuma.tienda.util;

// Valida un RUN chileno con el algoritmo del "módulo 11".
// Formato pedido por el enunciado: sin puntos ni guion, entre 7 y 9 caracteres (por ejemplo 12345678K).
// Es la misma lógica que validarRun() de utils/validacionesUsuario.js en el frontend.
public final class ValidadorRun {

    private ValidadorRun() {
    }

    // Deja el RUN en mayúsculas y sin puntos, guiones ni espacios: "12.345.678-k" -> "12345678K".
    public static String normalizar(String run) {
        return run == null ? "" : run.replaceAll("[.\\-\\s]", "").toUpperCase();
    }

    public static boolean esValido(String run) {
        String limpio = normalizar(run);
        if (!limpio.matches("^\\d{6,8}[\\dK]$")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digitoIngresado = limpio.charAt(limpio.length() - 1);
        return calcularDigitoVerificador(cuerpo) == digitoIngresado;
    }

    // Recorre el número de derecha a izquierda multiplicando por 2, 3, 4, 5, 6, 7, 2, 3...
    // El dígito es 11 - (suma % 11); 11 se escribe 0 y 10 se escribe K.
    public static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }
}
