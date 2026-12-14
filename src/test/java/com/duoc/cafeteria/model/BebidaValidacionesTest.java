package com.duoc.cafeteria.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BebidaValidacionesTest {
    @Test
    void cafeValido() {
        Cafe cafe = new Cafe(1, false, "Latte de vainilla", 300, 2800, true, "Latte");
        assertEquals("Latte", cafe.getTipoCafe());
        assertTrue(cafe.isLlevaLeche());
    }

    @Test
    void cafeConTipoInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cafe(1, false, "Café raro", 300, 2800, true, "Mocaccino"));
    }

    @Test
    void teValido() {
        Te te = new Te(1, false, "Té verde", 250, 2200, true, "Verde");
        assertEquals("Verde", te.getVariedad());
        assertTrue(te.isEsOrganico());
    }

    @Test
    void teConVariedadInvalidaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Te(1, false, "Té raro", 250, 2200, true, "Azul"));
    }

    @Test
    void descripcionMuyLargaLanzaExcepcion() {
        String larga = new String(new char[101]).replace('\0', 'a');
        assertThrows(IllegalArgumentException.class,
                () -> new Cafe(1, false, larga, 300, 2800, true, "Latte"));
    }

    @Test
    void idNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cafe(-1, false, "Latte", 300, 2800, true, "Latte"));
    }
}
