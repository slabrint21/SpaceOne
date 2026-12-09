package cl.spaceone.controller;

import cl.spaceone.model.*;
import cl.spaceone.repository.SpaceOneRepository;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class MainController {

    private final SpaceOneRepository repository =
            new SpaceOneRepository();

    private final ObservableList<Empresa> empresas =
            FXCollections.observableArrayList();

    private final ObservableList<Sala> salas =
            FXCollections.observableArrayList();

    private final ObservableList<Reserva> reservas =
            FXCollections.observableArrayList();

    private FilteredList<Empresa> empresasFiltradas;
    private FilteredList<Sala> salasFiltradas;
    private FilteredList<Reserva> reservasFiltradas;

    private Empresa empresaSeleccionada;
    private Sala salaSeleccionada;
    private Reserva reservaSeleccionada;

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =====================================
    // ESTADO GENERAL
    // =====================================

    @FXML private Label lblEstado;

    // =====================================
    // CAMPOS EMPRESAS
    // =====================================

    @FXML private TextField txtRutEmpresa;
    @FXML private TextField txtRazonSocial;
    @FXML private TextField txtCorreoEmpresa;
    @FXML private TextField txtTelefonoEmpresa;
    @FXML private TextField txtBuscarEmpresa;

    @FXML private Label lblMensajeEmpresa;

    @FXML private TableView<Empresa> tablaEmpresas;

    @FXML private TableColumn<Empresa, Integer> colIdEmpresa;
    @FXML private TableColumn<Empresa, String> colRutEmpresa;
    @FXML private TableColumn<Empresa, String> colRazonSocial;
    @FXML private TableColumn<Empresa, String> colCorreoEmpresa;
    @FXML private TableColumn<Empresa, String> colTelefonoEmpresa;

    // =====================================
    // CAMPOS SALAS
    // =====================================

    @FXML private TextField txtCodigoSala;
    @FXML private TextField txtNombreSala;
    @FXML private ComboBox<TipoSala> cboTipoSala;
    @FXML private TextField txtCapacidadSala;
    @FXML private CheckBox chkActivaSala;
    @FXML private TextField txtBuscarSala;

    @FXML private Label lblMensajeSala;

    @FXML private TableView<Sala> tablaSalas;

    @FXML private TableColumn<Sala, Integer> colIdSala;
    @FXML private TableColumn<Sala, String> colCodigoSala;
    @FXML private TableColumn<Sala, String> colNombreSala;
    @FXML private TableColumn<Sala, String> colTipoSala;
    @FXML private TableColumn<Sala, Integer> colCapacidadSala;
    @FXML private TableColumn<Sala, String> colActivaSala;

    // =====================================
    // CAMPOS RESERVAS
    // =====================================

    @FXML private ComboBox<Empresa> cboEmpresaReserva;
    @FXML private ComboBox<Sala> cboSalaReserva;
    @FXML private DatePicker dpFechaReserva;

    @FXML private TextField txtHoraReserva;
    @FXML private TextField txtDuracionReserva;
    @FXML private TextField txtAsistentesReserva;
    @FXML private TextField txtBuscarReserva;

    @FXML private CheckBox chkProyectorReserva;
    @FXML private CheckBox chkAsistenciaReserva;

    @FXML private Label lblCostoReserva;
    @FXML private Label lblMensajeReserva;

    @FXML private TableView<Reserva> tablaReservas;

    @FXML private TableColumn<Reserva, Integer> colIdReserva;
    @FXML private TableColumn<Reserva, String> colCodigoReserva;
    @FXML private TableColumn<Reserva, String> colEmpresaReserva;
    @FXML private TableColumn<Reserva, String> colSalaReserva;
    @FXML private TableColumn<Reserva, String> colFechaReserva;
    @FXML private TableColumn<Reserva, String> colHorarioReserva;
    @FXML private TableColumn<Reserva, Integer> colAsistentesReserva;
    @FXML private TableColumn<Reserva, String> colEstadoReserva;
    @FXML private TableColumn<Reserva, String> colCostoReserva;

    // =====================================
    // INICIALIZACION
    // =====================================

    @FXML
    private void initialize() {

        configurarTablaEmpresas();
        configurarBusquedaEmpresas();
        configurarSeleccionEmpresa();

        configurarTablaSalas();
        configurarBusquedaSalas();
        configurarSeleccionSala();

        configurarTablaReservas();
        configurarBusquedaReservas();
        configurarSeleccionReserva();

        cboTipoSala.setItems(
                FXCollections.observableArrayList(TipoSala.values())
        );

        cboEmpresaReserva.setItems(empresas);
        cboSalaReserva.setItems(salas);

        cboSalaReserva.valueProperty().addListener(
                (obs, anterior, nueva) -> actualizarOpcionesReserva()
        );

        txtDuracionReserva.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCostoEstimado()
        );

        chkProyectorReserva.selectedProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCostoEstimado()
        );

        chkAsistenciaReserva.selectedProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCostoEstimado()
        );

        actualizarOpcionesReserva();

        try {
            cargarEmpresas();
            cargarSalas();
            cargarReservas();

        } catch (Exception e) {

            lblEstado.setText("Error al conectar con MySQL.");

            lblMensajeEmpresa.setText(
                    "Error al cargar datos: " + e.getMessage()
            );

            lblMensajeSala.setText(
                    "Error al cargar datos: " + e.getMessage()
            );

            lblMensajeReserva.setText(
                    "Error al cargar datos: " + e.getMessage()
            );
        }
    }

    // =====================================
    // NUMERACION VISUAL DE LAS TABLAS
    // =====================================

    /*
     * Muestra 1, 2, 3... en las tablas.
     *
     * NO cambia los ID reales de MySQL.
     * Las relaciones y los codigos de reserva
     * mantienen sus identificadores originales.
     */

    private <T> void configurarNumeracionFilas(
            TableColumn<T, Integer> columna) {

        columna.setText("N.º");
        columna.setSortable(false);

        columna.setCellFactory(ignorada -> new TableCell<T, Integer>() {

            @Override
            protected void updateItem(
                    Integer valor,
                    boolean vacia) {

                super.updateItem(valor, vacia);

                if (vacia || getIndex() < 0) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }

            @Override
            public void updateIndex(int indice) {

                super.updateIndex(indice);

                if (indice < 0 || isEmpty()) {
                    setText(null);
                } else {
                    setText(String.valueOf(indice + 1));
                }
            }
        });
    }

    // =====================================
    // EMPRESAS - TABLA
    // =====================================

    private void configurarTablaEmpresas() {

        colIdEmpresa.setCellValueFactory(
                d -> new ReadOnlyObjectWrapper<>(
                        d.getValue().getId()
                )
        );

        configurarNumeracionFilas(colIdEmpresa);

        colRutEmpresa.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getRut()
                )
        );

        colRazonSocial.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getRazonSocial()
                )
        );

        colCorreoEmpresa.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getCorreo()
                )
        );

        colTelefonoEmpresa.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getTelefono()
                )
        );

        empresasFiltradas = new FilteredList<>(empresas);

        tablaEmpresas.setItems(empresasFiltradas);
    }

    private void cargarEmpresas() {

        empresas.setAll(
                repository.obtenerEmpresas()
        );

        tablaEmpresas.refresh();
    }

    private void configurarBusquedaEmpresas() {

        txtBuscarEmpresa.textProperty().addListener(
                (obs, anterior, nuevo) -> {

                    String buscar = normalizar(nuevo);

                    empresasFiltradas.setPredicate(
                            e -> buscar.isEmpty()
                                    || normalizar(e.getRut())
                                    .contains(buscar)
                                    || normalizar(e.getRazonSocial())
                                    .contains(buscar)
                    );

                    tablaEmpresas.refresh();
                }
        );
    }

    private void configurarSeleccionEmpresa() {

        tablaEmpresas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {

                    empresaSeleccionada = seleccionada;

                    if (seleccionada != null) {

                        txtRutEmpresa.setText(
                                seleccionada.getRut()
                        );

                        txtRazonSocial.setText(
                                seleccionada.getRazonSocial()
                        );

                        txtCorreoEmpresa.setText(
                                seleccionada.getCorreo()
                        );

                        txtTelefonoEmpresa.setText(
                                seleccionada.getTelefono()
                        );
                    }
                });
    }

    // =====================================
    // EMPRESAS - CRUD
    // =====================================

    @FXML
    private void registrarEmpresa() {

        try {

            Empresa empresa = obtenerDatosEmpresa();

            repository.registrarEmpresa(empresa);

            cargarEmpresas();
            limpiarFormulario();

            lblMensajeEmpresa.setText(
                    "Empresa registrada correctamente."
            );

        } catch (Exception e) {

            lblMensajeEmpresa.setText(
                    "Error al registrar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void guardarCambiosEmpresa() {

        if (empresaSeleccionada == null) {

            lblMensajeEmpresa.setText(
                    "Primero selecciona una empresa."
            );

            return;
        }

        try {

            Empresa empresa = obtenerDatosEmpresa();

            empresa.setId(
                    empresaSeleccionada.getId()
            );

            repository.actualizarEmpresa(empresa);

            cargarEmpresas();
            cargarReservas();
            limpiarFormulario();

            lblMensajeEmpresa.setText(
                    "Empresa actualizada correctamente."
            );

        } catch (Exception e) {

            lblMensajeEmpresa.setText(
                    "Error al actualizar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void eliminarEmpresa() {

        if (empresaSeleccionada == null) {

            lblMensajeEmpresa.setText(
                    "Selecciona una empresa para eliminar."
            );

            return;
        }

        if (!confirmarAccion(
                "Eliminar empresa",
                "¿Deseas eliminar "
                        + empresaSeleccionada.getRazonSocial() + "?"
        )) {
            return;
        }

        try {

            repository.eliminarEmpresa(
                    empresaSeleccionada.getId()
            );

            cargarEmpresas();
            limpiarFormulario();

            lblMensajeEmpresa.setText(
                    "Empresa eliminada correctamente."
            );

        } catch (Exception e) {

            lblMensajeEmpresa.setText(
                    "No se pudo eliminar. Si tiene reservas, "
                            + "primero debes gestionarlas. "
                            + e.getMessage()
            );
        }
    }

    @FXML
    private void limpiarFormulario() {

        tablaEmpresas.getSelectionModel().clearSelection();

        empresaSeleccionada = null;

        txtRutEmpresa.clear();
        txtRazonSocial.clear();
        txtCorreoEmpresa.clear();
        txtTelefonoEmpresa.clear();
    }

    private Empresa obtenerDatosEmpresa() {

        return new Empresa(
                txtRutEmpresa.getText(),
                txtRazonSocial.getText(),
                txtCorreoEmpresa.getText(),
                txtTelefonoEmpresa.getText()
        );
    }

    // =====================================
    // SALAS - TABLA
    // =====================================

    private void configurarTablaSalas() {

        colIdSala.setCellValueFactory(
                d -> new ReadOnlyObjectWrapper<>(
                        d.getValue().getId()
                )
        );

        configurarNumeracionFilas(colIdSala);

        colCodigoSala.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getCodigo()
                )
        );

        colNombreSala.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getNombre()
                )
        );

        colTipoSala.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getTipo().getDescripcion()
                )
        );

        colCapacidadSala.setCellValueFactory(
                d -> new ReadOnlyObjectWrapper<>(
                        d.getValue().getCapacidad()
                )
        );

        colActivaSala.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().isActiva() ? "Sí" : "No"
                )
        );

        salasFiltradas = new FilteredList<>(salas);

        tablaSalas.setItems(salasFiltradas);
    }

    private void cargarSalas() {

        salas.setAll(
                repository.obtenerSalas()
        );

        tablaSalas.refresh();

        lblEstado.setText(
                "SpaceOne conectado - Salas registradas: "
                        + salas.size()
        );
    }

    private void configurarBusquedaSalas() {

        txtBuscarSala.textProperty().addListener(
                (obs, anterior, nuevo) -> {

                    String buscar = normalizar(nuevo);

                    salasFiltradas.setPredicate(
                            s -> buscar.isEmpty()
                                    || normalizar(s.getCodigo())
                                    .contains(buscar)
                                    || normalizar(s.getNombre())
                                    .contains(buscar)
                                    || normalizar(
                                    s.getTipo().getDescripcion()
                            ).contains(buscar)
                    );

                    tablaSalas.refresh();
                }
        );
    }

    private void configurarSeleccionSala() {

        tablaSalas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {

                    salaSeleccionada = seleccionada;

                    if (seleccionada != null) {

                        txtCodigoSala.setText(
                                seleccionada.getCodigo()
                        );

                        txtNombreSala.setText(
                                seleccionada.getNombre()
                        );

                        cboTipoSala.setValue(
                                seleccionada.getTipo()
                        );

                        txtCapacidadSala.setText(
                                String.valueOf(
                                        seleccionada.getCapacidad()
                                )
                        );

                        chkActivaSala.setSelected(
                                seleccionada.isActiva()
                        );
                    }
                });
    }

    // =====================================
    // SALAS - CRUD
    // =====================================

    @FXML
    private void registrarSala() {

        try {

            Sala sala = obtenerDatosSala();

            repository.registrarSala(sala);

            cargarSalas();
            limpiarFormularioSala();

            lblMensajeSala.setText(
                    "Sala registrada correctamente."
            );

        } catch (Exception e) {

            lblMensajeSala.setText(
                    "Error al registrar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void guardarCambiosSala() {

        if (salaSeleccionada == null) {

            lblMensajeSala.setText(
                    "Primero selecciona una sala."
            );

            return;
        }

        try {

            Sala sala = obtenerDatosSala();

            sala.setId(
                    salaSeleccionada.getId()
            );

            repository.actualizarSala(sala);

            cargarSalas();
            cargarReservas();
            limpiarFormularioSala();

            lblMensajeSala.setText(
                    "Sala actualizada correctamente."
            );

        } catch (Exception e) {

            lblMensajeSala.setText(
                    "Error al actualizar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void eliminarSala() {

        if (salaSeleccionada == null) {

            lblMensajeSala.setText(
                    "Selecciona una sala para eliminar."
            );

            return;
        }

        if (!confirmarAccion(
                "Eliminar sala",
                "¿Deseas eliminar "
                        + salaSeleccionada.getNombre() + "?"
        )) {
            return;
        }

        try {

            repository.eliminarSala(
                    salaSeleccionada.getId()
            );

            cargarSalas();
            limpiarFormularioSala();

            lblMensajeSala.setText(
                    "Sala eliminada correctamente."
            );

        } catch (Exception e) {

            lblMensajeSala.setText(
                    "No se pudo eliminar. Si tiene reservas, "
                            + "primero debes gestionarlas. "
                            + e.getMessage()
            );
        }
    }

    @FXML
    private void limpiarFormularioSala() {

        tablaSalas.getSelectionModel().clearSelection();

        salaSeleccionada = null;

        txtCodigoSala.clear();
        txtNombreSala.clear();

        cboTipoSala.getSelectionModel()
                .clearSelection();

        txtCapacidadSala.clear();

        chkActivaSala.setSelected(true);
    }

    private Sala obtenerDatosSala() {

        int capacidad;

        try {

            capacidad = Integer.parseInt(
                    txtCapacidadSala.getText().trim()
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "La capacidad debe ser un número entero."
            );
        }

        return new Sala(
                txtCodigoSala.getText(),
                txtNombreSala.getText(),
                cboTipoSala.getValue(),
                capacidad,
                chkActivaSala.isSelected()
        );
    }

    // =====================================
    // RESERVAS - TABLA
    // =====================================

    private void configurarTablaReservas() {

        colIdReserva.setCellValueFactory(
                d -> new ReadOnlyObjectWrapper<>(
                        d.getValue().getId()
                )
        );

        configurarNumeracionFilas(colIdReserva);

        colCodigoReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getCodigo()
                )
        );

        colEmpresaReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getEmpresa().getRazonSocial()
                )
        );

        colSalaReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getSala().getNombre()
                )
        );

        colFechaReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getFecha().format(FORMATO_FECHA)
                )
        );

        colHorarioReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getHoraInicio()
                                .format(FORMATO_HORA)
                                + " - "
                                + d.getValue().getHoraFin()
                                .format(FORMATO_HORA)
                )
        );

        colAsistentesReserva.setCellValueFactory(
                d -> new ReadOnlyObjectWrapper<>(
                        d.getValue().getAsistentes()
                )
        );

        colEstadoReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        d.getValue().getEstado().toString()
                                .replace("_", " ")
                )
        );

        colCostoReserva.setCellValueFactory(
                d -> new ReadOnlyStringWrapper(
                        formatearPesos(
                                d.getValue().calcularCosto()
                        )
                )
        );

        reservasFiltradas = new FilteredList<>(reservas);

        tablaReservas.setItems(reservasFiltradas);
    }

    private void cargarReservas() {

        reservas.setAll(
                repository.obtenerReservas()
        );

        tablaReservas.refresh();
    }

    private void configurarBusquedaReservas() {

        txtBuscarReserva.textProperty().addListener(
                (obs, anterior, nuevo) -> {

                    String buscar = normalizar(nuevo);

                    reservasFiltradas.setPredicate(
                            r -> buscar.isEmpty()
                                    || normalizar(r.getCodigo())
                                    .contains(buscar)
                                    || normalizar(
                                    r.getEmpresa().getRazonSocial()
                            ).contains(buscar)
                                    || normalizar(r.getSala().getNombre())
                                    .contains(buscar)
                                    || normalizar(r.getEstado().name())
                                    .contains(buscar)
                    );

                    tablaReservas.refresh();
                }
        );
    }

    private void configurarSeleccionReserva() {

        tablaReservas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {

                    reservaSeleccionada = seleccionada;

                    if (seleccionada == null) {
                        return;
                    }

                    Empresa empresa = empresas.stream()
                            .filter(e ->
                                    e.getId() ==
                                            seleccionada.getEmpresa().getId()
                            )
                            .findFirst()
                            .orElse(null);

                    Sala sala = salas.stream()
                            .filter(s ->
                                    s.getId() ==
                                            seleccionada.getSala().getId()
                            )
                            .findFirst()
                            .orElse(null);

                    cboEmpresaReserva.setValue(empresa);
                    cboSalaReserva.setValue(sala);

                    dpFechaReserva.setValue(
                            seleccionada.getFecha()
                    );

                    txtHoraReserva.setText(
                            seleccionada.getHoraInicio()
                                    .format(FORMATO_HORA)
                    );

                    txtDuracionReserva.setText(
                            String.valueOf(
                                    seleccionada.getDuracionHoras()
                            )
                    );

                    txtAsistentesReserva.setText(
                            String.valueOf(
                                    seleccionada.getAsistentes()
                            )
                    );

                    chkProyectorReserva.setSelected(
                            seleccionada instanceof ReservaEstandar e
                                    && e.isProyector()
                    );

                    chkAsistenciaReserva.setSelected(
                            seleccionada instanceof ReservaDirectorio d
                                    && d.isAsistenciaTecnica()
                    );

                    actualizarCostoEstimado();

                    lblMensajeReserva.setText(
                            "Reserva seleccionada: "
                                    + seleccionada.getCodigo()
                                    + " - Estado: "
                                    + seleccionada.getEstado()
                    );
                });
    }

    // =====================================
    // RESERVAS - FORMULARIO
    // =====================================

    private Reserva obtenerDatosReserva() {

        Empresa empresa = cboEmpresaReserva.getValue();
        Sala sala = cboSalaReserva.getValue();

        if (empresa == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una empresa."
            );
        }

        if (sala == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una sala."
            );
        }

        if (dpFechaReserva.getValue() == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar la fecha."
            );
        }

        LocalTime hora;

        try {

            hora = LocalTime.parse(
                    txtHoraReserva.getText().trim(),
                    FORMATO_HORA
            );

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                    "Escribe la hora con formato HH:mm. Ejemplo: 09:00."
            );
        }

        int duracion;
        int asistentes;

        try {

            duracion = Integer.parseInt(
                    txtDuracionReserva.getText().trim()
            );

            asistentes = Integer.parseInt(
                    txtAsistentesReserva.getText().trim()
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "La duración y los asistentes deben ser números enteros."
            );
        }

        if (sala.getTipo() == TipoSala.ESTANDAR) {

            return new ReservaEstandar(
                    empresa,
                    sala,
                    dpFechaReserva.getValue(),
                    hora,
                    duracion,
                    asistentes,
                    chkProyectorReserva.isSelected()
            );

        } else {

            return new ReservaDirectorio(
                    empresa,
                    sala,
                    dpFechaReserva.getValue(),
                    hora,
                    duracion,
                    asistentes,
                    chkAsistenciaReserva.isSelected()
            );
        }
    }

    private void actualizarOpcionesReserva() {

        Sala sala = cboSalaReserva.getValue();

        boolean estandar = sala != null
                && sala.getTipo() == TipoSala.ESTANDAR;

        boolean directorio = sala != null
                && sala.getTipo() == TipoSala.DIRECTORIO;

        chkProyectorReserva.setDisable(!estandar);
        chkAsistenciaReserva.setDisable(!directorio);

        if (!estandar) {
            chkProyectorReserva.setSelected(false);
        }

        if (!directorio) {
            chkAsistenciaReserva.setSelected(false);
        }

        actualizarCostoEstimado();
    }

    private void actualizarCostoEstimado() {

        Sala sala = cboSalaReserva.getValue();

        if (sala == null) {

            lblCostoReserva.setText("Costo estimado: —");
            return;
        }

        try {

            int horas = Integer.parseInt(
                    txtDuracionReserva.getText().trim()
            );

            if (horas < 1 || horas > 8) {

                lblCostoReserva.setText(
                        "Duración: entre 1 y 8 horas"
                );

                return;
            }

            double total;

            if (sala.getTipo() == TipoSala.ESTANDAR) {

                total = 12000 * horas;

                if (chkProyectorReserva.isSelected()) {
                    total += 4000;
                }

            } else {

                total = 25000 * horas;

                if (chkAsistenciaReserva.isSelected()) {
                    total += 15000;
                }
            }

            lblCostoReserva.setText(
                    "Costo estimado: " + formatearPesos(total)
            );

        } catch (NumberFormatException e) {

            lblCostoReserva.setText("Costo estimado: —");
        }
    }

    // =====================================
    // RESERVAS - CRUD
    // =====================================

    @FXML
    private void registrarReserva() {

        try {

            Reserva reserva = obtenerDatosReserva();

            repository.registrarReserva(reserva);

            cargarReservas();
            limpiarFormularioReserva();

            lblMensajeReserva.setText(
                    "Reserva " + reserva.getCodigo()
                            + " registrada correctamente."
            );

        } catch (Exception e) {

            lblMensajeReserva.setText(
                    "Error al registrar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void guardarCambiosReserva() {

        if (reservaSeleccionada == null) {

            lblMensajeReserva.setText(
                    "Primero selecciona una reserva."
            );

            return;
        }

        EstadoReserva estadoActual =
                reservaSeleccionada.getEstado();

        if (estadoActual != EstadoReserva.PENDIENTE
                && estadoActual != EstadoReserva.CONFIRMADA) {

            lblMensajeReserva.setText(
                    "Solo puedes editar reservas pendientes o confirmadas."
            );

            return;
        }

        try {

            Reserva reserva = obtenerDatosReserva();

            reserva.setId(
                    reservaSeleccionada.getId()
            );

            reserva.setEstado(estadoActual);

            repository.actualizarReserva(reserva);

            cargarReservas();
            limpiarFormularioReserva();

            lblMensajeReserva.setText(
                    "Reserva actualizada correctamente."
            );

        } catch (Exception e) {

            lblMensajeReserva.setText(
                    "Error al actualizar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void eliminarReserva() {

        if (reservaSeleccionada == null) {

            lblMensajeReserva.setText(
                    "Selecciona una reserva para eliminar."
            );

            return;
        }

        if (!confirmarAccion(
                "Eliminar reserva",
                "¿Deseas eliminar "
                        + reservaSeleccionada.getCodigo() + "?"
        )) {
            return;
        }

        try {

            repository.eliminarReserva(
                    reservaSeleccionada.getId()
            );

            cargarReservas();
            limpiarFormularioReserva();

            lblMensajeReserva.setText(
                    "Reserva eliminada correctamente."
            );

        } catch (Exception e) {

            lblMensajeReserva.setText(
                    "Error al eliminar: " + e.getMessage()
            );
        }
    }

    @FXML
    private void limpiarFormularioReserva() {

        tablaReservas.getSelectionModel().clearSelection();

        reservaSeleccionada = null;

        cboEmpresaReserva.getSelectionModel()
                .clearSelection();

        cboSalaReserva.getSelectionModel()
                .clearSelection();

        dpFechaReserva.setValue(null);

        txtHoraReserva.setText("09:00");
        txtDuracionReserva.setText("1");
        txtAsistentesReserva.setText("1");

        chkProyectorReserva.setSelected(false);
        chkAsistenciaReserva.setSelected(false);

        actualizarOpcionesReserva();
    }

    // =====================================
    // RESERVAS - CAMBIOS DE ESTADO
    // =====================================

    @FXML
    private void confirmarReserva() {

        cambiarEstadoReserva(
                EstadoReserva.CONFIRMADA
        );
    }

    @FXML
    private void iniciarReserva() {

        cambiarEstadoReserva(
                EstadoReserva.EN_CURSO
        );
    }

    @FXML
    private void finalizarReserva() {

        cambiarEstadoReserva(
                EstadoReserva.FINALIZADA
        );
    }

    @FXML
    private void cancelarReserva() {

        cambiarEstadoReserva(
                EstadoReserva.CANCELADA
        );
    }

    private void cambiarEstadoReserva(
            EstadoReserva destino) {

        if (reservaSeleccionada == null) {

            lblMensajeReserva.setText(
                    "Selecciona una reserva de la tabla."
            );

            return;
        }

        try {

            String codigo = reservaSeleccionada.getCodigo();

            switch (destino) {

                case CONFIRMADA ->
                        reservaSeleccionada.confirmar();

                case EN_CURSO ->
                        reservaSeleccionada.iniciar();

                case FINALIZADA ->
                        reservaSeleccionada.finalizar();

                case CANCELADA ->
                        reservaSeleccionada.cancelar();

                default ->
                        throw new IllegalArgumentException(
                                "Cambio de estado no permitido."
                        );
            }

            repository.actualizarReserva(
                    reservaSeleccionada
            );

            cargarReservas();
            limpiarFormularioReserva();

            lblMensajeReserva.setText(
                    "Estado de " + codigo
                            + " actualizado a " + destino + "."
            );

        } catch (Exception e) {

            try {
                cargarReservas();
            } catch (Exception ignorada) {
                // Mantener visible el error original.
            }

            lblMensajeReserva.setText(
                    "No se pudo cambiar el estado: "
                            + e.getMessage()
            );
        }
    }

    // =====================================
    // UTILIDADES
    // =====================================

    private boolean confirmarAccion(
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alerta.setTitle("SpaceOne");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);

        return alerta.showAndWait()
                .filter(boton -> boton == ButtonType.OK)
                .isPresent();
    }

    private String normalizar(String texto) {

        return texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);
    }

    private String formatearPesos(double monto) {

        return "$" + String.format(
                Locale.forLanguageTag("es-CL"),
                "%,d",
                Math.round(monto)
        );
    }
}
