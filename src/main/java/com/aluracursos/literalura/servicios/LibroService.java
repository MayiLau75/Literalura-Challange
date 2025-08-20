package com.aluracursos.literalura.servicios;

import com.aluracursos.literalura.repositorio.BibliotecaRepositorio;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;
@Service
public class LibroService {
    private final BibliotecaRepositorio repo;

    public LibroService(BibliotecaRepositorio repo) {
        this.repo = repo;
    }

    public long totalEnIdioma(String idioma) {
        return repo.contarPorIdioma(idioma);
    }
}
