package eus.liburutegia;

/**
 * Aplikazioaren pantailak. Enum bat erabiltzen da FXML fitxategien izenak
 * leku bakarrean egoteko: izen bat gaizki idaztea konpilazio-errorea da, ez exekuziokoa.
 */
public enum Pantaila {
    BILAKETA("bilaketa.fxml"),
    FORMULARIOA("liburu-form.fxml");

    private final String fxml;

    Pantaila(String fxml) {
        this.fxml = fxml;
    }

    public String getFxml() {
        return fxml;
    }
}
