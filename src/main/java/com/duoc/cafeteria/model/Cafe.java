package com.duoc.cafeteria.model;

import java.util.List;

public class Cafe extends Bebida {
    public static final List<String> TIPOS_CAFE = List.of("Espresso", "Latte", "Capuccino");

    private boolean llevaLeche;
    private String tipoCafe;

    public Cafe(long id, boolean esFria, String descripcion, double volumenMl, double precio,
                boolean llevaLeche, String tipoCafe) {
        super(id, esFria, descripcion, volumenMl, precio);
        this.setLlevaLeche(llevaLeche);
        this.setTipoCafe(tipoCafe);
    }

    @Override
    public String toString() {
        return "Cafe{" +
                "llevaLeche=" + llevaLeche +
                ", tipoCafe='" + tipoCafe + '\'' +
                '}' + super.toString();
    }

    public boolean isLlevaLeche() {
        return llevaLeche;
    }

    public void setLlevaLeche(boolean llevaLeche) {
        this.llevaLeche = llevaLeche;
    }

    public String getTipoCafe() {
        return tipoCafe;
    }

    public void setTipoCafe(String tipoCafe) {
        if (tipoCafe == null || !TIPOS_CAFE.contains(tipoCafe)) {
            throw new IllegalArgumentException("Tipo de café no válido. Opciones: " + TIPOS_CAFE);
        }
        this.tipoCafe = tipoCafe;
    }
}
