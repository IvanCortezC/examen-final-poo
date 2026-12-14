package com.duoc.cafeteria.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JugoNaturalTest {
    private JugoNatural jugoValido() {
        return new JugoNatural(1, true, "Jugo de frutilla", 400, 3200, "Frutilla", true, 8, 15);
    }

    @Test
    @DisplayName("Un jugo válido guarda todos los atributos y hereda de Bebida")
    void jugoValidoGuardaAtributos() {
        JugoNatural jugo = jugoValido();
        assertTrue(jugo instanceof Bebida);
        assertEquals("Frutilla", jugo.getFruta());
        assertTrue(jugo.isLlevaAzucar());
        assertEquals(8, jugo.getFrutasPorVaso());
        assertEquals(15, jugo.getGramosAzucar());
        assertEquals("Jugo de frutilla", jugo.getDescripcion());
    }

    @Test
    @DisplayName("Un jugo sin azúcar con 0 gramos es válido")
    void jugoSinAzucar() {
        JugoNatural jugo = new JugoNatural(0, true, "Jugo de naranja", 350, 2900, "Naranja", false, 4, 0);
        assertFalse(jugo.isLlevaAzucar());
        assertEquals(0, jugo.getGramosAzucar());
    }

    @Test
    void frutaInvalidaOVaciaLanzaExcepcion() {
        JugoNatural jugo = jugoValido();
        assertThrows(IllegalArgumentException.class, () -> jugo.setFruta("Kiwi"));
        assertThrows(IllegalArgumentException.class, () -> jugo.setFruta(null));
    }

    @Test
    void frutasPorVasoFueraDeRangoLanzaExcepcion() {
        JugoNatural jugo = jugoValido();
        assertThrows(IllegalArgumentException.class, () -> jugo.setFrutasPorVaso(0));
        assertThrows(IllegalArgumentException.class, () -> jugo.setFrutasPorVaso(11));
        jugo.setFrutasPorVaso(10);
        assertEquals(10, jugo.getFrutasPorVaso());
    }

    @Test
    void gramosFueraDeRangoLanzaExcepcion() {
        JugoNatural jugo = jugoValido();
        assertThrows(IllegalArgumentException.class, () -> jugo.setGramosAzucar(-1));
        assertThrows(IllegalArgumentException.class, () -> jugo.setGramosAzucar(50.5));
    }

    @Test
    @DisplayName("Validación cruzada: gramos de azúcar coherentes con 'lleva azúcar'")
    void gramosDebenSerCoherentesConLlevaAzucar() {
        assertThrows(IllegalArgumentException.class,
                () -> new JugoNatural(0, true, "Jugo", 350, 2900, "Mango", false, 2, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new JugoNatural(0, true, "Jugo", 350, 2900, "Mango", true, 2, 0));
    }

    @Test
    @DisplayName("Las validaciones heredadas de Bebida también aplican al jugo")
    void validacionesHeredadas() {
        assertThrows(IllegalArgumentException.class,
                () -> new JugoNatural(0, true, " ", 350, 2900, "Mango", false, 2, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new JugoNatural(0, true, "Jugo", 0, 2900, "Mango", false, 2, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new JugoNatural(0, true, "Jugo", 350, 0, "Mango", false, 2, 0));
    }
}
