package com.milsabores.productos.controlador;

import com.milsabores.productos.dto.ProductoDTO;
import com.milsabores.productos.modelo.Producto;
import com.milsabores.productos.repositorio.ProductoRepositorio;
import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoControlador {

    private final ProductoRepositorio repo;

    public ProductoControlador(ProductoRepositorio repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Producto> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ProductoDTO dto, HttpServletRequest request) {

        Claims claims = (Claims) request.getAttribute("claims");

        if (claims == null || !(claims.get("roles") instanceof java.util.List) ||
                !((java.util.List<?>) claims.get("roles")).contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(Map.of("error", "Requiere rol ADMIN"));
        }

        Producto p = new Producto();
        p.setCodigo(dto.codigo);
        p.setNombre(dto.nombre);
        p.setDescripcion(dto.descripcion);
        p.setPrecio(dto.precio);
        p.setStock(dto.stock);
        p.setArchivoImagenId(dto.archivoImagenId);

        repo.save(p);

        return ResponseEntity.ok(p);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody ProductoDTO dto,
            HttpServletRequest request
    ) {

        Claims claims = (Claims) request.getAttribute("claims");

        if (claims == null || !(claims.get("roles") instanceof java.util.List) ||
                !((java.util.List<?>) claims.get("roles")).contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(Map.of("error", "Requiere rol ADMIN"));
        }

        return repo.findById(id)
                .map(existing -> {
                    existing.setCodigo(dto.codigo);
                    existing.setNombre(dto.nombre);
                    existing.setDescripcion(dto.descripcion);
                    existing.setPrecio(dto.precio);
                    existing.setStock(dto.stock);
                    existing.setArchivoImagenId(dto.archivoImagenId);

                    repo.save(existing);
                    return ResponseEntity.ok(existing);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @PathVariable Long id,
            HttpServletRequest request
    ) {

        Claims claims = (Claims) request.getAttribute("claims");

        if (claims == null || !(claims.get("roles") instanceof java.util.List) ||
                !((java.util.List<?>) claims.get("roles")).contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(Map.of("error", "Requiere rol ADMIN"));
        }

        if (!repo.existsById(id))
            return ResponseEntity.notFound().build();

        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
