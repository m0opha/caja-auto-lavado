package cl.cajaAutoLavado.controller;

import cl.cajaAutoLavado.models.Lavado;
import cl.cajaAutoLavado.models.LavadoBasico;
import cl.cajaAutoLavado.models.LavadoMedio;
import cl.cajaAutoLavado.models.LavadoPremium;
import cl.cajaAutoLavado.models.Cliente;
import cl.cajaAutoLavado.repository.clienteRepository;
import cl.cajaAutoLavado.repository.lavadoRepository;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

public class MainController {
    private final lavadoRepository repository = new lavadoRepository();
    private final clienteRepository clienteRepository = new clienteRepository();
    private Integer idLavadoSeleccionado;

    @FXML private TextField clienteRutField;
    @FXML private TextField clienteNombreField;
    @FXML private TextField clienteTelefonoField;
    @FXML private TextField rutClienteField;
    @FXML private TextField patenteField;
    @FXML private TextField tipoVehiculoField;
    @FXML private DatePicker fechaIngresoPicker;
    @FXML private ComboBox<String> tipoLavadoCombo;
    @FXML private Spinner<Integer> pasadasAguaSpinner;
    @FXML private CheckBox aspiradoCheck;
    @FXML private ComboBox<String> tipoCeraCombo;
    @FXML private Spinner<Integer> cantidadAlfombrasSpinner;
    @FXML private Spinner<Integer> nivelPulidoSpinner;
    @FXML private CheckBox lavadoMotorCheck;
    @FXML private Node basicoFields;
    @FXML private Node medioFields;
    @FXML private Node premiumFields;
    @FXML private TableView<Lavado> lavadosTable;
    @FXML private TableColumn<Lavado, String> codigoColumn;
    @FXML private TableColumn<Lavado, String> nombreClienteColumn;
    @FXML private TableColumn<Lavado, String> rutColumn;
    @FXML private TableColumn<Lavado, String> patenteColumn;
    @FXML private TableColumn<Lavado, String> vehiculoColumn;
    @FXML private TableColumn<Lavado, String> tipoColumn;
    @FXML private TableColumn<Lavado, String> detalleColumn;
    @FXML private TableColumn<Lavado, String> fechaColumn;
    @FXML private TableColumn<Lavado, String> costoColumn;
    @FXML private Label estadoLabel;
    @FXML private Label totalEstimadoLabel;

