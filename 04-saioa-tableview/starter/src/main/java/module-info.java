module eus.liburutegia {
    requires javafx.controls;
    requires javafx.fxml;

    // BERRIA (4. saioa): JDBC (Connection, PreparedStatement, ResultSet...) JDKren beste modulu bat da.
    // Lerro hau gabe, java.sql paketeko klaseek ez dute konpilatzen.
    requires java.sql;

    exports eus.liburutegia;

    // FXMLLoaderrek isla (reflection) bidez sartu behar du @FXML eremu pribatuetara.
    opens eus.liburutegia.controller to javafx.fxml;

    // BERRIA (4. saioa): PropertyValueFactory-k (javafx.base moduluan) isla bidez deitzen ditu
    // Liburua klasearen getter-ak. Lerro hau gabe, taulako gelaxka guztiak hutsik agertzen dira.
    opens eus.liburutegia.model to javafx.base;
}
