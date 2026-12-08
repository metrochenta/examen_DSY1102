package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.exception.ValidacionException;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.Resumible;
import cl.duoc.aulalab.repository.AulaLabRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<ReservaTaller> tablaReservas;
    @FXML private TableColumn<ReservaTaller, String> colCodigo;
    @FXML private TableColumn<ReservaTaller, String> colTipo;
    @FXML private TableColumn<ReservaTaller, String> colInstitucion;
    @FXML private TableColumn<ReservaTaller, String> colEstado;
    @FXML private TableColumn<ReservaTaller, String> colValor;
    @FXML private Label lblMensaje;

    private AulaLabRepository repository;
    private final ObservableList<ReservaTaller> datosTabla = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    public void setRepository(AulaLabRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colInstitucion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInstitucion() != null ? c.getValue().getInstitucion().getNombre() : ""
        ));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatoMoneda.format(c.getValue().calcularValor())));

        tablaReservas.setItems(datosTabla);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "TallerQuimica", "TallerRobotica"));
        cmbFiltroTipo.setValue("Todos");

        tablaReservas.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2) {
                verDetalleSeleccionada();
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void cargarDatos() {
        if (repository == null) return;
        try {
            List<ReservaTaller> lista = repository.listarReservas();
            datosTabla.setAll(lista);
            mostrarInfo("Se cargaron " + lista.size() + " solicitudes.");
        } catch (SQLException e) {
            mostrarError("Error de base de datos al cargar solicitudes: " + e.getMessage());
        }
    }

    private boolean aplicarFiltros() {
        if (repository == null) return false;
        try {
            String texto = txtBuscar.getText();
            String tipo = cmbFiltroTipo.getValue();
            List<ReservaTaller> filtradas = "Todos".equals(tipo)
                    ? repository.buscar(texto)
                    : repository.buscar(texto, tipo);
            datosTabla.setAll(filtradas);
            mostrarInfo("Mostrando " + filtradas.size() + " solicitud(es).");
            return true;
        } catch (SQLException e) {
            mostrarError("Error al filtrar solicitudes: " + e.getMessage());
            return false;
        }
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        ReservaTaller seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(ReservaTaller reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/aulalab/view/formulario.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializar(repository, reservaAEditar);

            Stage stage = new Stage();
            stage.setTitle(reservaAEditar == null ? "Nueva Solicitud" : "Editar Solicitud");
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/aulalab/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso() && aplicarFiltros()) {
                mostrarInfo("Operación guardada correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarSeleccionada() {
        ReservaTaller seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una solicitud de la tabla para eliminar.");
            return;
        }

        Alert alerta = crearAlerta(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        alerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarReserva(seleccionada.getCodigo());
                datosTabla.remove(seleccionada);
                mostrarInfo("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (SQLException | ValidacionException e) {
                mostrarError("Error al eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void verResumen() {
        if (repository == null) return;
        int totalMostrado = repository.calcularValorTotal(datosTabla);
        Alert info = crearAlerta(Alert.AlertType.INFORMATION);
        info.setTitle("Resumen de Solicitudes");
        info.setHeaderText("Total de solicitudes visibles: " + datosTabla.size());
        info.setContentText("Valor total acumulado (cálculo polimórfico): " + formatoMoneda.format(totalMostrado));
        info.showAndWait();
    }
    private void verDetalleSeleccionada() {
        ReservaTaller seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Resumible resumible = seleccionada;
        Alert info = crearAlerta(Alert.AlertType.INFORMATION);
        info.setTitle("Detalle de la solicitud");
        info.setHeaderText(seleccionada.getCodigo() + " · " + seleccionada.getTipo());
        info.setContentText(resumible.obtenerResumen());
        info.showAndWait();
    }


    private Alert crearAlerta(Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.getDialogPane().getStylesheets()
                .add(getClass().getResource("/cl/duoc/aulalab/css/estilos.css").toExternalForm());
        return alerta;
    }
    private void mostrarInfo(String mensaje) {
        lblMensaje.getStyleClass().removeAll("msg-error");
        if (!lblMensaje.getStyleClass().contains("msg-info")) {
            lblMensaje.getStyleClass().add("msg-info");
        }
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("msg-info");
        if (!lblMensaje.getStyleClass().contains("msg-error")) {
            lblMensaje.getStyleClass().add("msg-error");
        }
        lblMensaje.setText(mensaje);
    }
}
