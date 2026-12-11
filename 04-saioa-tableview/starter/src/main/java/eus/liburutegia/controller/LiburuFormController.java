package eus.liburutegia.controller;

import eus.liburutegia.Pantaila;
import eus.liburutegia.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class LiburuFormController {

    @FXML private TextField izenburuaField;
    @FXML private TextField egileaField;
    @FXML private TextField urteaField;
    @FXML private Label mezuaLabel;

    // BERRIA (4. saioa, eginda): formularioko eremu berriak
    @FXML private ComboBox<String> generoaCombo;
    @FXML private ToggleGroup formatuaGroup;
    @FXML private RadioButton papereanRadio;
    @FXML private RadioButton digitalaRadio;
    @FXML private CheckBox eskuragarriCheck;

    @FXML
    private void initialize() {
        mezuaLabel.setText("Bete datuak eta sakatu Gorde.");

        // BERRIA (eginda): bilaketako generoak, "Guztiak" gabe (liburu batek genero bat du)
        generoaCombo.getItems().addAll("Eleberria", "Poesia", "Saiakera", "Komikia");
        generoaCombo.getSelectionModel().selectFirst();
    }

    @FXML
    private void gorde() {
        String urtea = urteaField.getText().trim();
        if (!urtea.matches("\\d{1,4}")) {
            mezuaLabel.setText("Errorea: urteak zenbakia izan behar du.");
            return;
        }
        // Bilaketara itzuli eta mezua erakutsi.
        // aldatu()-k pantaila berriaren kontrolatzailea itzultzen du.
        BilaketaController bilaketa = SceneManager.aldatu(Pantaila.BILAKETA);
        bilaketa.erakutsiMezua("Gordeta: " + izenburuaField.getText()
                + " (" + egileaField.getText() + ", " + urtea + ")");
    }

    /** "Atzera" botoia: gorde gabe itzuli. */
    @FXML
    private void atzera() {
        SceneManager.aldatu(Pantaila.BILAKETA);
    }
}
