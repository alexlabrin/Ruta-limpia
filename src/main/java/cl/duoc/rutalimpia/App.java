package cl.duoc.rutalimpia;

import cl.duoc.rutalimpia.controller.PrincipalController;
import cl.duoc.rutalimpia.service.RutaLimpiaService;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/cl/duoc/rutalimpia/principal.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.inicializarServicio(new RutaLimpiaService());

        Scene scene = new Scene(root, 1080, 680);
        URL cssUrl = getClass().getResource("/cl/duoc/rutalimpia/estilos.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("RutaLimpia - Gestión de Solicitudes de Limpieza");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }
}