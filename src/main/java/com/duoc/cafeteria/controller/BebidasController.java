package com.duoc.cafeteria.controller;

import com.duoc.cafeteria.dao.BebidasDaoException;
import com.duoc.cafeteria.model.Bebida;
import com.duoc.cafeteria.model.Cafe;
import com.duoc.cafeteria.model.JugoNatural;
import com.duoc.cafeteria.model.Te;
import com.duoc.cafeteria.repository.BebidasRepository;
import com.duoc.cafeteria.repository.BebidasRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Region;

import java.net.URL;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class BebidasController {
    private static final String CAFE = "Café";
    private static final String TE = "Té";
    private static final String JUGO = "Jugo natural";
    private static final String TODOS = "Todos";

    private static final String CSS = "/com/duoc/cafeteria/styles.css";
    private static final String CLASE_ERROR = "campo-error";
    private static final NumberFormat FORMATO_PRECIO = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private Bebida bebidaSeleccionada = null;
    private final BebidasRepository repo;

    private final ObservableList<Bebida> datos = FXCollections.observableArrayList();
    private FilteredList<Bebida> filtradas;

    public BebidasController() {
        this.repo = new BebidasRepositoryImpl();
    }

    @FXML private ComboBox<String> cmbTipoBebida;
    @FXML private Label lblSubtipo;
    @FXML private ComboBox<String> cmbSubtipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtVolumen;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkEsFria;
    @FXML private CheckBox chkExtra;
    @FXML private Label lblFrutas;
    @FXML private TextField txtFrutas;
    @FXML private Label lblGramos;
    @FXML private TextField txtGramos;
    @FXML private Label lblMensaje;
    @FXML private Label lblModo;
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    @FXML private TextField txtBuscarId;
    @FXML private Button btnBuscarId;
    @FXML private TextField txtFiltro;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblConteo;

    @FXML private TableView<Bebida> tableBebidas;
    @FXML private TableColumn<Bebida, Long> colId;
    @FXML private TableColumn<Bebida, String> colDescripcion;
    @FXML private TableColumn<Bebida, String> colTipo;
    @FXML private TableColumn<Bebida, String> colDetalle;
    @FXML private TableColumn<Bebida, String> colTemperatura;
    @FXML private TableColumn<Bebida, Double> colVolumen;
    @FXML private TableColumn<Bebida, Double> colPrecio;
    @FXML private TableColumn<Bebida, String> colTamano;

    @FXML
    public void initialize() {
        configurarFormulario();
        configurarValidacionEnVivo();
        configurarColumnas();
        configurarFiltro();
        cargarTabla();

        tableBebidas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                mostrarBebidaPorId(seleccionada.getId());
            }
        });
    }

    private void configurarFormulario() {
        cmbTipoBebida.setItems(FXCollections.observableArrayList(CAFE, TE, JUGO));

        cmbTipoBebida.valueProperty().addListener((obs, anterior, actual) -> {
            boolean esJugo = JUGO.equals(actual);
            mostrarCamposJugo(esJugo);
            chkExtra.setSelected(false);

            if (CAFE.equals(actual)) {
                lblSubtipo.setText("Tipo de café:");
                chkExtra.setText("¿Lleva leche?");
                cmbSubtipo.setItems(FXCollections.observableArrayList(Cafe.TIPOS_CAFE));
            } else if (TE.equals(actual)) {
                lblSubtipo.setText("Variedad:");
                chkExtra.setText("¿Es orgánico?");
                cmbSubtipo.setItems(FXCollections.observableArrayList(Te.VARIEDADES));
            } else if (esJugo) {
                lblSubtipo.setText("Fruta:");
                chkExtra.setText("¿Lleva azúcar?");
                cmbSubtipo.setItems(FXCollections.observableArrayList(JugoNatural.FRUTAS));
                txtFrutas.clear();
                txtGramos.setText("0");
                txtGramos.setDisable(true);
            }
            cmbSubtipo.setValue(null);
            limpiarErrores();
        });

        chkExtra.selectedProperty().addListener((obs, anterior, marcado) -> {
            if (JUGO.equals(cmbTipoBebida.getValue())) {
                txtGramos.setDisable(!marcado);
                if (!marcado) {
                    txtGramos.setText("0");
                } else if ("0".equals(txtGramos.getText().trim())) {
                    txtGramos.clear();
                }
            }
        });

        cmbTipoBebida.getSelectionModel().selectFirst();
    }

    private void mostrarCamposJugo(boolean visible) {
        for (Node nodo : new Node[]{lblFrutas, txtFrutas, lblGramos, txtGramos}) {
            nodo.setVisible(visible);
            nodo.setManaged(visible);
        }
    }

    private void configurarValidacionEnVivo() {
        for (TextField tf : new TextField[]{txtDescripcion, txtVolumen, txtPrecio, txtFrutas, txtGramos}) {
            tf.textProperty().addListener((obs, anterior, actual) -> alCambiarCampo(tf));
        }
        cmbSubtipo.valueProperty().addListener((obs, anterior, actual) -> alCambiarCampo(cmbSubtipo));
        chkExtra.selectedProperty().addListener((obs, anterior, actual) -> {
            alCambiarCampo(chkExtra);
            alCambiarCampo(txtGramos);
        });
        txtBuscarId.textProperty().addListener((obs, anterior, actual) -> quitarError(txtBuscarId));
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumenMl"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(textoTipo(cellData.getValue())));
        colDetalle.setCellValueFactory(cellData -> new SimpleStringProperty(textoDetalle(cellData.getValue())));
        colTemperatura.setCellValueFactory(cellData -> new SimpleStringProperty(textoTemperatura(cellData.getValue())));
        colTamano.setCellValueFactory(cellData -> new SimpleStringProperty(textoTamano(cellData.getValue())));

        colVolumen.setCellFactory(col -> new TableCell<Bebida, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatearNumero(item));
            }
        });

        colPrecio.setCellFactory(col -> new TableCell<Bebida, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : FORMATO_PRECIO.format(item));
            }
        });
    }

    private void configurarFiltro() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, CAFE, TE, JUGO));
        cmbFiltroTipo.setValue(TODOS);

        filtradas = new FilteredList<>(datos, b -> true);
        SortedList<Bebida> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tableBebidas.comparatorProperty());
        tableBebidas.setItems(ordenadas);

        txtFiltro.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto = normalizar(txtFiltro.getText()).trim();
        String tipo = cmbFiltroTipo.getValue();
        filtradas.setPredicate(b -> coincideTipo(b, tipo) && coincideTexto(b, texto));
        actualizarConteo();
    }

    private boolean coincideTipo(Bebida b, String tipo) {
        if (tipo == null || TODOS.equals(tipo)) {
            return true;
        }
        if (CAFE.equals(tipo)) {
            return b instanceof Cafe;
        }
        if (TE.equals(tipo)) {
            return b instanceof Te;
        }
        return b instanceof JugoNatural;
    }

    private boolean coincideTexto(Bebida b, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        String contenido = normalizar(b.getDescripcion() + " " + textoTipo(b) + " "
                + textoDetalle(b) + " " + textoTemperatura(b) + " " + textoTamano(b));
        return contenido.contains(texto);
    }

    private void actualizarConteo() {
        if (filtradas.size() == datos.size()) {
            lblConteo.setText(datos.size() + (datos.size() == 1 ? " bebida" : " bebidas"));
        } else {
            lblConteo.setText(filtradas.size() + " de " + datos.size() + " bebidas");
        }
    }

    private void mostrarBebidaPorId(long id) {
        try {
            Bebida bebida = repo.obtenerBebidaPorId(id);
            if (bebida != null) {
                cargarBebidaEnFormulario(bebida);
            }
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void buscarPorId() {
        quitarError(txtBuscarId);
        String texto = txtBuscarId.getText() == null ? "" : txtBuscarId.getText().trim();

        if (!texto.matches("\\d{1,18}") || Long.parseLong(texto) <= 0) {
            marcarError(txtBuscarId, "Ingresa un ID numérico mayor a 0");
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido", "Ingresa un ID numérico mayor a 0.");
            return;
        }

        long id = Long.parseLong(texto);
        try {
            Bebida bebida = repo.obtenerBebidaPorId(id);
            if (bebida == null) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados",
                        "No existe una bebida con ID " + id + ".");
                return;
            }
            Alert alerta = crearAlerta(Alert.AlertType.INFORMATION, "Resultado de la búsqueda",
                    "Bebida encontrada (ID #" + bebida.getId() + ")", detalleBebida(bebida));
            alerta.showAndWait();
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private String detalleBebida(Bebida b) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(b.getId()).append('\n');
        sb.append("Tipo: ").append(textoTipo(b)).append('\n');
        sb.append("Descripción: ").append(b.getDescripcion()).append('\n');
        sb.append("Temperatura: ").append(textoTemperatura(b)).append('\n');
        sb.append("Volumen: ").append(formatearNumero(b.getVolumenMl())).append(" ml (")
                .append(textoTamano(b)).append(")\n");
        sb.append("Precio: ").append(FORMATO_PRECIO.format(b.getPrecio())).append('\n');

        if (b instanceof Cafe) {
            Cafe c = (Cafe) b;
            sb.append("Lleva leche: ").append(c.isLlevaLeche() ? "Sí" : "No");
        } else if (b instanceof Te) {
            Te t = (Te) b;
            sb.append("Orgánico: ").append(t.isEsOrganico() ? "Sí" : "No");
        } else if (b instanceof JugoNatural) {
            JugoNatural j = (JugoNatural) b;
            sb.append("Fruta: ").append(j.getFruta()).append('\n');
            sb.append("Frutas por vaso: ").append(j.getFrutasPorVaso()).append('\n');
            sb.append("Lleva azúcar: ").append(j.isLlevaAzucar() ? "Sí" : "No");
            if (j.isLlevaAzucar()) {
                sb.append(" (").append(formatearNumero(j.getGramosAzucar())).append(" g)");
            }
        }
        return sb.toString();
    }

    private void cargarBebidaEnFormulario(Bebida bebida) {
        limpiarErrores();
        this.bebidaSeleccionada = bebida;
        txtDescripcion.setText(bebida.getDescripcion());
        txtVolumen.setText(formatearNumero(bebida.getVolumenMl()));
        txtPrecio.setText(formatearNumero(bebida.getPrecio()));
        chkEsFria.setSelected(bebida.isEsFria());

        if (bebida instanceof Cafe) {
            Cafe cafe = (Cafe) bebida;
            cmbTipoBebida.setValue(CAFE);
            cmbSubtipo.setValue(cafe.getTipoCafe());
            chkExtra.setSelected(cafe.isLlevaLeche());
        } else if (bebida instanceof Te) {
            Te te = (Te) bebida;
            cmbTipoBebida.setValue(TE);
            cmbSubtipo.setValue(te.getVariedad());
            chkExtra.setSelected(te.isEsOrganico());
        } else if (bebida instanceof JugoNatural) {
            JugoNatural jugo = (JugoNatural) bebida;
            cmbTipoBebida.setValue(JUGO);
            cmbSubtipo.setValue(jugo.getFruta());
            chkExtra.setSelected(jugo.isLlevaAzucar());
            txtFrutas.setText(String.valueOf(jugo.getFrutasPorVaso()));
            txtGramos.setText(formatearNumero(jugo.getGramosAzucar()));
        }

        cmbTipoBebida.setDisable(true);
        lblModo.setText("Modo: Editando ID #" + bebida.getId());
        btnGuardar.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
        limpiarErrores();
    }

    @FXML
    public void guardarBebida() {
        if (!validarFormulario()) {
            return;
        }
        try {
            Bebida bebida = construirBebida(0);
            repo.crearBebida(bebida);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "La bebida se guardó correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void actualizarBebida() {
        if (!validarFormulario()) {
            return;
        }
        boolean confirmado = confirmar("Confirmar actualización",
                "¿Estás seguro de actualizar '" + bebidaSeleccionada.getDescripcion() + "'?",
                "Los cambios se guardarán en la base de datos.");
        if (!confirmado) {
            return;
        }
        try {
            long id = bebidaSeleccionada.getId();
            Bebida bebida = construirBebida(id);
            repo.actualizarBebida(id, bebida);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "La bebida se actualizó correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void eliminarBebida() {
        boolean confirmado = confirmar("Confirmar eliminación",
                "¿Estás seguro de eliminar '" + bebidaSeleccionada.getDescripcion() + "'?",
                "Esta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            repo.eliminarBebidaPorId(bebidaSeleccionada.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "La bebida se eliminó correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        bebidaSeleccionada = null;
        txtDescripcion.clear();
        txtVolumen.clear();
        txtPrecio.clear();
        txtFrutas.clear();
        txtGramos.clear();
        chkEsFria.setSelected(false);
        chkExtra.setSelected(false);
        cmbTipoBebida.setDisable(false);
        cmbTipoBebida.getSelectionModel().selectFirst();
        cmbSubtipo.setValue(null);
        tableBebidas.getSelectionModel().clearSelection();

        lblModo.setText("Modo: Nueva Bebida");
        btnGuardar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
        limpiarErrores();
    }

    private void cargarTabla() {
        try {
            List<Bebida> lista = repo.obtenerBebidas();
            datos.setAll(lista);
            actualizarConteo();
        } catch (BebidasDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private Bebida construirBebida(long id) {
        String descripcion = txtDescripcion.getText().trim();
        double volumen = numeroODefecto(leerNumero(txtVolumen), -1);
        double precio = numeroODefecto(leerNumero(txtPrecio), -1);
        boolean esFria = chkEsFria.isSelected();
        boolean extra = chkExtra.isSelected();
        String subtipo = cmbSubtipo.getValue();

        if (CAFE.equals(cmbTipoBebida.getValue())) {
            return new Cafe(id, esFria, descripcion, volumen, precio, extra, subtipo);
        }
        if (TE.equals(cmbTipoBebida.getValue())) {
            return new Te(id, esFria, descripcion, volumen, precio, extra, subtipo);
        }
        Integer frutas = leerEntero(txtFrutas);
        double gramos = numeroODefecto(leerNumero(txtGramos), -1);
        return new JugoNatural(id, esFria, descripcion, volumen, precio,
                subtipo, extra, frutas == null ? -1 : frutas, gramos);
    }

    private boolean validarFormulario() {
        limpiarErrores();
        List<String> mensajes = new ArrayList<>();

        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            error(mensajes, txtDescripcion, "La descripción no puede estar vacía");
        } else if (descripcion.length() > 100) {
            error(mensajes, txtDescripcion, "La descripción no puede superar los 100 caracteres");
        }

        String tipoBebida = cmbTipoBebida.getValue();
        String subtipo = cmbSubtipo.getValue();
        if (CAFE.equals(tipoBebida)) {
            if (subtipo == null || !Cafe.TIPOS_CAFE.contains(subtipo)) {
                error(mensajes, cmbSubtipo, "Debes seleccionar un tipo de café válido");
            }
        } else if (TE.equals(tipoBebida)) {
            if (subtipo == null || !Te.VARIEDADES.contains(subtipo)) {
                error(mensajes, cmbSubtipo, "Debes seleccionar una variedad de té válida");
            }
        } else if (JUGO.equals(tipoBebida)) {
            if (subtipo == null || !JugoNatural.FRUTAS.contains(subtipo)) {
                error(mensajes, cmbSubtipo, "Debes seleccionar una fruta válida");
            }
        } else {
            error(mensajes, cmbTipoBebida, "Debes seleccionar el tipo de bebida");
        }

        Double volumen = leerNumero(txtVolumen);
        if (volumen == null || !(volumen > 0 && volumen <= 1000)) {
            error(mensajes, txtVolumen, "El volumen debe ser un número mayor a 0 y no superar los 1000 ml");
        }

        Double precio = leerNumero(txtPrecio);
        if (precio == null || !(precio > 0 && precio <= 100000)) {
            error(mensajes, txtPrecio, "El precio debe ser un número mayor a 0 y no superar los 100000");
        }

        if (JUGO.equals(tipoBebida)) {
            Integer frutas = leerEntero(txtFrutas);
            if (frutas == null || frutas < 1 || frutas > JugoNatural.MAX_FRUTAS_POR_VASO) {
                error(mensajes, txtFrutas, "Las frutas por vaso deben ser un número entero entre 1 y "
                        + JugoNatural.MAX_FRUTAS_POR_VASO);
            }

            Double gramos = leerNumero(txtGramos);
            boolean llevaAzucar = chkExtra.isSelected();
            if (gramos == null || gramos > JugoNatural.MAX_GRAMOS_AZUCAR) {
                error(mensajes, txtGramos, "Los gramos de azúcar deben ser un número entre 0 y "
                        + formatearNumero(JugoNatural.MAX_GRAMOS_AZUCAR));
            } else if (!llevaAzucar && gramos > 0) {
                error(mensajes, txtGramos, "Si el jugo no lleva azúcar, los gramos deben ser 0");
                marcarError(chkExtra, "Marca esta casilla si el jugo lleva azúcar");
            } else if (llevaAzucar && gramos <= 0) {
                error(mensajes, txtGramos, "Si el jugo lleva azúcar, indica los gramos (mayor a 0)");
            }
        }

        if (!mensajes.isEmpty()) {
            StringBuilder sb = new StringBuilder("Revisa los campos marcados en rojo:");
            for (String m : mensajes) {
                sb.append("\n• ").append(m);
            }
            mostrarMensaje(sb.toString());
            return false;
        }
        return true;
    }

    private void error(List<String> mensajes, Control control, String mensaje) {
        marcarError(control, mensaje);
        mensajes.add(mensaje);
    }

    private void marcarError(Control control, String mensaje) {
        if (!control.getStyleClass().contains(CLASE_ERROR)) {
            control.getStyleClass().add(CLASE_ERROR);
        }
        control.setTooltip(new Tooltip(mensaje));
    }

    private void quitarError(Control control) {
        control.getStyleClass().remove(CLASE_ERROR);
        control.setTooltip(null);
    }

    private List<Control> controlesDelFormulario() {
        return Arrays.asList(cmbTipoBebida, cmbSubtipo, txtDescripcion, txtVolumen, txtPrecio,
                chkExtra, txtFrutas, txtGramos);
    }

    private void limpiarErrores() {
        for (Control c : controlesDelFormulario()) {
            quitarError(c);
        }
        ocultarMensaje();
    }

    private void alCambiarCampo(Control control) {
        quitarError(control);
        for (Control c : controlesDelFormulario()) {
            if (c.getStyleClass().contains(CLASE_ERROR)) {
                return;
            }
        }
        ocultarMensaje();
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }

    private void ocultarMensaje() {
        lblMensaje.setText("");
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);
    }

    private Double leerNumero(TextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (!texto.matches("\\d+([.,]\\d+)?")) {
            return null;
        }
        return Double.valueOf(texto.replace(',', '.'));
    }

    private Integer leerEntero(TextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (!texto.matches("\\d{1,9}")) {
            return null;
        }
        return Integer.valueOf(texto);
    }

    private double numeroODefecto(Double valor, double defecto) {
        return valor == null ? defecto : valor;
    }

    private static String textoTipo(Bebida b) {
        if (b instanceof Cafe) {
            return "Café (" + ((Cafe) b).getTipoCafe() + ")";
        } else if (b instanceof Te) {
            return "Té (" + ((Te) b).getVariedad() + ")";
        } else if (b instanceof JugoNatural) {
            return "Jugo (" + ((JugoNatural) b).getFruta() + ")";
        }
        return "Otro";
    }

    private static String textoDetalle(Bebida b) {
        if (b instanceof Cafe) {
            return ((Cafe) b).isLlevaLeche() ? "Con leche" : "Sin leche";
        } else if (b instanceof Te) {
            return ((Te) b).isEsOrganico() ? "Orgánico" : "No orgánico";
        } else if (b instanceof JugoNatural) {
            JugoNatural j = (JugoNatural) b;
            String azucar = j.isLlevaAzucar()
                    ? "Con azúcar (" + formatearNumero(j.getGramosAzucar()) + " g)"
                    : "Sin azúcar";
            return azucar + " - " + j.getFrutasPorVaso() + (j.getFrutasPorVaso() == 1 ? " fruta" : " frutas");
        }
        return "";
    }

    private static String textoTemperatura(Bebida b) {
        return b.isEsFria() ? "Fría" : "Caliente";
    }

    private static String textoTamano(Bebida b) {
        double volumen = b.getVolumenMl();
        if (volumen < 250) {
            return "Pequeño";
        } else if (volumen < 400) {
            return "Mediano";
        }
        return "Grande";
    }

    private static String formatearNumero(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    private Alert crearAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(encabezado);
        alert.setContentText(mensaje);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        URL css = BebidasController.class.getResource(CSS);
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
        return alert;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        crearAlerta(tipo, titulo, null, mensaje).showAndWait();
    }

    private boolean confirmar(String titulo, String pregunta, String detalle) {
        Alert alerta = crearAlerta(Alert.AlertType.CONFIRMATION, titulo, pregunta, detalle);
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}
