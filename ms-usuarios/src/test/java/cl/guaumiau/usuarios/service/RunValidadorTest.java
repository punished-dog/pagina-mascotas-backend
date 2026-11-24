package cl.guaumiau.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RunValidadorTest {

    @Test
    void aceptaRunConDigitoCorrecto() {
        assertTrue(RunValidador.esValido("190110222"));
        assertTrue(RunValidador.esValido("19000015K"));
        assertTrue(RunValidador.esValido("19.011.022-2"));
    }

    @Test
    void rechazaRunConDigitoIncorrectoOLetras() {
        assertFalse(RunValidador.esValido("190110223"));
        assertFalse(RunValidador.esValido("19A110222"));
        assertFalse(RunValidador.esValido("123"));
    }

    @Test
    void calculaLaKyElCero() {
        assertEquals("K", RunValidador.calcularDv("19000015"));
        assertEquals("0", RunValidador.calcularDv("11111117"));
    }
}
