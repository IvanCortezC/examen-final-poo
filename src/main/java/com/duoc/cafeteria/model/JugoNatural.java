package com.duoc.cafeteria.model;

import java.util.List;

public class JugoNatural extends Bebida {
    public static final List<String> FRUTAS = List.of("Naranja", "Frutilla", "Piña", "Mango", "Manzana");
    public static final int MAX_FRUTAS_POR_VASO = 10;
    public static final double MAX_GRAMOS_AZUCAR = 50;

    private String fruta;
    private boolean llevaAzucar;
    private int frutasPorVaso;
    private double gramosAzucar;

    public JugoNatural(long id, boolean esFria, String descripcion, double volumenMl, double precio,
                       String fruta, boolean llevaAzucar, int frutasPorVaso, double gramosAzucar) {
        super(id, esFria, descripcion, volumenMl, precio);
        this.setFruta(fruta);
        this.setLlevaAzucar(llevaAzucar);
        this.setFrutasPorVaso(frutasPorVaso);
        this.setGramosAzucar(gramosAzucar);
    }

    @Override
    public String toString() {
        return "JugoNatural{" +
                "fruta='" + fruta + '\'' +
                ", llevaAzucar=" + llevaAzucar +
                ", frutasPorVaso=" + frutasPorVaso +
                ", gramosAzucar=" + gramosAzucar +
                '}' + super.toString();
    }

    public String getFruta() {
        return fruta;
    }

    public void setFruta(String fruta) {
        if (fruta == null || !FRUTAS.contains(fruta)) {
            throw new IllegalArgumentException("Fruta no válida. Opciones: " + FRUTAS);
        }
        this.fruta = fruta;
    }

    public boolean isLlevaAzucar() {
        return llevaAzucar;
    }

    public void setLlevaAzucar(boolean llevaAzucar) {
        this.llevaAzucar = llevaAzucar;
    }

    public int getFrutasPorVaso() {
        return frutasPorVaso;
    }

    public void setFrutasPorVaso(int frutasPorVaso) {
        if (frutasPorVaso < 1 || frutasPorVaso > MAX_FRUTAS_POR_VASO) {
            throw new IllegalArgumentException("Las frutas por vaso deben estar entre 1 y " + MAX_FRUTAS_POR_VASO);
        }
        this.frutasPorVaso = frutasPorVaso;
    }

    public double getGramosAzucar() {
        return gramosAzucar;
    }

    public void setGramosAzucar(double gramosAzucar) {
        if (gramosAzucar < 0 || gramosAzucar > MAX_GRAMOS_AZUCAR) {
            throw new IllegalArgumentException("Los gramos de azúcar deben estar entre 0 y " + (int) MAX_GRAMOS_AZUCAR);
        }
        if (!llevaAzucar && gramosAzucar > 0) {
            throw new IllegalArgumentException("Si el jugo no lleva azúcar, los gramos deben ser 0");
        }
        if (llevaAzucar && gramosAzucar <= 0) {
            throw new IllegalArgumentException("Si el jugo lleva azúcar, debes indicar los gramos (mayor a 0)");
        }
        this.gramosAzucar = gramosAzucar;
    }
}
