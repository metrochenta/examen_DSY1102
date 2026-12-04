package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.AulaLabRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private ComboBox<Institucion> cmbInstitucion;
    @FXML private CheckBox chkNuevaInstitucion;
    @FXML private GridPane panelNuevaInstitucion;
    @FXML private TextField txtInstCodigo;
    @FXML private TextField txtInstNombre;
    @FXML private TextField txtInstCorreo;

    @FXML private VBox panelQuimica;
    @FXML private TextField txtParticipantes;
    @FXML private ComboBox<String> cmbNivel;

    @FXML private VBox panelRobotica;
    @FXML private ComboBox<String> cmbKit;
    @FXML private ComboBox<String> cmbModalidad;

    @FXML private Label lblError;

    private AulaLabRepository repository;
    private ReservaTaller reservaEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("TallerQuimica", "TallerRobotica"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbNivel.setItems(FXCollections.observableArrayList("inicial", "avanzado"));
        cmbKit.setItems(FXCollections.observableArrayList("básico", "completo"));
        cmbModalidad.setItems(FXCollections.observableArrayList("guiada", "autónoma"));

        cmbTipo.setValue("TallerQuimica");
        cmbEstado.setValue("Pendiente");
        cmbNivel.setValue("inicial");
        cmbKit.setValue("básico");
        cmbModalidad.setValue("guiada");

        alCambiarTipo();
        alCambiarModoInstitucion();
    }

    public void inicializar(AulaLabRepository repository, ReservaTaller reservaAEditar) {
        this.repository = repository;
        this.reservaEnEdicion = reservaAEditar;

        cargarInstituciones();

        if (reservaAEditar == null) {
            lblTitulo.setText("Nueva Solicitud de Taller");
            txtCodigo.setDisable(false);
            cmbEstado.setValue("Pendiente");
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar Solicitud: " + reservaAEditar.getCodigo());
            txtCodigo.setText(reservaAEditar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(reservaAEditar.getTipo());
            txtDescripcion.setText(reservaAEditar.getDescripcion());
            txtSesiones.setText(String.valueOf(reservaAEditar.getCantidadSesiones()));
            cmbEstado.setValue(reservaAEditar.getEstado());
            cmbEstado.setDisable(false);

            if (reservaAEditar.getInstitucion () !=null) {
                for (Institucion inst : cmbInstitucion.getItems()) {
                    if (inst.getCodigo().equals(reservaAEditar.getInstitucion().getCodigo())) {
                        cmbInstitucion.setValue(inst);
                        break;
                    }
                }
            }

            if (reservaAEditar instanceof TallerQuimica q) {
                txtParticipantes.setText(String.valueOf(q.getParticipantes()));
                cmbNivel.setValue(q.getNivel());
            } else if (reservaAEditar instanceof TallerRobotica r) {
                cmbKit.setValue(r.getKit());
                cmbModalidad.setValue(r.getModalidad());
            }
            alCambiarTipo();
        }
    }

    private void cargarInstituciones() {
        try {
            List<Institucion> instituciones = repository.listarInstituciones();
            cmbInstitucion.setItems(FXCollections.observableArrayList(instituciones));
            if (!instituciones.isEmpty()) {
                cmbInstitucion.setValue(instituciones.get(0));
            }
        } catch (SQLException e) {
            lblError.setText("Error al cargar instituciones: " + e.getMessage());
        }
    }

    @FXML
    private void alCambiarTipo() {
        boolean esQuimica = "TallerQuimica".equals(cmbTipo.getValue());
        panelQuimica.setDisable(!esQuimica);
        panelRobotica.setDisable(esQuimica);
    }

    @FXML
    private void alCambiarModoInstitucion() {
        boolean nueva = chkNuevaInstitucion.isSelected();
        cmbInstitucion.setDisable(nueva);
        panelNuevaInstitucion.setDisable(!nueva);
    }

    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            Institucion institucion;
            if (chkNuevaInstitucion.isSelected()) {
                institucion = new Institucion(
                        txtInstCodigo.getText().trim(),
                        txtInstNombre.getText().trim(),
                        txtInstCorreo.getText().trim()
                );
                repository.registrarInstitucion(institucion);
            } else {
                institucion = cmbInstitucion.getValue();
                if (institucion == null) {
                    throw new IllegalArgumentException("Debe seleccionar una institución o registrar una nueva.");
                }
            }

            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String estado = cmbEstado.getValue();
            int sesiones = parsearEntero(txtSesiones.getText(), "La cantidad de sesiones debe ser un número entero.");

            ReservaTaller reserva;
            if ("TallerQuimica".equals(cmbTipo.getValue())) {
                int participantes = parsearEntero(txtParticipantes.getText(), "Los participantes deben ser un número entero.");
                reserva = new TallerQuimica(codigo, descripcion, sesiones, estado, institucion, participantes, cmbNivel.getValue());
            } else {
                reserva = new TallerRobotica(codigo, descripcion, sesiones, estado, institucion, cmbKit.getValue(), cmbModalidad.getValue());
            }

            if (reservaEnEdicion == null) {
                repository.registrarReserva(reserva);
            } else {
                repository.actualizarReserva(reserva);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
