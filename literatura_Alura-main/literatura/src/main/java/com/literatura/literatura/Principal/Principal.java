package com.literatura.literatura.Principal;


import com.literatura.literatura.dto.LibroIdiomaDTO;
import com.literatura.literatura.model.Autor;
import com.literatura.literatura.model.Datos;
import com.literatura.literatura.model.DatosLibros;
import com.literatura.literatura.model.Libro;
import com.literatura.literatura.repository.AutorRepository;
import com.literatura.literatura.repository.LibroRepository;
import com.literatura.literatura.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Optional;
import java.util.Scanner;
@Component
public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private Scanner teclado = new Scanner(System.in);
    @Autowired
    private LibroRepository repositorio;
    @Autowired
    private AutorRepository Repository;
    @Autowired
    private AutorService autorService;

    public void muestraElMenu() {

        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    1 - Buscar libro por título..
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    """;
            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    buscarLibroTitulo();

                    break;
                case 2:
                    listarLibrosRegistrados();

                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivosEnDeterminadoAño();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;
                default:
                    System.out.println("Opción inválida");

            }
        }

    }


    private Optional<Libro> buscarLibroTitulo() {

        System.out.println("Agregar el libro a buscar por titulo");

        var json = consumoAPI.obtenerDatos(URL_BASE);
        var datos = conversor.obtenerDatos(json, Datos.class);
        var tituloLibro = teclado.nextLine();
        json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

        Optional<DatosLibros> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();

        if (libroBuscado.isPresent()) {
            Libro libro = new Libro(libroBuscado.get());
            repositorio.save(libro);
            System.out.println("\nLibro encontrado y guardado exitosamente:");
            System.out.println("   Título: " + libro.getTitulo());
            System.out.println("   Idiomas: " + libro.getIdiomas());
            System.out.println("   Descargas: " + libro.getNumeroDeDescargas());
            return Optional.of(libro);

        } else {
            System.out.println("\nLibro no encontrado.");
            return Optional.empty();
        }


    }

    @Autowired
    private LibroService libroService;

    public void listarLibrosRegistrados() {
        List<Libro> libros = repositorio.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            System.out.println("\nLista de Libros Registrados");
            System.out.println("==================================================");

            for (Libro libro : libros) {
                String autores = libro.getAutor().stream()
                        .map(Autor::getNombre)
                        .reduce((a1, a2) -> a1 + ", " + a2)
                        .orElse("Sin autor");

                String idiomas = String.join(", ", libro.getIdiomas());

                System.out.println("Título: " + libro.getTitulo());
                System.out.println("Autor(es): " + autores);
                System.out.println("Idiomas: " + (idiomas.isEmpty() ? "No especificado" : idiomas));
                System.out.println("Descargas: " + libro.getNumeroDeDescargas());
                System.out.println("--------------------------------------------------");
            }
        }
    }


    private void listarAutoresRegistrados() {
        List<Autor> autores = Repository.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            System.out.println("Autores registrados:");
            System.out.println("==================================================");
            for (Autor autor : autores) {
                System.out.println("- " + autor);
                System.out.println("==================================================");
            }
        }
    }

    private void listarLibrosPorIdioma() {
        List<String> idiomasDisponibles = libroService.obtenerIdiomasDisponibles();

        if (idiomasDisponibles.isEmpty()) {
            System.out.println("\n No hay idiomas registrados en los libros.");
            return;
        }

        System.out.println("\n Idiomas disponibles:");
        for (int i = 0; i < idiomasDisponibles.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + idiomasDisponibles.get(i));
        }

        System.out.print("\n Seleccione el número del idioma: ");
        String entrada = teclado.nextLine();

        int opcion;
        try {
            opcion = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            System.out.println("\nEntrada inválida. Debe ingresar un número.");
            return;
        }

        if (opcion < 1 || opcion > idiomasDisponibles.size()) {
            System.out.println("\n Opción inválida.");
            return;
        }

        String idiomaSeleccionado = idiomasDisponibles.get(opcion - 1);
        List<LibroIdiomaDTO> libros = libroService.listarPorIdioma(idiomaSeleccionado);

        if (libros.isEmpty()) {
            System.out.println("\nNo se encontraron libros en el idioma '" + idiomaSeleccionado + "'.");
        } else {
            System.out.println("\nLibros en idioma '" + idiomaSeleccionado + "':");
            System.out.println("=======================================");
            libros.forEach(libro -> System.out.println(libro.titulo()));
            System.out.println("=======================================");
        }
    }


    private void listarAutoresVivosEnDeterminadoAño() {
        System.out.print("\nIngrese el año para consultar autores vivos: ");
        int anio;

        try {
            anio = Integer.parseInt(teclado.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Debe ingresar un año numérico.");
            return;
        }

        List<Autor> autoresVivos = autorService.listarAutoresVivosEn(anio);

        if (autoresVivos.isEmpty()) {
            System.out.println("\nNo se encontraron autores vivos en el año " + anio + ".");
        } else {
            System.out.println("\nAutores vivos en el año " + anio + ":");
            System.out.println("=======================================");
            autoresVivos.forEach(autor -> System.out.println("👤 " + autor.getNombre()));
            System.out.println("=======================================");
        }
    }
}





