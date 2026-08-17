package mariela.araujo.cotillon.model;

public class Producto {
    private int id;
    private String codigo;
    private String nombre;
    private String categoria;
    private String color;
    private int cantidadStock;
    private double precioUnidad;  // Nuevo campo 1
    private double precioPaquete; // Nuevo campo 2

    public Producto() {}

    // Constructor actualizado
    public Producto(int id, String codigo, String nombre, String categoria, String color, int cantidadStock, double precioUnidad, double precioPaquete) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.color = color;
        this.cantidadStock = cantidadStock;
        this.precioUnidad = precioUnidad;
        this.precioPaquete = precioPaquete;
    }

    // --- Getters y Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public int getCantidadStock() { return cantidadStock; }
    public void setCantidadStock(int cantidadStock) { this.cantidadStock = cantidadStock; }

    public double getPrecioUnidad() { return precioUnidad; }
    public void setPrecioUnidad(double precioUnidad) { this.precioUnidad = precioUnidad; }

    public double getPrecioPaquete() { return precioPaquete; }
    public void setPrecioPaquete(double precioPaquete) { this.precioPaquete = precioPaquete; }
}