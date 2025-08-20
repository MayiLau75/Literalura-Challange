package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.modelos.*;
import com.aluracursos.literalura.repositorio.BibliotecaRepositorio;
import com.aluracursos.literalura.servicios.BibliotecaService;
import com.aluracursos.literalura.servicios.ConsumoAPI;
import com.aluracursos.literalura.servicios.ConvierteDatos;
import com.aluracursos.literalura.servicios.LibroService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
@Component // Bean gestionado por Spring
public class Principal {
    private final Scanner input = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos convierteDatos = new ConvierteDatos();
    private List<Libro> libros;
    private final String url = "https://gutendex.com/books/?search=";
    private final BibliotecaRepositorio repositorio;
    private final BibliotecaService bibliotecaService;
    private final LibroService libroService;

    // Inyección de dependencias por constructor
    public Principal(BibliotecaRepositorio repositorio, BibliotecaService bibliotecaService, LibroService libroService) {
        this.repositorio = repositorio;
        this.bibliotecaService = bibliotecaService;
        this.libroService = libroService;
    }

    public void muestraElMenu(){
        var opcion = -1;
        while (opcion != 0){
            while (true){
                try {
                    /*System.out.println("Ingrese la opción que desea realizar\n" +
                            "1 - Buscar libro\n" +
                            "2 - Buscar autor\n" +
                            "3 - Mostrar libros guardados\n"+
                            "4 - Buscar libros por idioma\n"+
                            "5 - Buscar autores vivos en fecha dada\n"+
                            "6 - Revisar la cantidad de libros almacenados en determinado idioma\n" +
                            "0 - Salir");*/

                    System.out.println("""
                                        ╔════════════════════════════════════════════════════╗
                                        ║           Seleccione una opción del menú           ║
                                        ╠════════════════════════════════════════════════════╣
                                        ║ 1 - Buscar libro por título                        ║
                                        ║ 2 - Buscar autor por libro                         ║
                                        ║ 3 - Mostrar libros guardados                       ║
                                        ║ 4 - Buscar libros por idioma                       ║
                                        ║ 5 - Buscar autores vivos desde un año determinado  ║
                                        ║ 6 - Contar libros en un idioma específico          ║
                                        ║ 0 - Salir                                          ║
                                        ╚════════════════════════════════════════════════════╝
                                        """);

                    opcion = input.nextInt();
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Tú valor no es valido. Intenta nuevamente.");
                    input.nextLine();
                }
            }

            input.nextLine();
            switch (opcion){
                case 1:
                    buscarLibroDesdeWeb();
                    break;
                case 2:
                    buscarAutorPorLibro();
                    break;
                case 3:
                    mostrarLibrosGuardados();
                    break;
                case 4:
                    buscarLibroPorIdioma();
                    break;
                case 5:
                    buscarAutoresVivosEnAnio();
                    break;
                case 6:
                    mostrarConteoIdioma();
                    break;
                case 0:
                    System.out.println("Saliendo del programa...");
                    break;
                default:
                    System.out.println("Tu opción no es valida, intente nuevamente");
                    break;
            }
        }
    }

    // =================================================================
    // METODOS DE CONSULTA:

    private GutendexWrapper obtenerDatosLibros() {
        System.out.println("Ingrese el nombre del libro que desea buscar");
        String nombreDelLibro = input.nextLine().trim().replace(" ", "%20");
        String json = consumoAPI.obtenerDatos(url + nombreDelLibro);
        GutendexWrapper wrapper  = convierteDatos.obtenerDatos(json, GutendexWrapper.class);
        return wrapper;
    }

    // =================================================================

    private void buscarLibroDesdeWeb() { // vamos aquí
        GutendexWrapper datos = obtenerDatosLibros();
        if (datos == null || datos.libro() == null) {
            System.out.println("=".repeat(40) + "\n" + "🚨No se encontró ningún resultado🚨\n" + "=".repeat(40));
            return;
        }
        try{
            Libros dtoLibro = datos.libro();
            Libro libro = new Libro(dtoLibro);

            if (repositorio.existsById(libro.getId())) {
                System.out.println("=".repeat(40) + "\n" + "⚠️El libro ya estaba guardado⚠️\n" + "=".repeat(40));
                return;
            }

            dtoLibro.autores().forEach(dtoAutor -> {
                Autor autor = new Autor(dtoAutor);
                libro.addAutor(autor);
            });

            repositorio.save(libro);
            System.out.println("Libro y autores guardados correctamente.");
        }catch (DataIntegrityViolationException e){
            System.out.println("El nombre del libro ya se encuentra en la base de datos");
        }
    }

