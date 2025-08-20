package com.aluracursos.literalura.modelos;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "Autores")
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto incremental
    private long id;
    private String nombre;
    @Column(name = "anio_nacimiento")
    private Integer añoDeNacimiento;
    @Column(name = "anio_muerte")
    private Integer añoDeMuerte;
    @ManyToMany(mappedBy = "autores")
    private Set<Libro> libros = new HashSet<>();

    public Autor() {}

    public Autor(Autores autores) {
        this.nombre = autores.nombre();
        this.añoDeNacimiento = autores.añoDeNacimiento();
        this.añoDeMuerte = autores.añoDeMuerte();
    }

    /* ============================================================ */
    public void addLibro(Libro libro) {
        if (libros.add(libro)) {
            libro.getAutores().add(this);
        }
    }

    public void removeLibro(Libro libro) {
        if (libros.remove(libro)) {
            libro.getAutores().remove(this);
        }
    }
    /* ============================================================ */

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getAñoDeNacimiento() {
        return añoDeNacimiento;
    }

    public void setAñoDeNacimiento(int añoDeNacimiento) {
        this.añoDeNacimiento = añoDeNacimiento;
    }

    public Integer getAñoDeMuerte() {
        return añoDeMuerte;
    }

    public void setAñoDeMuerte(int añoDeMuerte) {
        this.añoDeMuerte = añoDeMuerte;
    }

    public Set<Libro> getLibros() {
        return libros;
    }

    public void setLibros(Set<Libro> libros) {
        this.libros = libros;
    }

    @Override
    public String toString() {
        return "Autor: \n" +
                "\tNombre= " + nombre + "\n" +
                "\tAño de nacimiento= " + añoDeNacimiento + "\n" +
                "\tAño de Muerte=" + añoDeMuerte;
                //", libros=" + libros; 🔹
    }
}
