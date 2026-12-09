package eus.liburutegia.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class LiburuFormController {
    @FXML private TextField izenburuaField;
    @FXML private TextField egileaField;
    @FXML private TextField urteaField;
    @FXML private Label mezuaLabel;

    @FXML
    private void initialize(){
        mezuaLabel.setText("Bete formularioa eta sakatu Gorde");
    }

    @FXML
    private void gorde(){
        String urtea = urteaField.getText().trim();
        if (!urtea.matches("\\d{1,4}")){
            mezuaLabel.setText("Errorea: urteak zenbakia izan behar du.");
            return;
        }
        mezuaLabel.setText("Gordeta: " + izenburuaField.getText() + "(" + egileaField.getText() + ", " + urtea + ")");
    }


}
