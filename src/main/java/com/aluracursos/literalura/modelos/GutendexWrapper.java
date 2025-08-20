package com.aluracursos.literalura.modelos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// PARA TENER SOLO UN LIBRO:
@JsonIgnoreProperties(ignoreUnknown = true)
public record GutendexWrapper(Libros libro) {

    //Jackson usará este factory para deserializar, recibe la lista "results" y devuelve el primer libro.
    @JsonCreator
    public static GutendexWrapper fromResults(
            @JsonProperty("results") List<Libros> results) {

        Libros first = (results == null || results.isEmpty())
                ? null
                : results.get(0);

        return new GutendexWrapper(first);
    }
}

