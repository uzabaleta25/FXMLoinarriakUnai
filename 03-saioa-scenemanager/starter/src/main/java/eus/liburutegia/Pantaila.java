package eus.liburutegia;

public enum Pantaila {
    BILAKETA("bilaketa.fxml"),
    LIBURU_FORM("liburu-form.fxml");

    private final String fxml;

    Pantaila(String fxml){
        this.fxml = fxml;
    }

    public String getFxml() {
        return fxml;
    }

}
