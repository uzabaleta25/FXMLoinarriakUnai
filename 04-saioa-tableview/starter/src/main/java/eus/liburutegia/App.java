package eus.liburutegia;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new Pane(), 520, 420);   // erro hutsa, lehen pantaila kargatu arte
        SceneManager.init(scene);
        SceneManager.aldatu(Pantaila.BILAKETA);

        stage.setTitle("Liburutegia");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
