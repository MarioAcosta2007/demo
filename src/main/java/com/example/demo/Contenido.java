package com.example.demo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Contenido implements Comparable<Contenido> {
    private int id;
    private String titulo;
    private String genero;
    private String creador;
    private boolean vista;

    public Contenido() {
        this.titulo = "";
        this.genero = "Sin especificar";
        this.creador = "Desconocido";
        this.vista = false;
    }

    public Contenido(int id, String titulo, String genero, String creador, boolean vista) throws DatosInvalidosException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new DatosInvalidosException("El título no puede estar vacío.");
        }
        if (genero == null || genero.trim().isEmpty()) {
            throw new DatosInvalidosException("El género no puede estar vacío.");
        }
        if (creador == null || creador.trim().isEmpty()) {
            throw new DatosInvalidosException("El creador no puede estar vacío.");
        }
        this.id = id;
        this.titulo = titulo.trim();
        this.genero = genero.trim();
        this.creador = creador.trim();
        this.vista = vista;
    }

    public void alterarVisto() {
        this.vista = !this.vista;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    @Override
    public int compareTo(Contenido otro) {
        return this.titulo.compareToIgnoreCase(otro.getTitulo());
    }
}
