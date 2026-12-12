package cl.fuma.tienda.dto;

import cl.fuma.tienda.model.Producto;

// Lo que el backend devuelve al frontend por cada producto (en formato JSON).
// Tiene los mismos nombres de campo que ya usa el frontend (por ejemplo idCategoria).
//
// Un "record" es una clase de solo datos: Java crea solo el constructor y los getters.
public record ProductoRespuesta(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        int precio,
        int descuentoPorcentaje,
        String idCategoria,
        String imagen,
        int stock,
        Integer stockCritico,
        boolean stockBajo) {

    // Convierte la entidad Producto (tabla) en la respuesta que se envía.
    public static ProductoRespuesta desde(Producto producto) {
        return new ProductoRespuesta(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getDescuentoPorcentaje(),
                producto.getCategoria().getId(),
                producto.getImagen(),
                producto.getStock(),
                producto.getStockCritico(),
                producto.isStockBajo());
    }
}
