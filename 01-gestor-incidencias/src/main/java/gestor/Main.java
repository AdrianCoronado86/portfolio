package gestor;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    private final EquipoDAO dao = new EquipoDAO();
    private final TableView<Equipo> tabla = new TableView<>();
    private final TextField nombre = new TextField();
    private final TextField ubicacion = new TextField();

    @Override
    public void start(Stage ventana) {
        TableColumn<Equipo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nombre()));
        TableColumn<Equipo, String> colUbicacion = new TableColumn<>("Ubicación");
        colUbicacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().ubicacion()));
        tabla.getColumns().add(colNombre);
        tabla.getColumns().add(colUbicacion);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        nombre.setPromptText("Nombre");
        ubicacion.setPromptText("Ubicación");
        limitar(nombre, 80);
        limitar(ubicacion, 80);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, equipo) -> {
            if (equipo != null) {
                nombre.setText(equipo.nombre());
                ubicacion.setText(equipo.ubicacion());
            }
        });

        Button anadir = new Button("Añadir");
        anadir.setOnAction(e -> {
            if (nombreValido()) {
                hacer(() -> dao.insertar(nombre.getText().trim(), ubicacion.getText()));
            }
        });

        Button guardar = new Button("Guardar cambios");
        guardar.setOnAction(e -> {
            Equipo sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) {
                new Alert(Alert.AlertType.WARNING, "Selecciona un equipo de la tabla.").showAndWait();
            } else if (nombreValido()) {
                hacer(() -> dao.actualizar(sel.id(), nombre.getText().trim(), ubicacion.getText()));
            }
        });

        Button borrar = new Button("Borrar");
        borrar.setOnAction(e -> {
            Equipo sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) {
                return;
            }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar " + sel.nombre() + "?");
            if (confirmacion.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
                hacer(() -> dao.borrar(sel.id()));
            }
        });

        VBox raiz = new VBox(10, tabla, new HBox(10, nombre, ubicacion), new HBox(10, anadir, guardar, borrar));
        raiz.setPadding(new Insets(15));
        IncidenciasPanel incidencias = new IncidenciasPanel();
        Tab pestanaEquipos = new Tab("Equipos", raiz);
        Tab pestanaIncidencias = new Tab("Incidencias", incidencias);
        pestanaIncidencias.setOnSelectionChanged(e -> {
            if (pestanaIncidencias.isSelected()) {
                incidencias.recargar();
            }
        });
        TabPane pestanas = new TabPane(pestanaEquipos, pestanaIncidencias);
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        ventana.setScene(new Scene(pestanas, 700, 480));
        ventana.setTitle("Gestor de incidencias");
        ventana.show();
        hacer(() -> { });
    }

    private void limitar(TextField campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= maximo ? cambio : null));
    }

    private boolean nombreValido() {
        if (nombre.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Escribe un nombre.").showAndWait();
            return false;
        }
        return true;
    }

    private interface Accion {
        void ejecutar() throws Exception;
    }

    /** Ejecuta la acción, recarga la tabla y muestra los errores. */
    private void hacer(Accion accion) {
        try {
            accion.ejecutar();
            tabla.getItems().setAll(dao.listar());
            nombre.clear();
            ubicacion.clear();
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            new Alert(Alert.AlertType.WARNING,
                    "No se puede borrar este equipo porque tiene incidencias registradas.").showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
