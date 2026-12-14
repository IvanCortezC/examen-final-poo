package com.duoc.cafeteria.model;

public abstract class Bebida {
    private long id;
    private boolean esFria;
    private String descripcion;
    private double volumenMl;
    private double precio;

    public Bebida(long id, boolean esFria, String descripcion, double volumenMl, double precio) {
        this.setId(id);
        this.setEsFria(esFria);
        this.setDescripcion(descripcion);
        this.setVolumenMl(volumenMl);
        this.setPrecio(precio);
    }

    @Override
    public String toString() {
        return "Bebida{" +
                "id=" + id +
                ", esFria=" + esFria +
                ", descripcion='" + descripcion + '\'' +
                ", volumenMl=" + volumenMl +
                ", precio=" + precio +
                '}';
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo");
        }
        this.id = id;
    }

    public boolean isEsFria() {
        return esFria;
    }

    public void setEsFria(boolean esFria) {
        this.esFria = esFria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía");
        }
        if (descripcion.trim().length() > 100) {
            throw new IllegalArgumentException("La descripción no puede superar los 100 caracteres");
        }
        this.descripcion = descripcion.trim();
    }

    public double getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(double volumenMl) {
        if (volumenMl > 0 && volumenMl <= 1000) {
            this.volumenMl = volumenMl;
        } else {
            throw new IllegalArgumentException("El volumen debe ser mayor a 0 y no superar los 1000 ml");
        }
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio > 0 && precio <= 100000) {
            this.precio = precio;
        } else {
            throw new IllegalArgumentException("El precio debe ser mayor a 0 y no superar los 100000");
        }
    }
}
