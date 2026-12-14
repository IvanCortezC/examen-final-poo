package com.duoc.cafeteria.model;

import java.util.List;

public class Te extends Bebida {
    public static final List<String> VARIEDADES = List.of("Negro", "Verde", "Rooibos");

    private boolean esOrganico;
    private String variedad;

    public Te(long id, boolean esFria, String descripcion, double volumenMl, double precio,
              boolean esOrganico, String variedad) {
        super(id, esFria, descripcion, volumenMl, precio);
        this.setEsOrganico(esOrganico);
        this.setVariedad(variedad);
    }

    @Override
    public String toString() {
        return "Te{" +
                "esOrganico=" + esOrganico +
                ", variedad='" + variedad + '\'' +
                '}' + super.toString();
    }

    public boolean isEsOrganico() {
        return esOrganico;
    }

    public void setEsOrganico(boolean esOrganico) {
        this.esOrganico = esOrganico;
    }

    public String getVariedad() {
        return variedad;
    }

    public void setVariedad(String variedad) {
        if (variedad == null || !VARIEDADES.contains(variedad)) {
            throw new IllegalArgumentException("Variedad de té no válida. Opciones: " + VARIEDADES);
        }
        this.variedad = variedad;
    }
}
