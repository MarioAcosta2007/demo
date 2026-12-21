package com.example.demo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Serie extends Contenido {
    private int numeroTemporadas;

    public Serie() {
        super();
        this.numeroTemporadas = 1;
    }

    public Serie(int id, String titulo, int numeroTemporadas, String genero, String creador, boolean vista) throws DatosInvalidosException {
        super(id, titulo, genero, creador, vista);
        if (numeroTemporadas < 1) {
            throw new DatosInvalidosException("El número de temporadas debe ser al menos 1.");
        }
        this.numeroTemporadas = numeroTemporadas;
    }

    @Override
    public String getTipo() {
        return "Serie";
    }

    @Override
    public String getDetalle() {
        return this.numeroTemporadas == 1 ? "1 temporada" : this.numeroTemporadas + " temporadas";
    }
}
