package cl.fuma.tienda.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Tabla PRODUCTO. Cada producto pertenece a una categoría (relación muchos a uno).
@Entity
@Table(name = "producto")
public class Producto {

    // El id lo genera la base de datos (autoincremental).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código interno del producto (por ejemplo PLR-001). Mínimo 3 caracteres y no se repite.
    @Column(unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    // Precio original en pesos chilenos, sin decimales.
    @Column(nullable = false)
    private int precio;

    // 0 significa que el producto no está en oferta.
    @Column(nullable = false)
    private int descuentoPorcentaje;

    // Unidades disponibles. Cada compra las descuenta.
    @Column(nullable = false)
    private int stock;

    // Opcional: cuando el stock llega a este número o menos, el panel muestra una alerta.
    private Integer stockCritico;

    // Ruta de la imagen. El archivo vive en la carpeta public/img del frontend.
    @Column(length = 200)
    private String imagen;

    // Muchos productos -> una categoría. En la tabla se guarda la columna id_categoria.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    public Producto() {
    }

    public Producto(String nombre, String descripcion, int precio, int descuentoPorcentaje,
                    String imagen, Categoria categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.descuentoPorcentaje = descuentoPorcentaje;
        this.imagen = imagen;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public int getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(int descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Integer getStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(Integer stockCritico) {
        this.stockCritico = stockCritico;
    }

    // true si el producto tiene stock crítico definido y ya llegó a ese número o menos.
    public boolean isStockBajo() {
        return stockCritico != null && stock <= stockCritico;
    }
}
