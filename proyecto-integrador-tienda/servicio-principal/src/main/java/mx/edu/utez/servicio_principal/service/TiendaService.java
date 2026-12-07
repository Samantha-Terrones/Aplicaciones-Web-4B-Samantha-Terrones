package mx.edu.utez.servicio_principal.service;

import jakarta.validation.Valid;
import mx.edu.utez.servicio_principal.dto.ProductRequest;
import mx.edu.utez.servicio_principal.dto.ProductoResponse;
import mx.edu.utez.servicio_principal.model.Categoria;
import mx.edu.utez.servicio_principal.model.Producto;
import mx.edu.utez.servicio_principal.repository.CategoriaRepository;
import mx.edu.utez.servicio_principal.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TiendaService {

    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;
    private final RestTemplate restTemplate;

    @Value("${app.aux.url}")
    private String auxUrl;

    public TiendaService(ProductoRepository productoRepo, CategoriaRepository categoriaRepo, RestTemplate restTemplate) {
        this.productoRepo = productoRepo;
        this.categoriaRepo = categoriaRepo;
        this.restTemplate = restTemplate;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepo.findAll();
    }

    public Categoria crearCategoria(Categoria categoria) {
        return categoriaRepo.save(categoria);
    }

    public Optional<Categoria> buscarCategoria(Long id) {
        return categoriaRepo.findById(id);
    }

    public List<ProductoResponse> listarProductos() {
        return productoRepo.findAll().stream().map(this::convertirADto).toList();
    }

    public Optional<ProductoResponse> buscarProducto(Long id) {
        return productoRepo.findById(id).map(this::convertirADto);
    }

    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        return productoRepo.findByCategoriaId(categoriaId).stream().map(this::convertirADto).toList();
    }

    public Optional<ProductoResponse> crearProducto( ProductRequest req) {
        Optional<Categoria> catOpt = categoriaRepo.findById(req.getCategoriaId());
        if (catOpt.isEmpty()) {
            return Optional.empty();
        }
        Producto p = new Producto();
        p.setNombre(req.getNombre());
        p.setPrecio(req.getPrecio());
        p.setCategoria(catOpt.get());
        Producto guardado = productoRepo.save(p);
        return Optional.of(convertirADto(guardado));
    }

    private ProductoResponse convertirADto(Producto p) {
        ProductoResponse dto = new ProductoResponse();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        dto.setPrecio(p.getPrecio());
        dto.setPrecioFinal(p.getPrecio());
        dto.setPorcentajeDescuento(0);

        String nombreCat = (p.getCategoria() != null) ? p.getCategoria().getNombre() : "General";
        dto.setCategoria(nombreCat);

        try {
            String url = auxUrl + "/api/descuento?precio=" + p.getPrecio() + "&categoria=" + nombreCat;
            Map<?, ?> respuesta = restTemplate.getForObject(url, Map.class);
            if (respuesta != null && respuesta.get("precioFinal") != null) {
                dto.setPrecioFinal(Double.valueOf(respuesta.get("precioFinal").toString()));
            }
            if (respuesta != null && respuesta.get("porcentaje") != null) {
                dto.setPorcentajeDescuento(Integer.valueOf(respuesta.get("porcentaje").toString()));
            }
        } catch (Exception e) {
            // Si el servicio auxiliar tarda o falla, respondemos con el precio base sin tronar
        }
        return dto;
    }
}