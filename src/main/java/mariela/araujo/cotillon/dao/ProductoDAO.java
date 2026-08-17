package mariela.araujo.cotillon.dao;

import mariela.araujo.cotillon.config.DatabaseConfig;
import mariela.araujo.cotillon.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> buscarProductos(String criterio) {
        List<Producto> resultados = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE codigo = ? OR nombre LIKE ? OR categoria LIKE ?";

        Connection conn = DatabaseConfig.getInstance().getLocalConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, criterio);
            pstmt.setString(2, "%" + criterio + "%");
            pstmt.setString(3, "%" + criterio + "%");

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                resultados.add(new Producto(
                        rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("categoria"), rs.getString("color"),
                        rs.getInt("cantidad_stock"), rs.getDouble("precio_unidad"), rs.getDouble("precio_paquete")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error local: " + e.getMessage());
        }
        return resultados;
    }

    // Verifica si un código de barras ya existe en la base de datos
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM productos WHERE codigo = ?";
        Connection conn = DatabaseConfig.getInstance().getLocalConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, codigo);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar código: " + e.getMessage());
        }
        return false;
    }

    public void insertarProducto(Producto p) {
        String sql = "INSERT INTO productos (codigo, nombre, categoria, color, cantidad_stock, precio_unidad, precio_paquete) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getLocalConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setearParametros(pstmt, p);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error insertar local: " + e.getMessage());
        }
    }

    public void actualizarProducto(Producto p) {
        String sql = "UPDATE productos SET nombre = ?, categoria = ?, color = ?, cantidad_stock = ?, precio_unidad = ?, precio_paquete = ? WHERE codigo = ?";
        Connection conn = DatabaseConfig.getInstance().getLocalConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setearParametros(pstmt, p);
            pstmt.setString(7, p.getCodigo());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error actualizar local: " + e.getMessage());
        }
    }

    public void eliminarProducto(String codigo) {
        String sql = "DELETE FROM productos WHERE codigo = ?";
        Connection conn = DatabaseConfig.getInstance().getLocalConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, codigo);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error eliminar local: " + e.getMessage());
        }
    }

    private void setearParametros(PreparedStatement pstmt, Producto p) throws SQLException {
        pstmt.setString(1, p.getCodigo());
        pstmt.setString(2, p.getNombre());
        pstmt.setString(3, p.getCategoria());
        pstmt.setString(4, p.getColor());
        pstmt.setInt(5, p.getCantidadStock());
        pstmt.setDouble(6, p.getPrecioUnidad());
        pstmt.setDouble(7, p.getPrecioPaquete());
    }

    // ==========================================
    // RESPALDO HACIA LA NUBE (SUBIR)
    // ==========================================
    public boolean respaldarEnNube() throws SQLException {
        List<Producto> locales = buscarProductos("");
        Connection nubeConn = DatabaseConfig.getInstance().getCloudConnection();
        try {
            nubeConn.setAutoCommit(false);
            try (Statement stmt = nubeConn.createStatement()) {
                stmt.executeUpdate("DELETE FROM productos");
            }
            String sqlInsert = "INSERT INTO productos (codigo, nombre, categoria, color, cantidad_stock, precio_unidad, precio_paquete) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = nubeConn.prepareStatement(sqlInsert)) {
                for (Producto p : locales) {
                    setearParametros(pstmt, p);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
            nubeConn.commit();
            return true;
        } catch (SQLException e) {
            nubeConn.rollback();
            throw e;
        } finally {
            nubeConn.close();
        }
    }

    // ==========================================
    // RESTAURACIÓN DESDE LA NUBE (BAJAR)
    // ==========================================
    public boolean restaurarDesdeNube() throws SQLException {
        List<Producto> productosNube = new ArrayList<>();

        // 1. Conectamos a la nube y descargamos todo
        try (Connection nubeConn = DatabaseConfig.getInstance().getCloudConnection();
             PreparedStatement pstmtNube = nubeConn.prepareStatement("SELECT * FROM productos");
             ResultSet rs = pstmtNube.executeQuery()) {

            while (rs.next()) {
                productosNube.add(new Producto(
                        rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("categoria"), rs.getString("color"),
                        rs.getInt("cantidad_stock"), rs.getDouble("precio_unidad"), rs.getDouble("precio_paquete")
                ));
            }
        }

        // 2. Conectamos a lo local, borramos todo e insertamos la copia fresca de la nube
        Connection localConn = DatabaseConfig.getInstance().getLocalConnection();
        try {
            localConn.setAutoCommit(false); // Transacción segura local

            try (Statement stmt = localConn.createStatement()) {
                stmt.executeUpdate("DELETE FROM productos");
            }

            String sqlInsertLocal = "INSERT INTO productos (codigo, nombre, categoria, color, cantidad_stock, precio_unidad, precio_paquete) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmtLocal = localConn.prepareStatement(sqlInsertLocal)) {
                for (Producto p : productosNube) {
                    setearParametros(pstmtLocal, p);
                    pstmtLocal.addBatch();
                }
                pstmtLocal.executeBatch();
            }
            localConn.commit();
            return true;
        } catch (SQLException e) {
            localConn.rollback();
            throw e;
        } finally {
            localConn.setAutoCommit(true);
        }
    }
}