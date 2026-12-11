# 4. saioa: TableView eta DAOa

Gaurko helburua: datu-baseko datuak taula batean erakustea. Datuak DAO batek ematen ditu (MySQL); kontrolatzaileak DAOari deitzen dio, eta emaitza `TableView` batean jartzen du.

## 1. Lehen / orain

3. saioan, "Bilatu" botoiak irizpideak testu gisa idazten zituen, besterik ez:

```java
// LEHEN: emaitzarik ez, mezu bat bakarrik
mezuaLabel.setText("Bilatzen: \"" + testuaField.getText() + "\" | " + generoaCombo.getValue() + ...);
```

Orain, irizpideak DAOari pasatzen zaizkio, eta DAOak itzultzen dituen liburuak taula batean agertzen dira:

```java
// ORAIN: DAOari deitu eta emaitza taulan jarri
List<Liburua> emaitzak = liburuDAO.bilatu(testuaField.getText(), generoaCombo.getValue(), ...);
liburuakTaula.getItems().setAll(emaitzak);
```

Datuen bidea:

```
MySQL   →   DAOa                →   kontrolatzailea          →   TableView
            SQLa hemen dago         kontrolen balioak            getItems() zerrenda aldatzean,
            List<Liburua>           DAOari pasatzen dizkio       taula eguneratzen da
            itzultzen du
```

## 2. Konexioaren datuak: pasahitza GitHubetik kanpo

Pasahitza kodean idatziz gero (`"root", "1234"`), GitHubera igotzen da, eta edonork irakur dezake. Horregatik, konexioaren datuak fitxategi bereizi batean daude, eta fitxategi hori ez da igotzen.

| Fitxategia | Edukia | GitHubera? |
|---|---|---|
| `src/main/resources/konexioa.properties.adibidea` | Datu faltsuak, eredu gisa | Bai |
| `src/main/resources/konexioa.properties` | Zure benetako datuak | **Ez** (`.gitignore`) |

Urratsak:

1. Kopiatu `konexioa.properties.adibidea` karpeta berean, eta jarri izen hau: `konexioa.properties`.
2. Idatzi zure pasahitza:
   ```properties
   url=jdbc:mysql://localhost:3306/liburutegia
   erabiltzailea=root
   pasahitza=zure_pasahitza
   ```
3. Egiaztatu `.gitignore`-k lerro hau duela:
   ```
   konexioa.properties
   ```

`Konexioa` klaseak fitxategi hori irakurtzen du (`Properties` klasearekin), eta haren datuekin irekitzen du konexioa. Fitxategia ez badago, errore-mezu batek esaten du zer egin.

**Kontuz:** `.gitignore`-k ez du kentzen **jada igota** dagoen fitxategi bat. Igo bada, exekutatu `git rm --cached src/main/resources/konexioa.properties` eta egin commit. Pasahitza Giten historian geratzen da, eta, beraz, aldatu egin behar da.

## 3. `module-info.java`: bi lerro berri

Starter-ean eginda daude. Zer egiten duten:

```java
module eus.liburutegia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;                                    // BERRIA

    exports eus.liburutegia;

    opens eus.liburutegia.controller to javafx.fxml;
    opens eus.liburutegia.model to javafx.base;           // BERRIA
}
```

| Lerroa | Zergatik | Falta bada |
|---|---|---|
| `requires java.sql;` | JDK moduluetan banatuta dago. `java.base` (String, List...) beti dago eskuragarri; JDBC (`Connection`, `PreparedStatement`...) `java.sql` moduluan dago, eta eskatu egin behar da | Konpilazio-errorea: `package java.sql is not visible` |
| `opens eus.liburutegia.model to javafx.base;` | Taulak `Liburua`-ren getter-ak deitzen ditu, baina ez kodean idatzita: izenetik abiatuta, isla (reflection) bidez. Hori `javafx.base` moduluak egiten du, eta moduluak itxita daude lehenetsiz | Gelaxkak hutsik, eta oharra kontsolan |

