package cl.fuma.tienda.service;

import cl.fuma.tienda.dto.SolicitudProducto;
import cl.fuma.tienda.exception.DatosInvalidosException;
import cl.fuma.tienda.exception.RecursoNoEncontradoException;
import cl.fuma.tienda.model.Categoria;
import cl.fuma.tienda.model.Producto;
import cl.fuma.tienda.repository.DetalleBoletaRepository;
import cl.fuma.tienda.repository.ProductoRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lógica de los productos: consultar el catálogo y administrarlo (crear, editar y eliminar).
// Las reglas de validación son las mismas de validarProducto() del frontend.
@Service
public class ProductoService {

    // Imagen que se usa cuando el producto no trae una (el sistema no carga imágenes).
    private static final String IMAGEN_POR_DEFECTO = "/img/placeholder.svg";

    private final ProductoRepository productoRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository,
                           DetalleBoletaRepository detalleBoletaRepository,
                           CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.detalleBoletaRepository = detalleBoletaRepository;
        this.categoriaService = categoriaService;
    }

    // ---------- Consultas ----------

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public List<Producto> listarPorCategoria(String idCategoria) {
        return productoRepository.findByCategoriaId(idCategoria);
    }

    // Ofertas = productos con algún descuento (mayor que 0 %).
    public List<Producto> listarOfertas() {
        return productoRepository.findByDescuentoPorcentajeGreaterThan(0);
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + id + "."));
    }

    // ---------- Administración (solo ADMIN, se controla en la Fase 4) ----------

    @Transactional
    public Producto crear(SolicitudProducto solicitud) {
        validar(solicitud, null);
        Producto producto = new Producto();
        copiarDatos(solicitud, producto);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, SolicitudProducto solicitud) {
        Producto producto = buscarPorId(id);
        validar(solicitud, id);
        copiarDatos(solicitud, producto);
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        // Si el producto ya se vendió, borrarlo dejaría boletas apuntando a algo que no existe.
        // Por eso se bloquea con un mensaje claro y se conserva el historial de ventas.
        if (detalleBoletaRepository.existsByProductoId(id)) {
            throw new DatosInvalidosException(
                    "No se puede eliminar el producto porque ya tiene ventas registradas.");
        }
        productoRepository.delete(producto);
    }

    // ---------- Métodos privados de apoyo ----------

    // Reglas del enunciado: código obligatorio (mínimo 3, sin repetir), nombre obligatorio (máximo 100),
    // descripción opcional (máximo 500), precio mayor o igual a 0 (0 = producto gratis), stock entero >= 0,
    // stock crítico opcional >= 0, descuento entre 0 y 100 y categoría existente.
    // Junta todos los errores en un mapa (campo -> mensaje) y los lanza juntos, igual que el frontend.
    private void validar(SolicitudProducto solicitud, Long idActual) {
        Map<String, String> errores = new HashMap<>();

        String codigo = solicitud.getCodigo() == null ? "" : solicitud.getCodigo().trim();
        if (codigo.length() < 3) {
            errores.put("codigo", "El código debe tener al menos 3 caracteres.");
        } else {
            productoRepository.findByCodigoIgnoreCase(codigo)
                    .filter(otro -> !otro.getId().equals(idActual))
                    .ifPresent(otro -> errores.put("codigo", "Ya existe un producto con ese código."));
        }
        if (solicitud.getNombre() == null || solicitud.getNombre().isBlank()) {
            errores.put("nombre", "Ingresa el nombre del producto.");
        } else if (solicitud.getNombre().trim().length() > 100) {
            errores.put("nombre", "El nombre puede tener como máximo 100 caracteres.");
        }
        if (solicitud.getDescripcion() != null && solicitud.getDescripcion().length() > 500) {
            errores.put("descripcion", "La descripción puede tener como máximo 500 caracteres.");
        }
        if (solicitud.getPrecio() < 0) {
            errores.put("precio", "El precio debe ser un número mayor o igual a 0.");
        }
        if (solicitud.getStock() == null || solicitud.getStock() < 0) {
            errores.put("stock", "El stock debe ser un número entero mayor o igual a 0.");
        }
        if (solicitud.getStockCritico() != null && solicitud.getStockCritico() < 0) {
            errores.put("stockCritico", "El stock crítico debe ser un número entero mayor o igual a 0.");
        }
        if (solicitud.getDescuentoPorcentaje() < 0 || solicitud.getDescuentoPorcentaje() > 100) {
            errores.put("descuentoPorcentaje", "El descuento debe ser un número entero entre 0 y 100.");
        }
        if (solicitud.getIdCategoria() == null || !categoriaService.existe(solicitud.getIdCategoria())) {
            errores.put("idCategoria", "Selecciona una categoría.");
        }

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }
    }

    // Pasa los datos de la solicitud al producto. Antes se llamó a validar(),
    // así que aquí la categoría ya se sabe que existe.
    private void copiarDatos(SolicitudProducto solicitud, Producto producto) {
        Categoria categoria = categoriaService.buscarPorId(solicitud.getIdCategoria());
        producto.setCodigo(solicitud.getCodigo().trim().toUpperCase());
        producto.setNombre(solicitud.getNombre().trim());
        producto.setDescripcion(solicitud.getDescripcion());
        producto.setPrecio(solicitud.getPrecio());
        producto.setDescuentoPorcentaje(solicitud.getDescuentoPorcentaje());
        producto.setImagen(solicitud.getImagen() == null || solicitud.getImagen().isBlank()
                ? IMAGEN_POR_DEFECTO
                : solicitud.getImagen());
        producto.setCategoria(categoria);
        producto.setStock(solicitud.getStock());
        producto.setStockCritico(solicitud.getStockCritico());
    }

    // ---------- Inventario ----------

    // Productos con stock crítico (para la alerta del panel de administración).
    public List<Producto> listarStockBajo() {
        return productoRepository.findAll().stream().filter(Producto::isStockBajo).toList();
    }

    // Descuenta unidades al vender. Si no alcanza, lanza un error y la compra no se realiza.
    public void descontarStock(Producto producto, int cantidad) {
        if (producto.getStock() < cantidad) {
            throw new DatosInvalidosException(java.util.Map.of("items",
                    "No hay stock suficiente de \"" + producto.getNombre() + "\" (quedan " + producto.getStock() + ")."));
        }
        producto.setStock(producto.getStock() - cantidad);
    }
}
