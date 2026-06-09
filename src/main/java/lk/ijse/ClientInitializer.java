package lk.ijse;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientInitializer extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        int clientCount = 2;
        for (int i = 0; i < clientCount; i++) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Client.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Auction Client " + (i + 1));
            stage.show();
        }
    }
}
