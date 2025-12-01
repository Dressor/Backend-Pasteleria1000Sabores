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
import java.util.Optional;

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

    // Método para obtener por ID (estándar)
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ProductoDTO dto, HttpServletRequest request) {
        if (!esAdmin(request)) return accesoDenegado();

        Producto p = new Producto();
        actualizarEntidad(p, dto);
        repo.save(p);
        return ResponseEntity.ok(p);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody ProductoDTO dto, HttpServletRequest request) {
        if (!esAdmin(request)) return accesoDenegado();

        return repo.findById(id)
                .map(existing -> {
                    actualizarEntidad(existing, dto);
                    repo.save(existing);
                    return ResponseEntity.ok(existing);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id, HttpServletRequest request) {
        if (!esAdmin(request)) return accesoDenegado();

        if (!repo.existsById(id)) return ResponseEntity.notFound().build();

        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Métodos Privados Auxiliares ---

    private boolean esAdmin(HttpServletRequest request) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) return false;

        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof java.util.List<?>) {
            java.util.List<?> roles = (java.util.List<?>) rolesObj;
            return roles.contains("ROLE_ADMIN") || roles.contains("admin");
        }
        return false;
    }

    private ResponseEntity<?> accesoDenegado() {
        return ResponseEntity.status(403).body(Map.of("error", "Requiere rol ADMIN"));
    }

    // AQUÍ OCURRE LA MAGIA DE GUARDAR LA IMAGEN
    private void actualizarEntidad(Producto p, ProductoDTO dto) {
        p.setCodigo(dto.codigo);
        p.setNombre(dto.nombre);
        p.setDescripcion(dto.descripcion);
        p.setPrecio(dto.precio);
        p.setStock(dto.stock);
        p.setCategoria(dto.categoria);

        // Si el DTO trae una imagen nueva (texto base64), la actualizamos
        if (dto.imagenBase64 != null && !dto.imagenBase64.isEmpty()) {
            p.setImagenBase64(dto.imagenBase64);
        }
    }
}