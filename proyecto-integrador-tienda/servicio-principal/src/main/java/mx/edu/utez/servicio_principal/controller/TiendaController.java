package mx.edu.utez.servicio_principal.controller;

import jakarta.validation.Valid;
import mx.edu.utez.servicio_principal.dto.ProductRequest;
import mx.edu.utez.servicio_principal.dto.ProductoResponse;
import mx.edu.utez.servicio_principal.model.Categoria;
import mx.edu.utez.servicio_principal.service.TiendaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TiendaController {

    private final TiendaService service;

    public TiendaController(TiendaService service) {
        this.service = service;
    }

    // --- CATEGORIAS ---
    @GetMapping("/categorias")
    public ResponseEntity<List<Categoria>> listarCategorias() {
        return ResponseEntity.ok(service.listarCategorias());
    }

    @PostMapping("/categorias")
    public ResponseEntity<Categoria> crearCategoria(@Valid @RequestBody Categoria categoria) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCategoria(categoria));
    }

    @GetMapping("/categorias/{id}/productos")
    public ResponseEntity<List<ProductoResponse>> productosPorCategoria(@PathVariable Long id) {
        if (service.buscarCategoria(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(service.listarPorCategoria(id));
    }

    // --- PRODUCTOS ---
    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponse>> listarProductos() {
        return ResponseEntity.ok(service.listarProductos());
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoResponse> buscarProducto(@PathVariable Long id) {
        return service.buscarProducto(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/productos")
    public ResponseEntity<ProductoResponse> crearProducto(@Valid @RequestBody ProductRequest req) {
        return service.crearProducto(req)
                .map(creado -> ResponseEntity.status(HttpStatus.CREATED).body(creado))
                .orElse(ResponseEntity.badRequest().build());
    }
}