`opens` bigarrena ez da berria: 1. saiotik dago `opens eus.liburutegia.controller to javafx.fxml;`, arrazoi berberagatik. `FXMLLoader`-ek isla bidez betetzen ditu `@FXML` eremuak.

Driver-ak ez du lerrorik behar: `DriverManager`-ek bere kabuz aurkitzen du, URLaren hasieraren arabera (`jdbc:mysql:`).

## 4. TableView FXMLn

Adibidea: irakaslearen pantailan, ikasleen taula bat (`eus.adibidea`).

Modeloa: getter arruntak dituen klase bat.

```java
public class Ikaslea {
    private String izena;
    private String abizena;
    private String taldea;

    public Ikaslea(String izena, String abizena, String taldea) { ... }

    public String getIzena() { return izena; }
    public String getAbizena() { return abizena; }
    public String getTaldea() { return taldea; }
}
```

FXMLa: `TableView` bat, eta zutabe bakoitzean `PropertyValueFactory` bat.

```xml
<?import javafx.scene.control.TableColumn?>
<?import javafx.scene.control.TableView?>
<?import javafx.scene.control.cell.PropertyValueFactory?>

<TableView fx:id="ikasleakTaula">
    <placeholder>
        <Label text="Ez dago ikaslerik"/>          <!-- taula hutsik dagoenean -->
    </placeholder>
    <columns>
        <TableColumn text="Izena" prefWidth="150">
            <cellValueFactory><PropertyValueFactory property="izena"/></cellValueFactory>
        </TableColumn>
        <TableColumn text="Abizena" prefWidth="150">
            <cellValueFactory><PropertyValueFactory property="abizena"/></cellValueFactory>
        </TableColumn>
        <TableColumn text="Taldea" prefWidth="80">
            <cellValueFactory><PropertyValueFactory property="taldea"/></cellValueFactory>
        </TableColumn>
    </columns>
</TableView>
```

Kontrolatzailea:

```java
public class IrakasleaController {

    @FXML private TableView<Ikaslea> ikasleakTaula;   // <Ikaslea>: errenkada bakoitza Ikaslea bat

    private final IkasleaDAO ikasleaDAO = new IkasleaDAO();

    @FXML
    private void initialize() {
        ikasleakTaula.getItems().setAll(ikasleaDAO.getAll());
    }
}
```

**Errezeta: `property` eta getter-a.** `PropertyValueFactory`-k `property`-ko izena hartzen du, lehen letra maiuskula bihurtzen du, eta aurretik `get` jartzen dio. Izenak berdin-berdin bat etorri behar du.

| FXMLn | Deitzen den metodoa |
|---|---|
| `property="izena"` | `getIzena()` |
| `property="urtea"` | `getUrtea()` |
| `property="eskuragarri"` (`boolean`) | `isEskuragarri()` |
| `property="izenBurua"` | `getIzenBurua()` → ez dago → **zutabe hutsa, errorerik gabe** |

Xehetasun gehiago:
- `TableView<Ikaslea>` kontrolatzailean bakarrik idazten da: FXMLk ez du `<...>` motarik onartzen.
- Scene Builderren, `TableView`-a eta zutabeak gehi daitezke, eta haien `text`-a eta zabalera aldatu. `cellValueFactory`-a FXML fitxategian eskuz idaztea da modurik errazena.
- Zutabeen ordenak ez du zerikusirik klasearen atributuen ordenarekin.
- Taula `VBox` batean badago beste elementu batzuekin, `VBox.vgrow="ALWAYS"` atributuak geratzen den altuera guztia ematen dio: `<TableView fx:id="ikasleakTaula" VBox.vgrow="ALWAYS">`.

## 5. ObservableList: taula eta zerrenda

`getItems()`-ek taularen zerrenda itzultzen du, eta zerrenda hori `ObservableList` bat da: zerrenda arrunt bat, baina aldatzen denean abisatu egiten du. Taulak zerrenda hori "behatzen" du: zerrenda aldatzean, taula bere kabuz eguneratzen da. Ez dago `refresh()`-ik deitu beharrik.

