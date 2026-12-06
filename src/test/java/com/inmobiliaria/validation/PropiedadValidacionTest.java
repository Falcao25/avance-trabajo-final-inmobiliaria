package com.inmobiliaria.validation;

import com.inmobiliaria.model.Propiedad;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropiedadValidacionTest {

    @Test
    void aceptaPrecioYAreaCero() {
        assertTrue(PropiedadValidacion.validar(propiedadValida()).isEmpty());
    }

    @Test
    void cuentaCaracteresUnicodeEnElTitulo() {
        Propiedad propiedad = propiedadValida();
        propiedad.setTitulo("😀".repeat(180));

        assertTrue(PropiedadValidacion.validar(propiedad).isEmpty());
    }

    @Test
    void rechazaDescripcionQueSuperaLaCapacidadEnBytes() {
        Propiedad propiedad = propiedadValida();
        propiedad.setDescripcion("😀".repeat(16384));

        assertTrue(PropiedadValidacion.validar(propiedad).stream()
                .anyMatch(error -> error.contains("65535 bytes UTF-8")));
    }

    @Test
    void redondeaElPrecioALaEscalaDeMySql() {
        Propiedad propiedad = propiedadValida();
        propiedad.setPrecio(new BigDecimal("12.345"));

        PropiedadValidacion.normalizar(propiedad);

        assertEquals(new BigDecimal("12.35"), propiedad.getPrecio());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc", "2147483648"})
    void rechazaIdentificadoresInvalidos(String id) {
        assertThrows(IllegalArgumentException.class, () -> PropiedadValidacion.idPositivo(id));
    }

    private Propiedad propiedadValida() {
        Propiedad propiedad = new Propiedad();
        propiedad.setTitulo("Casa de prueba");
        propiedad.setUbicacion("Lima");
        propiedad.setPrecio(BigDecimal.ZERO);
        propiedad.setTipo("CASA");
        propiedad.setTipoOperacion("VENTA");
        propiedad.setEstado("DISPONIBLE");
        return propiedad;
    }
}
