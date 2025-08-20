package com.aluracursos.literalura.modelos;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record Libros(
        Long id,
        @JsonAlias("title") String titulo,
        @JsonAlias("authors") List<Autores> autores,
        @JsonAlias("summaries") List<String> resumenes,
        @JsonAlias("languages") List<String> idiomas,
        @JsonAlias("download_count") int cantidadDeDescargas
) {
    public String primerResumen() {
        return resumenes.isEmpty() ? "Actualmente, no se dispone de un resumen para este libro." : resumenes.get(0);
    }
}
