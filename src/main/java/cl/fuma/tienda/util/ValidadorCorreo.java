package cl.fuma.tienda.util;

import java.util.List;

// Regla del enunciado para los correos: máximo 100 caracteres y solo los dominios
// @duoc.cl, @profesor.duoc.cl y @gmail.com. La usan el registro, el mantenedor de usuarios,
// el inicio de sesión y el formulario de contacto.
public final class ValidadorCorreo {

    public static final int LARGO_MAXIMO = 100;
    public static final List<String> DOMINIOS_PERMITIDOS = List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    private ValidadorCorreo() {
    }

    public static boolean esValido(String correo) {
        if (correo == null) {
            return false;
        }
        String limpio = correo.trim().toLowerCase();
        if (limpio.isEmpty() || limpio.length() > LARGO_MAXIMO || !limpio.matches("^[^\\s@]+@[^\\s@]+$")) {
            return false;
        }
        return DOMINIOS_PERMITIDOS.stream().anyMatch(limpio::endsWith);
    }
}
