package com.literatura.literatura.dto;

import java.util.List;

public record DatosAutorDTO(
        Long id,
        String nombre,
        String fechaDeNacimiento,
        String fechaDeMuerte,
        List<String> Libro
) {}
