package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.dao.ClienteDAOImpl;
import cl.duoc.tecnofix.dao.OrdenReparacionDAOImpl;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.OrdenReparacion;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.repository.OrdenReparacionRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final OrdenReparacionRepository repository =
            new OrdenReparacionRepository(new OrdenReparacionDAOImpl(), new ClienteDAOImpl());

    private final List<OrdenReparacion> todasLasOrdenes = new ArrayList<>();
    private final ObservableList<OrdenReparacion> ordenesVisibles = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<OrdenReparacion> tablaOrdenes;
    @FXML private TableColumn<OrdenReparacion, Integer> colId;
    @FXML private TableColumn<OrdenReparacion, String> colCodigo;
    @FXML private TableColumn<OrdenReparacion, String> colTipo;
    @FXML private TableColumn<OrdenReparacion, String> colCliente;
    @FXML private TableColumn<OrdenReparacion, String> colFalla;
    @FXML private TableColumn<OrdenReparacion, String> colEstado;
    @FXML private TableColumn<OrdenReparacion, String> colUrgente;
    @FXML private TableColumn<OrdenReparacion, String> colCostoTotal;

    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblSumaTotal;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", Smartphone.TIPO, Notebook.TIPO));
        cbFiltroTipo.setValue("Todos");

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoEquipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colFalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFallaReportada()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colUrgente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isUrgente() ? "Sí" : "No"));
        colCostoTotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMoneda(c.getValue().calcularCostoTotal())));

        tablaOrdenes.setPlaceholder(new Label("No hay órdenes de reparación para mostrar."));
        tablaOrdenes.setItems(ordenesVisibles);

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());

        cargarDatos();
    }

    @FXML
    private void onNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarOrden() {
        OrdenReparacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarOrden() {
        OrdenReparacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Cliente: " + seleccionada.getCliente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getId());
                cargarDatos();
                mostrarExito("Orden " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenReparacion ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/tecnofix/view/formulario-view.fxml")
            );
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, ordenAEditar);

            Stage modal = new Stage();
            if (ordenAEditar == null) {
                modal.setTitle("TecnoFix - Nueva Orden");
            } else {
                modal.setTitle("TecnoFix - Editar Orden " + ordenAEditar.getCodigo());
            }
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaOrdenes.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/cl/duoc/tecnofix/css/estilos.css").toExternalForm()
            );
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
                mostrarExito(controller.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de formulario.");
        }
    }

    private void cargarDatos() {
        try {
            todasLasOrdenes.clear();
            todasLasOrdenes.addAll(repository.listarOrdenes());
            aplicarFiltros();
        } catch (PersistenciaException e) {
            todasLasOrdenes.clear();
            ordenesVisibles.clear();
            actualizarIndicadores();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = "";
        if (txtBuscar.getText() != null) {
            texto = txtBuscar.getText().trim().toLowerCase();
        }
        String tipoSeleccionado = cbFiltroTipo.getValue();

        ordenesVisibles.clear();
        for (OrdenReparacion orden : todasLasOrdenes) {
            boolean coincideTipo = tipoSeleccionado == null
                    || "Todos".equals(tipoSeleccionado)
                    || orden.getTipoEquipo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || orden.getCliente().getRut().toLowerCase().contains(texto)
                    || orden.getCliente().getNombreCompleto().toLowerCase().contains(texto);

            if (coincideTipo && coincideTexto) {
                ordenesVisibles.add(orden);
            }
        }
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int cantidad = ordenesVisibles.size();
        double suma = 0;
        for (OrdenReparacion orden : ordenesVisibles) {
            suma += orden.calcularCostoTotal();
        }
        lblTotalOrdenes.setText("Órdenes visibles: " + cantidad);
        lblSumaTotal.setText("Total estimado: " + formatearMoneda(suma));
    }

    private String formatearMoneda(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje-bar", "mensaje-exito");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje-bar", "mensaje-error");
        lblMensaje.setText(mensaje);
    }
}
