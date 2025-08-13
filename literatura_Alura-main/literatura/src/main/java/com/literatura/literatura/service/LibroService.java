package com.literatura.literatura.service;

import com.literatura.literatura.dto.LibroDTO;
import com.literatura.literatura.dto.LibroIdiomaDTO;
import com.literatura.literatura.model.Autor;
import com.literatura.literatura.model.Libro;
import com.literatura.literatura.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibroService {

    @Autowired
    private LibroRepository repository;

    public List<LibroDTO> obtenerTodosLosLibros() {
        return repository.findAllConAutores() // <-- este es el cambio clave
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    //5 PUNTO JAN
    public List<LibroIdiomaDTO> listarPorIdioma(String idioma) {
        List<Libro> libros = repository.findByIdioma(idioma);
        return libros.stream()
                .map(libro -> new LibroIdiomaDTO(libro.getTitulo()))
                .collect(Collectors.toList());
    }

    public List<String> obtenerIdiomasDisponibles() {
        return repository.findAll().stream()
                .flatMap(libro -> libro.getIdiomas().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    private LibroDTO convertirADTO(Libro libro) {
        List<String> nombresAutores = libro.getAutor()
                .stream()
                .map(Autor::getNombre)
                .collect(Collectors.toList());

        return new LibroDTO(
                libro.getId(),
                libro.getTitulo(),
                nombresAutores,
                libro.getIdiomas(),
                libro.getNumeroDeDescargas()
        );
    }
}
