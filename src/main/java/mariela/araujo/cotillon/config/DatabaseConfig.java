package mariela.araujo.cotillon.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {

    private static DatabaseConfig instance;
    private Connection localConnection;

    // Pon aquí tus datos de Neon
    // Configuraciones de Neon (Nube)
    private final String cloudUrl = "jdbc:postgresql://TU_HOST_DE_NEON.tech/neondb?sslmode=require";
    private final String cloudUser = "TU_USUARIO_NEON";
    private final String cloudPassword = "TU_PASSWORD_NEON";

    private DatabaseConfig() {
        initializeLocalDatabase();
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    // --- CONEXIÓN 1: LOCAL (Siempre disponible) ---
    public Connection getLocalConnection() {
        try {
            if (localConnection == null || localConnection.isClosed()) {
                // Esto creará un archivo 'inventario.db' en la carpeta de la app
                localConnection = DriverManager.getConnection("jdbc:sqlite:inventario.db");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar a SQLite Local: " + e.getMessage());
        }
        return localConnection;
    }

    // --- CONEXIÓN 2: NUBE (Solo cuando hay internet y ella aprieta el botón) ---
    public Connection getCloudConnection() throws SQLException {
        return DriverManager.getConnection(cloudUrl, cloudUser, cloudPassword);
    }

    // Inicializa la tabla en el archivo local de la compu
    private void initializeLocalDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS productos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    codigo VARCHAR(50) UNIQUE NOT NULL,
                    nombre VARCHAR(255) NOT NULL,
                    categoria VARCHAR(100),
                    color VARCHAR(50),
                    cantidad_stock INTEGER NOT NULL DEFAULT 0,
                    precio_unidad NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
                    precio_paquete NUMERIC(10, 2) NOT NULL DEFAULT 0.00
                );
                """;
        try (Statement stmt = getLocalConnection().createStatement()) {
            stmt.execute(sql);
            System.out.println("Base de datos local (SQLite) lista.");
        } catch (SQLException e) {
            System.err.println("Error inicializando base local: " + e.getMessage());
        }
    }
}