| Kodea | Taulan |
|---|---|
| `getItems().setAll(zerrenda)` | Dena ordezkatzen da |
| `getItems().add(ikaslea)` | Errenkada bat gehitzen da amaieran |
| `getItems().remove(ikaslea)` | Errenkada hori desagertzen da |
| `getItems().clear()` | Taula hutsik (placeholder-a agertzen da) |

DAOak `List` arrunt bat itzultzen du, ez `ObservableList` bat: DAOak ez du JavaFX ezagutzen, eta beste aplikazio batean ere erabil liteke (kontsolakoan, proba batean...). `setAll()`-ek edozein `List` onartzen du.

## 6. Kontrolatzailea DAOari lotuta

Botoi baten metodoak hiru urrats ditu beti:

```java
@FXML
private void bilatu() {
    String taldea = taldeaCombo.getValue();                     // 1. kontrolen balioak irakurri
    List<Ikaslea> emaitzak = ikasleaDAO.bilatu(taldea);          // 2. DAOari deitu
    ikasleakTaula.getItems().setAll(emaitzak);                  // 3. emaitza taulan jarri
}
```

Kontrolatzaileak ez du SQLrik: kontrolen balioak DAOari pasatzen dizkio. 3. saioko bereizketa da: kontrolatzaileak nodoak ezagutzen ditu; DAOak, datu-basea.

**DAOa non sortu.** DAOa behar duen kontrolatzaile bakoitzak bere DAOa du, atributu gisa (ikus 4. ataleko adibidea): `private final IkasleaDAO ikasleaDAO = new IkasleaDAO();`. `final`: ez da inoiz beste DAO batekin ordezten.

**Formulario batetik gorde.** Urrats berdinak, baina DAOak objektu bat jasotzen du, eta ondoren beste pantaila batera itzultzen da:

```java
@FXML
private void gorde() {
    String izena = izenaField.getText().trim();                       // 1. kontrolen balioak irakurri...
    String abizena = abizenaField.getText().trim();
    if (izena.isEmpty() || abizena.isEmpty()) {                       //    ...eta egiaztatu
        mezuaLabel.setText("Errorea: izena eta abizena bete behar dira.");
        return;
    }
    ikasleaDAO.gehitu(new Ikaslea(izena, abizena, taldeaCombo.getValue()));   // 2. DAOari deitu
    SceneManager.aldatu(Pantaila.IRAKASLEA);                          // 3. zerrendara itzuli
}
```

Datu-basean zenbaki bat bada (adibidez, adina), formularioko testua zenbaki bihurtu behar da DAOari pasatu aurretik: `Integer.parseInt(testua)`.

## 7. Taularekin gehiago: hautapena, klik bikoitza eta baieztapena

**Hautatutako errenkada.** `ikasleakTaula.getSelectionModel().getSelectedItem()`. Ezer hautatu ez bada, `null` itzultzen du: egiaztatu beti erabili aurretik.

**Klik bikoitza errenkada batean.** Taulari saguaren entzule bat gehitzen zaio, `initialize()`-n. `getClickCount()`-ek klik kopurua ematen du:

```java
ikasleakTaula.setOnMouseClicked(event -> {
    Ikaslea hautatua = ikasleakTaula.getSelectionModel().getSelectedItem();
    if (event.getClickCount() == 2 && hautatua != null) {
        // ... hautatutako ikaslearekin zerbait egin
    }
});
```

**Baieztapena eskatu.** `Alert` batek leiho txiki bat irekitzen du. `showAndWait()`-ek erabiltzaileak erantzun arte itxaroten du, eta sakatutako botoia itzultzen du:

```java
Alert baieztapena = new Alert(Alert.AlertType.CONFIRMATION, "Ezabatu " + hautatua.getIzena() + "?");
if (baieztapena.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
    // ... erabiltzaileak "OK" sakatu du
}
```

`orElse(ButtonType.CANCEL)`: leihoa X-arekin ixten bada, "Utzi" balitz bezala.

**Errenkada bat kendu.** Taula zerrendari begira dagoenez (5. atala), nahikoa da objektua `getItems()`-etik kentzea.

