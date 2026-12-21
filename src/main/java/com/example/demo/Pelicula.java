package com.example.demo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Pelicula extends Contenido {
    private int duracion;

    public Pelicula() {
        super();
        this.duracion = 90;
    }

    public Pelicula(int id, String titulo, int duracion, String genero, String creador, boolean vista) throws DatosInvalidosException {
        super(id, titulo, genero, creador, vista);
        if (duracion < 1) {
            throw new DatosInvalidosException("La duración debe ser al menos de 1 minuto.");
        }
        this.duracion = duracion;
    }

    @Override
    public String getTipo() {
        return "Película";
    }

    @Override
    public String getDetalle() {
        return this.duracion + " min";
    }
}