    @FXML
    private void initialize() {
        tipoLavadoCombo.setItems(FXCollections.observableArrayList(
            "Básico", "Medio", "Premium"
        ));
        tipoLavadoCombo.setValue("Básico");
        tipoCeraCombo.setItems(FXCollections.observableArrayList("Pasta", "Líquida"));
        tipoCeraCombo.setValue("Líquida");
        configurarSpinner(pasadasAguaSpinner, LavadoBasico.MAX_PASADAS_AGUA, 0);
        configurarSpinner(cantidadAlfombrasSpinner, LavadoMedio.MAX_ALFOMBRAS, 0);
        configurarSpinner(nivelPulidoSpinner, LavadoPremium.MAX_NIVEL_PULIDO, 0);
        fechaIngresoPicker.setValue(LocalDate.now());
        lavadosTable.setFixedCellSize(-1);
        lavadosTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected double computePrefHeight(double width) {
                double height = super.computePrefHeight(width);
                Lavado lavado = getItem();
                if (lavado == null) {
                    return height;
                }
                long lineCount = lavado.getDetalleServicio().lines().count();
                return Math.max(height, lineCount * 18 + 8);
            }
        });

        codigoColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getCodigo())
        );
        nombreClienteColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getNombreCliente())
        );
        rutColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getClienteRut())
        );
        patenteColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getPatente())
        );
        vehiculoColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getTipoVehiculo())
        );
        tipoColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getTipoLavado())
        );
        detalleColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getDetalleServicio())
        );
        detalleColumn.setCellFactory(column -> {
            TableCell<Lavado, String> cell = new TableCell<>() {
                private final Label detalleLabel = new Label();

                {
                    detalleLabel.setWrapText(true);
                    detalleLabel.setTextOverrun(OverrunStyle.CLIP);
                    detalleLabel.setMaxWidth(Double.MAX_VALUE);
                    setPrefHeight(Region.USE_COMPUTED_SIZE);
                    detalleLabel.prefWidthProperty().bind(
                        detalleColumn.widthProperty().subtract(18)
                    );
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                }

                @Override
                protected void updateItem(String detalle, boolean empty) {
                    super.updateItem(detalle, empty);
                    if (empty || detalle == null) {
                        setGraphic(null);
                    } else {
                        detalleLabel.setText(detalle);
                        setGraphic(detalleLabel);
                    }
                }
            };
            return cell;
        });
        fechaColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(cell.getValue().getFechaIngreso().toString())
        );
        costoColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(
                String.valueOf(cell.getValue().calcularPrecioFinal())
            )
        );

        tipoLavadoCombo.valueProperty().addListener(
            (observable, anterior, actual) -> {
                actualizarCamposDetalle();
                actualizarTotalEstimado();
            }
        );
        pasadasAguaSpinner.getValueFactory().valueProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        aspiradoCheck.selectedProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        tipoCeraCombo.valueProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        cantidadAlfombrasSpinner.getValueFactory().valueProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        nivelPulidoSpinner.getValueFactory().valueProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        lavadoMotorCheck.selectedProperty().addListener(
            (observable, anterior, actual) -> actualizarTotalEstimado()
        );
        lavadosTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, anterior, seleccionado) -> {
                if (seleccionado != null) {
                    cargarFormulario(seleccionado);
                }
            }
        );

        actualizarCamposDetalle();
        actualizarTotalEstimado();
        cargarLavados();
    }

    @FXML
    private void guardarLavado() {
        try {
            Lavado lavado = crearLavado();
            Cliente cliente = guardarClienteSiNoExiste(lavado.getClienteRut());
            if (idLavadoSeleccionado == null) {
                repository.guardarLavado(lavado, cliente);
                mostrarEstado("Lavado guardado.");
            } else {
                lavado.setClienteRut(cliente.getRut());
                repository.actualizarLavado(idLavadoSeleccionado, lavado);
                mostrarEstado("Lavado actualizado.");
            }
            limpiarFormulario();
            cargarLavados();
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError("No se pudo guardar el lavado: " + error.getMessage());
        }
    }

    @FXML
    private void eliminarLavado() {
        if (idLavadoSeleccionado == null) {
            mostrarError("Selecciona un lavado para eliminar.");
            return;
        }

        try {
            repository.eliminarLavado(idLavadoSeleccionado);
            mostrarEstado("Lavado eliminado.");
            limpiarFormulario();
            cargarLavados();
        } catch (SQLException error) {
            mostrarError("No se pudo eliminar el lavado: " + error.getMessage());
        }
    }

    @FXML
    private void limpiarFormulario() {
        idLavadoSeleccionado = null;
        lavadosTable.getSelectionModel().clearSelection();
        rutClienteField.clear();
        patenteField.clear();
        tipoVehiculoField.clear();
        fechaIngresoPicker.setValue(LocalDate.now());
        tipoLavadoCombo.setValue("Básico");
        pasadasAguaSpinner.getValueFactory().setValue(0);
        aspiradoCheck.setSelected(false);
        tipoCeraCombo.setValue("Líquida");
        cantidadAlfombrasSpinner.getValueFactory().setValue(0);
        nivelPulidoSpinner.getValueFactory().setValue(0);
        lavadoMotorCheck.setSelected(false);
        clienteNombreField.clear();
        clienteTelefonoField.clear();
    }

    @FXML
    private void cargarLavados() {
        try {
            lavadosTable.setItems(
                FXCollections.observableArrayList(repository.listarLavados())
            );
        } catch (SQLException error) {
            mostrarError("No se pudieron cargar los lavados: " + error.getMessage());
        }
    }

    private Cliente guardarClienteSiNoExiste(String rut) throws SQLException {
        var clienteExistente = clienteRepository.buscarCliente(rut);
        if (clienteExistente.isPresent()) {
            return clienteExistente.get();
        }

        String nombre = clienteNombreField.getText().trim();
        String telefono = clienteTelefonoField.getText().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException(
                "Para un cliente nuevo, ingresa su nombre."
            );
        }
        return clienteRepository.guardarCliente(
            new Cliente(rut, nombre, telefono.isEmpty() ? null : telefono)
        );
    }

    private Lavado crearLavado() {
        String rut = rutClienteField.getText().trim();
        String patente = patenteField.getText().trim();
        String tipoVehiculo = tipoVehiculoField.getText().trim();
        LocalDate fecha = fechaIngresoPicker.getValue();

        if (rut.isEmpty() || patente.isEmpty() || tipoVehiculo.isEmpty() || fecha == null) {
            throw new IllegalArgumentException(
                "Completa el RUT, la patente, el vehículo y la fecha."
            );
        }

        return switch (tipoLavadoCombo.getValue()) {
            case "Básico" -> new LavadoBasico(
                "", patente, tipoVehiculo, fecha, rut,
                pasadasAguaSpinner.getValue(),
                aspiradoCheck.isSelected()
            );
            case "Medio" -> new LavadoMedio(
                "", patente, tipoVehiculo, fecha, rut,
                tipoCeraCombo.getValue(),
                cantidadAlfombrasSpinner.getValue()
            );
            case "Premium" -> new LavadoPremium(
                "", patente, tipoVehiculo, fecha, rut,
                nivelPulidoSpinner.getValue(),
                lavadoMotorCheck.isSelected()
            );
            default -> throw new IllegalArgumentException("Selecciona el tipo de lavado.");
        };
    }

    private void configurarSpinner(Spinner<Integer> spinner, int maximo, int valorInicial) {
        spinner.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(0, maximo, valorInicial)
        );
    }

    private void actualizarTotalEstimado() {
        try {
            Lavado lavado = switch (tipoLavadoCombo.getValue()) {
                case "Básico" -> new LavadoBasico(
                    "", "", "", LocalDate.now(), "",
                    pasadasAguaSpinner.getValue(),
                    aspiradoCheck.isSelected()
                );
                case "Medio" -> new LavadoMedio(
                    "", "", "", LocalDate.now(), "",
                    tipoCeraCombo.getValue(),
                    cantidadAlfombrasSpinner.getValue()
                );
                case "Premium" -> new LavadoPremium(
                    "", "", "", LocalDate.now(), "",
                    nivelPulidoSpinner.getValue(),
                    lavadoMotorCheck.isSelected()
                );
                default -> throw new IllegalArgumentException();
            };
            NumberFormat formato = NumberFormat.getIntegerInstance(
                Locale.forLanguageTag("es-CL")
            );
            totalEstimadoLabel.setText(
                "Total estimado: $" + formato.format(lavado.calcularPrecioFinal())
            );
            totalEstimadoLabel.getStyleClass().remove("total-error");
        } catch (IllegalArgumentException error) {
            totalEstimadoLabel.setText(
                "Total estimado: revisa los campos numéricos"
            );
            if (!totalEstimadoLabel.getStyleClass().contains("total-error")) {
                totalEstimadoLabel.getStyleClass().add("total-error");
            }
        }
    }

    private void cargarFormulario(Lavado lavado) {
        idLavadoSeleccionado = Integer.parseInt(
            lavado.getCodigo().substring("LAV-".length())
        );
        rutClienteField.setText(lavado.getClienteRut());
        patenteField.setText(lavado.getPatente());
        tipoVehiculoField.setText(lavado.getTipoVehiculo());
        fechaIngresoPicker.setValue(lavado.getFechaIngreso());
        tipoLavadoCombo.setValue(lavado.getTipoLavado());
        clienteNombreField.clear();
        clienteTelefonoField.clear();

        if (lavado instanceof LavadoBasico basico) {
            pasadasAguaSpinner.getValueFactory().setValue(basico.getPasadasAgua());
            aspiradoCheck.setSelected(basico.isIncluyeAspirado());
        } else if (lavado instanceof LavadoMedio medio) {
            tipoCeraCombo.setValue(medio.getTipoCera());
            cantidadAlfombrasSpinner.getValueFactory().setValue(medio.getCantidadAlfombras());
        } else if (lavado instanceof LavadoPremium premium) {
            nivelPulidoSpinner.getValueFactory().setValue(premium.getNivelPulido());
            lavadoMotorCheck.setSelected(premium.isIncluyeLavadoMotor());
        }
        actualizarCamposDetalle();
        mostrarEstado("Editando " + lavado.getCodigo());
    }

    private void actualizarCamposDetalle() {
        mostrarCampos(basicoFields, "Básico".equals(tipoLavadoCombo.getValue()));
        mostrarCampos(medioFields, "Medio".equals(tipoLavadoCombo.getValue()));
        mostrarCampos(premiumFields, "Premium".equals(tipoLavadoCombo.getValue()));
    }

    private void mostrarCampos(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void mostrarEstado(String mensaje) {
        estadoLabel.setText(mensaje);
        estadoLabel.getStyleClass().remove("status-error");
    }

    private void mostrarError(String mensaje) {
        mostrarEstado(mensaje);
        estadoLabel.getStyleClass().add("status-error");
    }

}
