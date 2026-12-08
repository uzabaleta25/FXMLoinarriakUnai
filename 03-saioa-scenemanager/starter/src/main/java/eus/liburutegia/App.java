package eus.liburutegia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // 2. saioa: bilaketa-leihoa kargatzen da. 3. saioan SceneManager-ak kudeatuko ditu bi leihoak.
        FXMLLoader loader = new FXMLLoader(App.class.getResource("bilaketa.fxml"));
        Parent root = loader.load();

        stage.setTitle("Liburutegia");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
