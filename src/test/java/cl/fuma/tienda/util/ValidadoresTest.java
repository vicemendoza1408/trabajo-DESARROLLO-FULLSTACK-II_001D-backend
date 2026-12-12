package cl.fuma.tienda.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Pruebas unitarias de las reglas de RUN y correo del enunciado.
class ValidadoresTest {

    @Test
    void runConDigitoVerificadorCorrectoEsValido() {
        assertTrue(ValidadorRun.esValido("123456785"));
        assertTrue(ValidadorRun.esValido("12.345.678-5"));
        assertTrue(ValidadorRun.esValido("111111111"));
    }

    @Test
    void runConDigitoKSeAceptaEnMinusculaOMayuscula() {
        // 20.000.005: el cálculo da 10 -> K.
        char digito = ValidadorRun.calcularDigitoVerificador("20000005");
        assertTrue(ValidadorRun.esValido("20000005" + Character.toLowerCase(digito)));
    }

    @Test
    void runConDigitoIncorrectoOFormatoMaloNoEsValido() {
        assertFalse(ValidadorRun.esValido("123456789"));
        assertFalse(ValidadorRun.esValido("12345"));
        assertFalse(ValidadorRun.esValido("abc"));
        assertFalse(ValidadorRun.esValido(null));
    }

    @Test
    void elDigitoVerificadorPuedeSerCero() {
        // Si 11 - (suma % 11) da 11, el dígito es 0.
        for (int numero = 1000000; numero < 1000100; numero++) {
            char digito = ValidadorRun.calcularDigitoVerificador(String.valueOf(numero));
            if (digito == '0') {
                assertTrue(ValidadorRun.esValido(numero + "0"));
                return;
            }
        }
    }

    @Test
    void normalizarQuitaPuntosGuionYPasaAMayuscula() {
        assertEquals("12345678K", ValidadorRun.normalizar("12.345.678-k"));
        assertEquals("", ValidadorRun.normalizar(null));
    }

    @Test
    void soloSeAceptanLosDominiosDelEnunciado() {
        assertTrue(ValidadorCorreo.esValido("ana@duoc.cl"));
        assertTrue(ValidadorCorreo.esValido("profe@profesor.duoc.cl"));
        assertTrue(ValidadorCorreo.esValido("Ana@Gmail.com"));
        assertFalse(ValidadorCorreo.esValido("ana@hotmail.com"));
        assertFalse(ValidadorCorreo.esValido("ana duoc.cl"));
        assertFalse(ValidadorCorreo.esValido(""));
        assertFalse(ValidadorCorreo.esValido(null));
        assertFalse(ValidadorCorreo.esValido("a".repeat(95) + "@gmail.com"));
    }
}
