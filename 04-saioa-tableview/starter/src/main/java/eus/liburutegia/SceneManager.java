package eus.liburutegia;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Leihoen arteko nabigazioa. Lehen bista-klaseak instantziatzen ziren;
 * orain FXML fitxategiak kargatzen dira. Eszena bakarra dago, eta erroa aldatzen da.
 */
public final class SceneManager {

    private static Scene scene;

    private SceneManager() {
        // Ez da instantziatzen: metodo estatikoak bakarrik.
    }

    /** App.start() metodoan deitu behar da, behin. */
    public static void init(Scene mainScene) {
        scene = mainScene;
    }

    /**
     * Pantaila bat kargatu eta erakusten du.
     *
     * @return pantaila berriaren kontrolatzailea, datuak pasatzeko
     */
    public static <T> T aldatu(Pantaila pantaila) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(pantaila.getFxml()));
            scene.setRoot(loader.load());
            return loader.getController();
        } catch (IOException e) {
            // load()-ek IOException jaurti dezake. Kontrolatzaileek ez dute try/catch behar izateko,
            // salbuespen ez-egiaztatu batean biltzen da.
            throw new UncheckedIOException("Ezin izan da kargatu: " + pantaila.getFxml(), e);
        }
    }
}
