package cl.duoc.costostock.proveedores.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Oferta de excedente. Los campos replican OfertaEntity de la app, mas
 * proveedorRut para saber de quien es. Precios en pesos enteros;
 * finVigencia en milisegundos desde 1970, igual que en la app.
 */
@Entity
@Table(name = "ofertas", indexes = @Index(name = "idx_oferta_proveedor", columnList = "proveedorRut"))
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 9)
    private String proveedorRut;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Column(nullable = false)
    private int precioOriginal;

    @Column(nullable = false)
    private int precioOferta;

    @Column(nullable = false)
    private int stockActual;

    @Column(nullable = false)
    private long finVigencia;

    @Column(nullable = false, length = 120)
    private String comercio;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(nullable = false, length = 60)
    private String comuna;

    @Column(nullable = false)
    private double latitud;

    @Column(nullable = false)
    private double longitud;

    @Column(nullable = false)
    private double pesoKg;

    @Column(nullable = false, length = 500)
    private String imagenUrl;

    public Oferta() { }

    public Long getId() { return id; }
    public String getProveedorRut() { return proveedorRut; }
    public void setProveedorRut(String proveedorRut) { this.proveedorRut = proveedorRut; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getPrecioOriginal() { return precioOriginal; }
    public void setPrecioOriginal(int precioOriginal) { this.precioOriginal = precioOriginal; }
    public int getPrecioOferta() { return precioOferta; }
    public void setPrecioOferta(int precioOferta) { this.precioOferta = precioOferta; }
    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }
    public long getFinVigencia() { return finVigencia; }
    public void setFinVigencia(long finVigencia) { this.finVigencia = finVigencia; }
    public String getComercio() { return comercio; }
    public void setComercio(String comercio) { this.comercio = comercio; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }
    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }
    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
