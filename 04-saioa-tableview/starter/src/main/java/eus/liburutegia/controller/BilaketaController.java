package eus.liburutegia.controller;

import eus.liburutegia.Pantaila;
import eus.liburutegia.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class BilaketaController {

    @FXML private TextField testuaField;
    @FXML private ComboBox<String> generoaCombo;
    @FXML private Slider urteaSlider;
    @FXML private Label urteaLabel;
    @FXML private ToggleGroup formatuaGroup;
    @FXML private CheckBox eskuragarriCheck;
    @FXML private Label mezuaLabel;

    /**
     * FXMLan egin ezin dena: zerrendak bete eta propietateen aldaketak entzun.
     */
    @FXML
    private void initialize() {
        generoaCombo.getItems().addAll("Guztiak", "Eleberria", "Poesia", "Saiakera", "Komikia");
        generoaCombo.getSelectionModel().selectFirst();

        // Slider-ak ez du "onValueChange" atributurik: listener bat behar da.
        urteaLabel.setText(String.valueOf((int) urteaSlider.getValue()));
        urteaSlider.valueProperty().addListener((obs, zaharra, berria) ->
                urteaLabel.setText(String.valueOf(berria.intValue())));
    }

    /** "Bilatu" botoia eta testu-eremuan Enter sakatzea. */
    @FXML
    private void bilatu() {
        RadioButton formatua = (RadioButton) formatuaGroup.getSelectedToggle();

        String mezua = "Bilatzen: \"" + testuaField.getText() + "\""
                + " | " + generoaCombo.getValue()
                + " | " + (int) urteaSlider.getValue() + "-tik aurrera"
                + " | " + formatua.getText()
                + (eskuragarriCheck.isSelected() ? " | eskuragarriak" : "");
        mezuaLabel.setText(mezua);
    }

    /** "Garbitu" botoia: hasierako egoerara itzuli. */
    @FXML
    private void garbitu() {
        testuaField.clear();
        generoaCombo.getSelectionModel().selectFirst();
        urteaSlider.setValue(2000);
        formatuaGroup.selectToggle(formatuaGroup.getToggles().get(0));
        eskuragarriCheck.setSelected(false);
        mezuaLabel.setText("");
    }

    /** "Liburu berria" botoia: formulariora joan. */
    @FXML
    private void liburuBerria() {
        SceneManager.aldatu(Pantaila.FORMULARIOA);
    }

    /**
     * Beste pantaila batek deitzen du (ez FXMLak): beraz, publikoa eta @FXML gabe.
     */
    public void erakutsiMezua(String mezua) {
        mezuaLabel.setText(mezua);
    }
}
