package com.aluracursos.literalura.servicios;

import com.aluracursos.literalura.modelos.Autor;
import com.aluracursos.literalura.repositorio.BibliotecaRepositorio;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BibliotecaService {
    private final BibliotecaRepositorio repo;

    public BibliotecaService(BibliotecaRepositorio repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Autor> autoresVivosEn(int anio) {
        List<Autor> autores = repo.buscarAutoresVivosEnAnio(anio);
        autores.forEach(a -> a.getLibros().size());
        return autores;
    }
}
