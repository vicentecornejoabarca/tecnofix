package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.OrdenReparacion;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.repository.OrdenReparacionRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    private OrdenReparacionRepository repository;
    private OrdenReparacion ordenEnEdicion;
    private boolean guardadoExitoso;
    private String mensajeResultado;

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private ComboBox<String> cbTipoEquipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtFalla;
    @FXML private TextField txtCostoBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private CheckBox chkUrgente;

    @FXML private ComboBox<String> cbSistemaOperativo;
    @FXML private CheckBox chkCambioPantalla;

    @FXML private TextField txtAlmacenamiento;
    @FXML private ComboBox<String> cbTipoMantencion;

    @FXML private Label lblMensajeForm;

    @FXML
    private void initialize() {
        cbTipoEquipo.setItems(FXCollections.observableArrayList(Smartphone.TIPO, Notebook.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(OrdenReparacion.ESTADOS_VALIDOS));
        cbSistemaOperativo.setItems(FXCollections.observableArrayList(Smartphone.SISTEMAS_VALIDOS));
        cbTipoMantencion.setItems(FXCollections.observableArrayList(Notebook.MANTENCIONES_VALIDAS));

        cbTipoEquipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposTipo());
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());
    }

    public void inicializarDatos(OrdenReparacionRepository repository, OrdenReparacion ordenAEditar) {
        this.repository = repository;
        this.ordenEnEdicion = ordenAEditar;

        try {
            cbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        if (ordenAEditar == null) {
            lblTituloFormulario.setText("Registrar Nueva Orden de Reparación");
            cbEstado.setValue(OrdenReparacion.ESTADO_RECIBIDO);
            cbEstado.setDisable(true);
            chkNuevoCliente.setSelected(cbCliente.getItems().isEmpty());
        } else {
            lblTituloFormulario.setText("Editar Orden " + ordenAEditar.getCodigo());
            txtCodigo.setText(ordenAEditar.getCodigo());
            txtCodigo.setDisable(true);
            cbTipoEquipo.setValue(ordenAEditar.getTipoEquipo());
            cbTipoEquipo.setDisable(true);
            txtFalla.setText(ordenAEditar.getFallaReportada());
            txtCostoBase.setText(String.valueOf((int) ordenAEditar.getCostoBaseRevision()));
            cbEstado.setValue(ordenAEditar.getEstado());
            cbEstado.setDisable(false);
            chkUrgente.setSelected(ordenAEditar.isUrgente());

            for (Cliente c : cbCliente.getItems()) {
                if (c.getId() == ordenAEditar.getCliente().getId()) {
                    cbCliente.setValue(c);
                    break;
                }
            }

            if (ordenAEditar instanceof Smartphone) {
                Smartphone s = (Smartphone) ordenAEditar;
                cbSistemaOperativo.setValue(s.getSistemaOperativo());
                chkCambioPantalla.setSelected(s.isRequiereCambioPantalla());
            } else if (ordenAEditar instanceof Notebook) {
                Notebook n = (Notebook) ordenAEditar;
                txtAlmacenamiento.setText(String.valueOf(n.getAlmacenamientoGb()));
                cbTipoMantencion.setValue(n.getTipoMantencion());
            }
        }
        actualizarCamposCliente();
        actualizarCamposTipo();
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = resolverCliente();
            String tipo = cbTipoEquipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Selecciona el tipo de equipo (Smartphone o Notebook).");
            }

            String codigo = txtCodigo.getText();
            String falla = txtFalla.getText();
            double costoBase = leerDouble(txtCostoBase.getText(), "Costo base: debe ser un número válido.");
            String estado = cbEstado.getValue();
            boolean urgente = chkUrgente.isSelected();

            OrdenReparacion orden;
            if (Smartphone.TIPO.equals(tipo)) {
                orden = new Smartphone(
                        codigo, falla, costoBase, estado, urgente, cliente,
                        cbSistemaOperativo.getValue(), chkCambioPantalla.isSelected()
                );
            } else {
                int almacenamiento = leerEntero(txtAlmacenamiento.getText(), "Almacenamiento: debe ser un número entero.");
                orden = new Notebook(
                        codigo, falla, costoBase, estado, urgente, cliente,
                        almacenamiento, cbTipoMantencion.getValue()
                );
            }

            if (ordenEnEdicion == null) {
                repository.registrarOrden(orden);
                mensajeResultado = "Orden " + orden.getCodigo() + " registrada correctamente.";
            } else {
                orden.setId(ordenEnEdicion.getId());
                repository.actualizarOrden(orden);
                mensajeResultado = "Orden " + orden.getCodigo() + " actualizada correctamente.";
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private Cliente resolverCliente() throws PersistenciaException {
        if (chkNuevoCliente.isSelected()) {
            Cliente nuevo = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );
            return repository.guardarOActualizarCliente(nuevo);
        }
        Cliente seleccionado = cbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Selecciona un cliente existente o marca 'Registrar cliente nuevo'.");
        }
        return seleccionado;
    }

    private void actualizarCamposCliente() {
        boolean esNuevo = chkNuevoCliente.isSelected();
        cbCliente.setDisable(esNuevo);
        txtRutCliente.setDisable(!esNuevo);
        txtNombreCliente.setDisable(!esNuevo);
        txtTelefonoCliente.setDisable(!esNuevo);
    }

    private void actualizarCamposTipo() {
        String tipo = cbTipoEquipo.getValue();
        boolean esSmartphone = Smartphone.TIPO.equals(tipo);
        boolean esNotebook = Notebook.TIPO.equals(tipo);

        cbSistemaOperativo.setDisable(!esSmartphone);
        chkCambioPantalla.setDisable(!esSmartphone);
        txtAlmacenamiento.setDisable(!esNotebook);
        cbTipoMantencion.setDisable(!esNotebook);
    }

    private int leerEntero(String texto, String mensaje) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private double leerDouble(String texto, String mensaje) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensajeForm.getStyleClass().setAll("mensaje-bar", "mensaje-error");
        lblMensajeForm.setText(mensaje);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}
