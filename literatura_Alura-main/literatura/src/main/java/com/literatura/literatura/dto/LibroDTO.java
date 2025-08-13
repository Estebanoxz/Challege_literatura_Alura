package com.literatura.literatura.dto;

import com.literatura.literatura.model.Autor;

import java.util.List;

public record LibroDTO(
        Long id,
        String titulo,
        List<String> autor,
        List<String> idiomas,
        Double numeroDeDescargas

) {
}