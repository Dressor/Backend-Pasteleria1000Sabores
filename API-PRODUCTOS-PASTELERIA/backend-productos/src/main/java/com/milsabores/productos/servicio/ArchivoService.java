package com.milsabores.productos.servicio;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class ArchivoService {

    private final Path raiz = Paths.get("uploads");

    public ArchivoService() {
        try {
            Files.createDirectories(raiz);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear la carpeta uploads");
        }
    }

    public Long guardar(MultipartFile archivo) {
        try {
            Long id = System.currentTimeMillis();

            // obtener extensión real
            String extension = archivo.getOriginalFilename()
                    .substring(archivo.getOriginalFilename().lastIndexOf("."));

            Path destino = raiz.resolve(id + extension);

            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            return id;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error guardando archivo");
        }
    }

    public Resource cargar(Long id) {
        try {
            // Buscar cualquier archivo que empiece con el id
            var files = Files.list(raiz)
                    .filter(path -> path.getFileName().toString().startsWith(id.toString()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Archivo no encontrado"));

            Resource recurso = new UrlResource(files.toUri());

            return recurso;

        } catch (Exception e) {
            throw new RuntimeException("Error cargando archivo");
        }
    }
}
