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

    @FXML
    private void initialize() {
        guztiakCB.getItems().addAll("Guztiak", "Eleberria", "Poesia", "Saiakera", "Komikia");
        guztiakCB.setValue("Guztiak");

        urteaLabel.setText(String.valueOf(int) urteaSlider.getValue);

        urteaSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            urteaLabel.setText(String.valueOf(newVal.intValue()));
        });
    }

    @FXML
    private void bilatu() {
        String testua = testuaField.getText();
        String generoa = guztiakCB.getValue();
        int urtea = (int) urteaSlider.getValue();

        String formatua = "Edozein";
        if (papereanRB.isSelected()){
            formatua = "Paperean";
        } else if (digitalaRB.isSelected()){
            formatua = "Digitala";
        }

        String eskuragarri = eskuragarriCHB.isSelected() ? "Eskuragarri daudenak" : "Guztiak";

        mezuaLabel.setText("Bilatzen: \"" + testua + "\" | " + generoa + " | "
                + urtea + "-tik | " + formatua + " | " + eskuragarri);
    }

    @FXML
    private void garbitu() {

    }
}