**Formulario bera sortzeko eta aldatzeko.** Formularioak atributu bat izan dezake, editatzen ari den objektuarekin: `null` bada, objektu berria da (`gehitu`); bestela, lehendik dagoena (`eguneratu`). Objektua 3. saioko ereduarekin pasatzen da: `aldatu()`-k itzultzen duen kontrolatzaileari setter bat deituz.

## 8. Botoien kokapena: hurbiltasuna

Erabilgarritasun-printzipio bat: **elkarrekin lotuta dagoena elkarren ondoan.** Botoi bat eragiten dion edukiaren ondoan badago, erabiltzaileak ez du pentsatu behar zertarako den.

| Botoi mota | Non | Adibidea |
|---|---|---|
| Formulario edo irizpide batzuen gainean | Haien azken lerroan, eskuinean; nagusia azkena | Garbitu, Bilatu |
| Taulan hautatutako elementuaren gainean | Taularen azpian | Editatu, Ezabatu |
| Pantaila osoaren gainean (ez dago ezeri lotuta) | Goiburuan, izenburuaren ondoan | Ikasle berria |

Ekintza suntsitzaileak (Ezabatu) ekintza arruntetatik urrun: ondoan badaude, errazago sakatzen dira oker.

**Botoia eskuinera bultzatu: `Region` hutsunea.** `HBox` batean, `Region` huts batek `HBox.hgrow="ALWAYS"`-rekin leku libre guztia hartzen du, eta haren ondorengo elementuak eskuinera bultzatzen ditu:

```xml
<?import javafx.scene.layout.Region?>

<top>
    <HBox spacing="10" alignment="CENTER_LEFT">
        <Label text="Ikasleak" styleClass="izenburua"/>
        <Region HBox.hgrow="ALWAYS"/>                      <!-- hutsunea -->
        <Button text="Ikasle berria" onAction="#ikasleBerria"/>
    </HBox>
</top>
```

**Botoiak `GridPane` baten azken lerroan:** `HBox` bat, lerro eta zutabe zenbakiarekin, eskuinera lerrokatuta:

```xml
<HBox spacing="10" alignment="CENTER_RIGHT" GridPane.rowIndex="3" GridPane.columnIndex="1">
    <Button text="Garbitu" onAction="#garbitu"/>
    <Button text="Bilatu" onAction="#bilatu" styleClass="nagusia"/>
</HBox>
```

## 9. Ohiko akatsak

| Sintoma | Kausa |
|---|---|
| Zutabe bat hutsik, errorerik gabe | `property`-ko izena ez dator bat getter-arekin (letra larriak/xeheak barne), edo getter-a falta da |
| Zutabe guztiak hutsik, eta oharrak kontsolan (`Can not retrieve property...`, `javafx.base` aipatuz) | `opens eus.liburutegia.model to javafx.base;` falta da `module-info.java`-n |
| `package java.sql is not visible` | `requires java.sql;` falta da |
| `Ez da aurkitu konexioa.properties` | Fitxategia ez da sortu, beste karpeta batean dago, edo izena gaizki dago. Windowsek luzapenak ezkutatzen ditu: `konexioa.properties.txt` izan daiteke |
| `Access denied for user 'root'@'localhost'` | Pasahitza edo erabiltzailea okerrak dira `konexioa.properties`-en |
| `Communications link failure` | MySQL ez dago martxan, edo ataka (3306) ez da zuzena |
| `Unknown database 'liburutegia'` | `liburutegia.sql` ez da exekutatu |
| Taula hutsik (placeholder-a), datuak egon arren | `setAll()` ez da deitu, edo bilaketa-irizpideek ez dute ezer aurkitzen (adibidez, urtea altuegia) |
| `NullPointerException` taulan | `fx:id`-a ez dator bat kontrolatzaileko eremuaren izenarekin |
| Datu-basetik ezabatu da, baina taulan jarraitzen du | Ez da `getItems()` zerrenda aldatu (`remove`) edo berriz kargatu |
| `konexioa.properties` GitHuben agertzen da | `.gitignore`-ko lerroa geroago gehitu zen. Ikus 2. atala (`git rm --cached`) |
