package com.literatura.literatura.service;

import com.literatura.literatura.dto.DatosAutorDTO;
import com.literatura.literatura.model.Autor;
import com.literatura.literatura.model.Libro;
import com.literatura.literatura.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;


@Service
public class AutorService {
    @Autowired
    private AutorRepository repository;

    public List<DatosAutorDTO> ListarAutores() {
        List<Autor> autores = repository.findAllConLibros();

        return autores.stream()
                .map(autor -> new DatosAutorDTO(
                        autor.getId(),
                        autor.getNombre(),
                        autor.getFechaDeNacimiento(),
                        autor.getFechaDeMuerte(),
                        autor.getLibro().stream()
                                .map(Libro -> Libro.getTitulo())
                                .collect(Collectors.toList())
                ))
                .toList();
    }
    public List<Autor> listarAutoresVivosEn(int año) {
        return repository.findAll().stream()
                .filter(autor -> {
                    String nacimientoStr = autor.getFechaDeNacimiento();
                    String muerteStr = autor.getFechaDeMuerte();

                    // Validar que la fecha de nacimiento no sea null o vacía
                    if (nacimientoStr == null || nacimientoStr.isBlank()) {
                        return false;
                    }

                    int nacimiento = Integer.parseInt(nacimientoStr.substring(0, 4));

                    if (muerteStr == null || muerteStr.isBlank()) {
                        return año >= nacimiento; // aún vivo
                    } else {
                        int muerte = Integer.parseInt(muerteStr.substring(0, 4));
                        return año >= nacimiento && año <= muerte; // estuvo vivo ese año
                    }
                })
                .collect(Collectors.toList());
    }

}

