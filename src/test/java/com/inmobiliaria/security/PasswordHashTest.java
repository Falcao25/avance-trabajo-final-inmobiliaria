package com.inmobiliaria.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashTest {

    @Test
    void verificaLaContrasenaExacta() {
        String hash = PasswordHash.generar("Clave Ñ");

        assertTrue(PasswordHash.verificar("Clave Ñ", hash));
        assertFalse(PasswordHash.verificar("clave Ñ", hash));
        assertFalse(PasswordHash.verificar("Clave Ñ ", hash));
    }

    @Test
    void generaUnaSalDistintaCadaVez() {
        String primero = PasswordHash.generar("Clave de prueba");
        String segundo = PasswordHash.generar("Clave de prueba");

        assertNotEquals(primero, segundo);
        assertTrue(PasswordHash.verificar("Clave de prueba", primero));
        assertTrue(PasswordHash.verificar("Clave de prueba", segundo));
    }

    @Test
    void rechazaLosHashesMalformados() {
        assertFalse(PasswordHash.verificar("clave", "$pbkdf2-sha256$"));
        assertFalse(PasswordHash.verificar("clave", "$pbkdf2-sha256$600000$*$*"));
        assertFalse(PasswordHash.verificar("clave", "$pbkdf2-sha256$1$AA==$AA=="));
        assertFalse(PasswordHash.verificar("clave", "clave"));
    }
}
