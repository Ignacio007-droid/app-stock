package mariela.araujo.cotillon;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import mariela.araujo.cotillon.config.DatabaseConfig;
import mariela.araujo.cotillon.dao.ProductoDAO;
import mariela.araujo.cotillon.model.Producto;

import java.io.InputStream;
import java.util.List;

public class HelloApplication extends Application {

    private ProductoDAO productoDAO = new ProductoDAO();
    private TableView<Producto> tablaProductos = new TableView<>();

    private TextField txtCodigo = new TextField();
    private TextField txtNombre = new TextField();
    private TextField txtCategoria = new TextField();
    private TextField txtColor = new TextField(); // Mantenemos el nombre de la variable para no romper la lógica
    private TextField txtStock = new TextField();
    private TextField txtPrecioUnidad = new TextField();
    private TextField txtPrecioPaquete = new TextField();

    @Override
    public void start(Stage stage) {
        DatabaseConfig.getInstance().getLocalConnection();

        // ==========================================
        // --- BRANDING GATURNIA (ÍCONO DE VENTANA) ---
        // ==========================================
        try {
            InputStream iconStream = getClass().getResourceAsStream("/logo.png");
            if (iconStream != null) {
                stage.getIcons().add(new Image(iconStream));
            }
        } catch (Exception e) {
            System.out.println("Logo no encontrado para el icono.");
        }

        // ==========================================
        // 1. PANEL IZQUIERDO: FORMULARIO CRUD
        // ==========================================
        GridPane formulario = new GridPane();
        formulario.setVgap(12);
        formulario.setHgap(10);
        formulario.setPadding(new Insets(10));

        formulario.add(new Label("Código:"), 0, 0);
        formulario.add(txtCodigo, 1, 0);
        formulario.add(new Label("Nombre/Marca:"), 0, 1);
        formulario.add(txtNombre, 1, 1);
        formulario.add(new Label("Categoría:"), 0, 2);
        formulario.add(txtCategoria, 1, 2);
        // --- CAMBIO VISUAL: De "Color" a "Tamaño" ---
        formulario.add(new Label("Tamaño/Variante:"), 0, 3);
        formulario.add(txtColor, 1, 3);
        formulario.add(new Label("Cantidad Stock:"), 0, 4);
        formulario.add(txtStock, 1, 4);
        formulario.add(new Label("Precio x Unidad ($):"), 0, 5);
        formulario.add(txtPrecioUnidad, 1, 5);
        formulario.add(new Label("Precio x Paquete ($):"), 0, 6);
        formulario.add(txtPrecioPaquete, 1, 6);

        // Botones Locales
        Button btnGuardar = new Button("Guardar Nuevo");
        btnGuardar.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnActualizar = new Button("Actualizar");
        btnActualizar.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");

        // Botones Nube
        Button btnRespaldar = new Button("☁ Subir a Nube");
        btnRespaldar.setStyle("-fx-background-color: #673AB7; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnRestaurar = new Button("⬇ Bajar de Nube");
        btnRestaurar.setStyle("-fx-background-color: #009688; -fx-text-fill: white; -fx-font-weight: bold;");

        HBox cajaBotonesCrud = new HBox(10, btnGuardar, btnActualizar, btnEliminar);
        HBox cajaBotonesNube = new HBox(10, btnRespaldar, btnRestaurar);

        formulario.add(cajaBotonesCrud, 0, 7, 2, 1);
        formulario.add(cajaBotonesNube, 0, 8, 2, 1);

        // ==========================================
        // --- BRANDING GATURNIA (IMAGEN Y TEXTO) ---
        // ==========================================
        VBox brandingBox = new VBox(5);
        brandingBox.setPadding(new Insets(20, 0, 0, 0));

        try {
            InputStream logoStream = getClass().getResourceAsStream("/logo.png");
            if (logoStream != null) {
                ImageView imgLogo = new ImageView(new Image(logoStream));
                imgLogo.setFitWidth(120);
                imgLogo.setPreserveRatio(true);
                brandingBox.getChildren().add(imgLogo);
            }
        } catch (Exception e) {
            // Ignoramos si no hay logo
        }

        Label lblFirma = new Label("✨ Desarrollado por Team Gaturnia");
        lblFirma.setStyle("-fx-text-fill: gray; -fx-font-size: 12px; -fx-font-weight: bold; -fx-font-style: italic;");
        brandingBox.getChildren().add(lblFirma);

        // Agregamos todo al panel izquierdo
        VBox panelIzquierdo = new VBox(15, new Label("📋 GESTIÓN DE PRODUCTOS"), formulario, brandingBox);
        panelIzquierdo.setPadding(new Insets(10));
        panelIzquierdo.setPrefWidth(430);
        panelIzquierdo.setMinWidth(430);
        panelIzquierdo.setStyle("-fx-border-color: #cccccc; -fx-border-width: 0 1 0 0;");

        // ==========================================
        // 2. PANEL DERECHO: BÚSQUEDA Y TABLA
        // ==========================================
        TextField campoBusqueda = new TextField();
        campoBusqueda.setPromptText("Buscar por código, nombre o categoría...");
        HBox.setHgrow(campoBusqueda, Priority.ALWAYS);

        Button botonBuscar = new Button("Buscar");
        botonBuscar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

        HBox cajaBusqueda = new HBox(10, campoBusqueda, botonBuscar);

        TableColumn<Producto, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        // --- CAMBIO VISUAL: De "Color" a "Tamaño" en la columna de la tabla ---
        TableColumn<Producto, String> colColor = new TableColumn<>("Tamaño");
        colColor.setCellValueFactory(new PropertyValueFactory<>("color")); // Sigue leyendo de la variable 'color' internamente

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("cantidadStock"));
        TableColumn<Producto, Double> colPrecioU = new TableColumn<>("Pr. Unidad");
        colPrecioU.setCellValueFactory(new PropertyValueFactory<>("precioUnidad"));
        TableColumn<Producto, Double> colPrecioP = new TableColumn<>("Pr. Paquete");
        colPrecioP.setCellValueFactory(new PropertyValueFactory<>("precioPaquete"));

        tablaProductos.getColumns().addAll(colCodigo, colNombre, colCategoria, colColor, colStock, colPrecioU, colPrecioP);
        tablaProductos.setPlaceholder(new Label("No hay productos para mostrar."));

        VBox.setVgrow(tablaProductos, Priority.ALWAYS);
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox panelDerecho = new VBox(15, cajaBusqueda, tablaProductos);
        panelDerecho.setPadding(new Insets(10));
        HBox.setHgrow(panelDerecho, Priority.ALWAYS);

        // ==========================================
        // 3. EVENTOS Y NAVEGACIÓN ÁGIL
        // ==========================================
        botonBuscar.setOnAction(e -> realizarBusqueda(campoBusqueda.getText()));
        campoBusqueda.setOnAction(e -> realizarBusqueda(campoBusqueda.getText()));

        btnGuardar.setOnAction(e -> guardarProducto());
        btnActualizar.setOnAction(e -> actualizarProducto());
        btnEliminar.setOnAction(e -> eliminarProducto());

        btnRespaldar.setOnAction(e -> realizarRespaldo());
        btnRestaurar.setOnAction(e -> realizarRestauracion());

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, viejo, seleccionado) -> {
            if (seleccionado != null) {
                cargarProductoEnFormulario(seleccionado);
            }
        });

        // Navegación con Enter
        txtCodigo.setOnAction(e -> txtNombre.requestFocus());
        txtNombre.setOnAction(e -> txtCategoria.requestFocus());
        txtCategoria.setOnAction(e -> txtColor.requestFocus());
        txtColor.setOnAction(e -> txtStock.requestFocus());
        txtStock.setOnAction(e -> txtPrecioUnidad.requestFocus());
        txtPrecioUnidad.setOnAction(e -> txtPrecioPaquete.requestFocus());
        txtPrecioPaquete.setOnAction(e -> guardarProducto());

        // ==========================================
        // 4. CONTENEDOR PRINCIPAL Y VENTANA
        // ==========================================
        HBox contenedorPrincipal = new HBox(20, panelIzquierdo, panelDerecho);
        contenedorPrincipal.setPadding(new Insets(20));
        contenedorPrincipal.setStyle("-fx-font-size: 14px;");

        Scene escena = new Scene(contenedorPrincipal, 1250, 700);
        stage.setTitle("Control de Stock - Cotillón (Modo Local + Nube)");
        stage.setScene(escena);
        stage.setMaximized(true);
        stage.show();

        txtCodigo.requestFocus();
        realizarBusqueda("");
    }

    // --- MÉTODOS DE LÓGICA ---

    private void realizarBusqueda(String criterio) {
        List<Producto> resultados = productoDAO.buscarProductos(criterio.trim());
        tablaProductos.setItems(FXCollections.observableArrayList(resultados));
    }

    private void guardarProducto() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarAlerta("Campo Requerido", "Por favor, ingrese un código de barras.");
            txtCodigo.requestFocus();
            return;
        }

        if (productoDAO.existeCodigo(codigo)) {
            mostrarAlerta("Código Duplicado", "Ha colocado un código ya existente.");
            txtCodigo.requestFocus();
            txtCodigo.selectAll();
            return;
        }

        try {
            Producto p = new Producto(
                    0, codigo, txtNombre.getText(), txtCategoria.getText(),
                    txtColor.getText(), Integer.parseInt(txtStock.getText()),
                    Double.parseDouble(txtPrecioUnidad.getText()), Double.parseDouble(txtPrecioPaquete.getText())
            );
            productoDAO.insertarProducto(p);
            realizarBusqueda("");
            limpiarFormulario();
            txtCodigo.requestFocus();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de Formato", "Revise que el Stock y ambos Precios sean números válidos.");
        }
    }

    private void actualizarProducto() {
        try {
            Producto p = new Producto(
                    0, txtCodigo.getText(), txtNombre.getText(), txtCategoria.getText(),
                    txtColor.getText(), Integer.parseInt(txtStock.getText()),
                    Double.parseDouble(txtPrecioUnidad.getText()), Double.parseDouble(txtPrecioPaquete.getText())
            );
            productoDAO.actualizarProducto(p);
            realizarBusqueda("");
            limpiarFormulario();
            txtCodigo.requestFocus();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Revise que el Stock y ambos Precios sean números válidos.");
        }
    }

    private void eliminarProducto() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.trim().isEmpty()) {
            mostrarAlerta("Error", "Debe seleccionar un producto de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está segura de que desea eliminar el producto con el código: " + codigo + "?");

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                productoDAO.eliminarProducto(codigo);
                realizarBusqueda("");
                limpiarFormulario();
            }
        });
    }

    private void realizarRespaldo() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Sincronizando");
        info.setHeaderText("Subiendo a la Nube...");
        info.setContentText("Por favor, espere. No cierre la aplicación.");
        info.show();

        try {
            productoDAO.respaldarEnNube();
            info.close();
            Alert exito = new Alert(Alert.AlertType.INFORMATION);
            exito.setTitle("Éxito");
            exito.setHeaderText(null);
            exito.setContentText("¡Copia de seguridad subida a Neon correctamente!");
            exito.showAndWait();
        } catch (Exception ex) {
            info.close();
            mostrarAlerta("Error de Conexión", "No se pudo conectar a la nube. Verifique su conexión a Internet.\nError: " + ex.getMessage());
        }
    }

    private void realizarRestauracion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Restaurar desde Nube");
        confirmacion.setHeaderText("¡Atención! Esto sobreescribirá todos los datos locales.");
        confirmacion.setContentText("¿Está segura de que desea descargar la copia de seguridad de la nube? Los productos que haya cargado hoy y no haya subido se perderán.");

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Restaurando");
                info.setHeaderText("Descargando desde la Nube...");
                info.setContentText("Por favor, espere. No cierre la aplicación.");
                info.show();

                try {
                    productoDAO.restaurarDesdeNube();
                    info.close();

                    realizarBusqueda("");
                    limpiarFormulario();

                    Alert exito = new Alert(Alert.AlertType.INFORMATION);
                    exito.setTitle("Éxito");
                    exito.setHeaderText(null);
                    exito.setContentText("¡Datos restaurados correctamente desde la nube!");
                    exito.showAndWait();
                } catch (Exception ex) {
                    info.close();
                    mostrarAlerta("Error de Conexión", "No se pudo conectar a la nube. Verifique su conexión a Internet.\nError: " + ex.getMessage());
                }
            }
        });
    }

    private void cargarProductoEnFormulario(Producto p) {
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtCategoria.setText(p.getCategoria());
        txtColor.setText(p.getColor()); // Seguimos usando el getter del color, pero se plasma en el campo que ahora dice "Tamaño"
        txtStock.setText(String.valueOf(p.getCantidadStock()));
        txtPrecioUnidad.setText(String.valueOf(p.getPrecioUnidad()));
        txtPrecioPaquete.setText(String.valueOf(p.getPrecioPaquete()));
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtNombre.clear();
        txtCategoria.clear();
        txtColor.clear();
        txtStock.clear();
        txtPrecioUnidad.clear();
        txtPrecioPaquete.clear();
        tablaProductos.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}