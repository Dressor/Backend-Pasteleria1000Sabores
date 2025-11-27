package com.milsabores.archivos.repositorio;

import com.milsabores.archivos.model.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArchivoRepositorio extends JpaRepository<Archivo, Long> { }
