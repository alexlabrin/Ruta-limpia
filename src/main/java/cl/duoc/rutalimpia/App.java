package cl.duoc.rutalimpia;

import cl.duoc.rutalimpia.dao.ContratanteDAO;
import cl.duoc.rutalimpia.dao.ContratanteDAOImpl;
import cl.duoc.rutalimpia.model.Contratante;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label lblEstado = new Label("Verificando conexión con MySQL...");
        lblEstado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        try {
            ContratanteDAO dao = new ContratanteDAOImpl();
            List<Contratante> contratantes = dao.listarTodos();
            lblEstado.setText("Conectado a MySQL. Contratantes registrados: " + contratantes.size());
            lblEstado.setStyle("-fx-text-fill: #1b7e3c; -fx-font-size: 14px; -fx-font-weight: bold;");
        } catch (Exception e) {
            lblEstado.setText("Error de conexión: " + e.getMessage());
            lblEstado.setStyle("-fx-text-fill: #c62828; -fx-font-size: 14px; -fx-font-weight: bold;");
        }

        VBox root = new VBox(12, new Label("RutaLimpia - Gestión de Servicios"), lblEstado);
        root.setPadding(new Insets(24));

        stage.setTitle("RutaLimpia");
        stage.setScene(new Scene(root, 480, 180));
        stage.show();
    }
}