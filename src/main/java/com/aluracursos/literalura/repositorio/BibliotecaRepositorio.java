package com.aluracursos.literalura.repositorio;

import com.aluracursos.literalura.modelos.Autor;
import com.aluracursos.literalura.modelos.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BibliotecaRepositorio extends JpaRepository <Libro, Long> {

    @Query("""
       SELECT l
       FROM Libro l 
       LEFT JOIN FETCH l.autores
       WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
       """)
    Optional<Libro> findFirstByTituloContainingIgnoreCaseFetch(@Param("titulo") String titulo);

    // =======================================================

    @Query("""
       SELECT DISTINCT l
       FROM  Libro  l
       JOIN FETCH  l.idiomas i
       WHERE i = :idioma
       """)
    List<Libro> buscarPorIdiomaFetch(@Param("idioma") String idioma);

    // =======================================================

    @Query(value = """
       SELECT DISTINCT a.*
       FROM autores a
       JOIN libro_autor la ON a.id = la.autor_id
       WHERE a.anio_nacimiento <= :anio
         AND (a.anio_muerte IS NULL OR a.anio_muerte >= :anio)
       """, nativeQuery = true)
    List<Autor> buscarAutoresVivosEnAnio(@Param("anio") Integer anio);

    // =======================================================

    @Query("""
           SELECT COUNT(l)
           FROM Libro l
           JOIN l.idiomas i
           WHERE i = :idioma
           """)
    long contarPorIdioma(@Param("idioma") String idioma);
}
