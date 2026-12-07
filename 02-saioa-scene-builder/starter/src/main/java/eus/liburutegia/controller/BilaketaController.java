package eus.liburutegia.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class BilaketaController {

    @FXML
    private RadioButton digitalaRB;

    @FXML
    private CheckBox eskuragarriCHB;

    @FXML
    private ToggleGroup formatuaGroup;

    @FXML
    private ComboBox<?> guztiakCB;

    @FXML
    private RadioButton papereanRB;

    @FXML
    private TextField testuaField;

    @FXML
    private Slider urteaSlider;

    @FXML
    private Label urteaLabel;

    private void initialize() {
        guztiakCB.getItems().addAll("Guztiak", "Eleberria", "Poesia", "Saiakera", "Komikia");
        guztiakCB.setValue("Guztiak");

        urteaLabel.setText(String.valueOf(int) urteaSlider.getValue);
    }
}


