package gestor;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.function.Function;

public class IncidenciasPanel extends VBox {
    private final IncidenciaDAO dao = new IncidenciaDAO();
    private final EquipoDAO equipoDao = new EquipoDAO();
    private final TableView<Incidencia> tabla = new TableView<>();
    private final ComboBox<Equipo> equipos = new ComboBox<>();
    private final TextField descripcion = new TextField();
    private final ComboBox<String> estados = new ComboBox<>();

    public IncidenciasPanel() {
        super(10);
        columna("Equipo", Incidencia::equipo);
        columna("Descripción", Incidencia::descripcion);
        columna("Estado", Incidencia::estado);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        equipos.setPromptText("Equipo");
        equipos.setConverter(new StringConverter<>() {
            @Override
            public String toString(Equipo e) {
                return e == null ? "" : e.nombre();
            }

            @Override
            public Equipo fromString(String texto) {
                return null;
            }
        });
        descripcion.setPromptText("Describe el problema");
        descripcion.setPrefWidth(300);
        descripcion.setTextFormatter(new TextFormatter<String>(c ->
                c.getControlNewText().length() <= 500 ? c : null));
        estados.getItems().addAll("ABIERTA", "EN_CURSO", "RESUELTA");
        estados.setPromptText("Nuevo estado");

        Button abrir = new Button("Abrir incidencia");
        abrir.setOnAction(e -> {
            Equipo equipo = equipos.getValue();
            if (equipo == null || descripcion.getText().isBlank()) {
                avisar("Elige un equipo y describe el problema.");
                return;
            }
            hacer(() -> {
                dao.abrir(equipo.id(), descripcion.getText().trim());
                descripcion.clear();
            });
        });

        Button cambiar = new Button("Cambiar estado");
        cambiar.setOnAction(e -> {
            Incidencia sel = tabla.getSelectionModel().getSelectedItem();
            String estado = estados.getValue();
            if (sel == null || estado == null) {
                avisar("Selecciona una incidencia y un estado.");
                return;
            }
            hacer(() -> dao.cambiarEstado(sel.id(), estado));
        });

        Button borrar = new Button("Borrar incidencia");
        borrar.setOnAction(e -> {
            Incidencia sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) {
                avisar("Selecciona una incidencia.");
                return;
            }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar esta incidencia?");
            if (confirmacion.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
                hacer(() -> dao.borrar(sel.id()));
            }
        });

        setPadding(new Insets(15));
        getChildren().addAll(tabla, new HBox(10, equipos, descripcion, abrir), new HBox(10, estados, cambiar, borrar));
    }

    private void columna(String titulo, Function<Incidencia, String> valor) {
        TableColumn<Incidencia, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        tabla.getColumns().add(col);
    }

    private void avisar(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private interface Accion {
        void ejecutar() throws Exception;
    }

    private void hacer(Accion accion) {
        try {
            accion.ejecutar();
            tabla.getItems().setAll(dao.listar());
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    /** Vuelve a leer equipos e incidencias de la base de datos. */
    public void recargar() {
        hacer(() -> equipos.getItems().setAll(equipoDao.listar()));
    }
}
