package cl.duoc.aulalab;

import cl.duoc.aulalab.controller.PrincipalController;
import cl.duoc.aulalab.dao.InstitucionDao;
import cl.duoc.aulalab.dao.InstitucionMySqlDao;
import cl.duoc.aulalab.dao.ReservaTallerDao;
import cl.duoc.aulalab.dao.ReservaTallerMySqlDao;
import cl.duoc.aulalab.repository.AulaLabRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        InstitucionDao institucionDao = new InstitucionMySqlDao();
        ReservaTallerDao reservaDao = new ReservaTallerMySqlDao();
        AulaLabRepository repository = new AulaLabRepository(reservaDao, institucionDao);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/aulalab/view/principal.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/aulalab/css/estilos.css").toExternalForm());

        primaryStage.setTitle("AulaLab - Gestión de Talleres Científicos");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