    // =================================================================

    private void buscarAutorPorLibro() {
        mostrarLibrosGuardados();
        System.out.println("Escriba parte del título:");
        String nombre = input.nextLine();

        var libroOpt = repositorio.findFirstByTituloContainingIgnoreCaseFetch(nombre);
        libroOpt.ifPresentOrElse(
                l -> l.getAutores()
                        .forEach(a -> System.out.println(
                                "=".repeat(40) + "\n" +
                                "El autor del libro " + "'" + l.getTitulo() + "'" + " es:\n" + "🔹" + a.getNombre() + "\n" +
                                        "=".repeat(40))),
                () -> System.out.println("=".repeat(40) + "\n" + "🚨No se encontró el libro🚨\n" + "=".repeat(40))
        );
    }

    // =================================================================

    private void mostrarLibrosGuardados() {
        libros = repositorio.findAll();
        libros.stream()
                .sorted(Comparator.comparing(Libro::getTitulo))
                .forEach(System.out::println);
    }

    // =================================================================

    private void buscarLibroPorIdioma() {
        System.out.print("Ingrese el idioma de los libros que desea buscar: \n\tes - español\n\ten - inglés\n\tfr - francés\n");
        String idioma = input.nextLine().trim();

        List<Libro> librosPorIdioma = repositorio.buscarPorIdiomaFetch(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("=".repeat(40) + "\n" + "🚨No se encontraron libros en ese idioma🚨\n" + "=".repeat(40));
            return;
        }

        librosPorIdioma.forEach(libro -> {
            String idiomas   = String.join(", ", libro.getIdiomas());
            int descargas    = libro.getCantidadDeDescargas();
            String titulo    = libro.getTitulo();

            System.out.printf("""
                                %s
                                Título del libro: %s
                                Número de descargas: %d
                                Idioma: %s
                                %s%n""",
                            "=".repeat(40), titulo, descargas, idiomas, "=".repeat(40));
        });
    }

    // =================================================================

    private void buscarAutoresVivosEnAnio() {
        System.out.println("Ingrese el año a partir del cual quiere buscar los autores");
        int anio = input.nextInt();
        input.nextLine();

        List<Autor> autores = bibliotecaService.autoresVivosEn(anio);

        if (autores.isEmpty()) {
            System.out.println("=".repeat(40) + "\n" + "🚨No se encontraron autores en ese año🚨\n" + "=".repeat(40));
            return;
        }

        autores.forEach(a -> {
            String rango = a.getAñoDeNacimiento() + " - " +
                    (a.getAñoDeMuerte() == null ? "vivo" : a.getAñoDeMuerte());

            String titulos = a.getLibros()
                    .stream()
                    .map(Libro::getTitulo)
                    .collect(Collectors.joining(", "));

            System.out.printf("""
                    %s
                    Nombre del autor: %s 
                    Año de nacimiento y de fallecimiento: %s 
                    Titulos de sus libros: %s
                    %s
                    """, "=".repeat(40), a.getNombre(), rango, titulos, "=".repeat(40));
        });
    }

    // =================================================================

    private void mostrarConteoIdioma() {
        String idioma = "";

        Map<String, String> idiomas = Map.of(
                "es", "español",
                "en", "inglés",
                "fr", "francés"
        );

        while (true) {
            System.out.print("Escribe el código del idioma:\n\tes - español\n\ten - inglés\n\tfr - francés\n");
            idioma = input.nextLine().trim().toLowerCase();

            if (idiomas.containsKey(idioma)) {
                Long total = libroService.totalEnIdioma(idioma);
                System.out.printf("""
                                    %s
                                    Se encontraron %d libro(s) en %s
                                    %s
                                   """, "=".repeat(40), total, idiomas.get(idioma), "=".repeat(40));
                break;
            } else {
                System.out.println("=".repeat(40) + "\n" + "⚠️ Lo siento, los únicos valores que puedes escoger son: es, en y fr ⚠️\n" + "=".repeat(40));
            }
        }
    }
}