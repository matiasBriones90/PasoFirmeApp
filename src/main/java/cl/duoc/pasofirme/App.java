package cl.duoc.pasofirme;

import cl.duoc.pasofirme.controller.MainController;
import cl.duoc.pasofirme.dao.ClienteDAOSQLite;
import cl.duoc.pasofirme.dao.ZapatillaDAOSQLite;
import cl.duoc.pasofirme.repository.ZapatillaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ZapatillaRepository repositorio = new ZapatillaRepository(new ZapatillaDAOSQLite(), new ClienteDAOSQLite());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene escena = new Scene(loader.load());
        MainController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        stage.setTitle("PasoFirme | Gestión de zapatillas");
        stage.getIcons().add(new Image(App.class.getResourceAsStream("img/icono.png")));
        stage.setScene(escena);
        stage.setMinWidth(1240);
        stage.setMinHeight(780);
        stage.show();
    }
}
