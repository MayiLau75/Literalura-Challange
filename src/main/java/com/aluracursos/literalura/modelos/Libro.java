package com.aluracursos.literalura.modelos;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "Libros")
public class Libro {
    @Id
    private long id;
    @Column(
            name = "titulo_libro",
            nullable = false,
            unique = true
    )
    private String titulo;
    @Column(columnDefinition = "TEXT")
    private String resumen;
    @ElementCollection
    private List<String> idiomas;
    private int cantidadDeDescargas;
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
            name = "libro_autor",
            joinColumns = @JoinColumn(name = "libro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    private Set<Autor> autores = new HashSet<>();

    public Libro(){};

    public Libro(Libros libros) {
        this.id = libros.id();
        this.titulo = libros.titulo();
        this.resumen = libros.primerResumen();
        this.idiomas = libros.idiomas();
        this.cantidadDeDescargas = libros.cantidadDeDescargas();
    }

    /* ============================================================ */
    public void addAutor(Autor autor) {
        // evita duplicados y mantiene el lado inverso
        if (autores.add(autor)) {     // solo si no estaba ya
            autor.getLibros().add(this);
        }
    }

    public void removeAutor(Autor autor) {
        if (autores.remove(autor)) { // si realmente estaba; Solo entra al bloque if si el autor era nuevo en la colección.
            autor.getLibros().remove(this);
        }
    }
    /* ============================================================ */

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public List<String> getIdiomas() {
        return idiomas;
    }

    public void setIdiomas(List<String> idiomas) {
        this.idiomas = idiomas;
    }

    public int getCantidadDeDescargas() {
        return cantidadDeDescargas;
    }

    public void setCantidadDeDescargas(int cantidadDeDescargas) {
        this.cantidadDeDescargas = cantidadDeDescargas;
    }

    public Set<Autor> getAutores() {
        return autores;
    }

    public void setAutores(Set<Autor> autores) {
        this.autores = autores;
    }

    @Override
    public String toString() {
        return  "=".repeat(40) + "\n" +
                "\tTítulo= " + titulo + "\n" +
                "\tResumen= " + resumen + "\n" +
                //", idiomas= " + idiomas +
                "\tCantidad de descargas= " + cantidadDeDescargas + "\n" +
                "=".repeat(40);
                //", autores= " + autores;
    }
}
