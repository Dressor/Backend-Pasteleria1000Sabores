package com.milsabores.productos.repositorio;

import com.milsabores.productos.modelo.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArchivoRepositorio extends JpaRepository<Archivo, Long> { }
