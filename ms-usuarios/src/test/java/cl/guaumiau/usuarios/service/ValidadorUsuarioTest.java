package cl.guaumiau.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorUsuarioTest {

    @Test
    void aceptaRunConDigitoCorrecto() {
        assertTrue(ValidadorUsuario.esValido("190110222"));
        assertTrue(ValidadorUsuario.esValido("19000015K"));
        assertTrue(ValidadorUsuario.esValido("19.011.022-2"));
    }

    @Test
    void rechazaRunConDigitoIncorrectoOLetras() {
        assertFalse(ValidadorUsuario.esValido("190110223"));
        assertFalse(ValidadorUsuario.esValido("19A110222"));
        assertFalse(ValidadorUsuario.esValido("123"));
    }

    @Test
    void calculaLaKyElCero() {
        assertEquals("K", ValidadorUsuario.calcularDv("19000015"));
        assertEquals("0", ValidadorUsuario.calcularDv("11111117"));
    }
}
