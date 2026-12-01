# 1. saioa: FXMLren sarrera

## 1. Zer da FXML

FXML **Java objektuak sortu eta konfiguratzeko modu bat da, XMLz idatzita**. Orain arte bista Java klase batean eraiki duzue (`new`, `set...`). FXMLrekin, bista bera fitxategi batean deskribatzen da, eta exekuzioan `FXMLLoader` klaseak irakurri eta objektuak sortzen ditu.

Helburua: **diseinua (zer dago non) eta logika (zer gertatzen da) bereiztea**.

- **Alde onak:** bista irakurterrazagoa da, kodetik bereizita dago, eta editore grafiko batekin (Scene Builder) egin daiteke.
- **Alde txarrak:** FXMLa eta Java izenen bidez lotzen dira, eta izen bat gaizki idaztea **exekuzio-errorea** da, ez konpilaziokoa.

## 2. Javatik FXMLra: lau arau

| Araua | Java hutsean | FXMLan |
|---|---|---|
| **Elementua = objektu bat** | `new TextField()` | `<TextField/>` |
| **Atributua = setter bat** | `button.setText("Gorde")` | `<Button text="Gorde"/>` |
| **Elementu umeak = edukiontziaren umeak** | `root.getChildren().add(label)` | `<GridPane> <Label/> </GridPane>` |
| **Atributu "estatikoak" = edukiontziaren murrizketak** | `GridPane.setRowIndex(label, 2)` | `<Label GridPane.rowIndex="2"/>` |

Bi xehetasun:

- **Balio konplexuak** (adibidez, `Insets` bat) etiketa minuskula batekin idazten dira: `<padding><Insets top="20" .../></padding>`. Hori `root.setPadding(new Insets(...))` da.
- **Inportazioak:** erabilitako klase bakoitzak bere inportazioa behar du: `<?import javafx.scene.control.Button?>`.

Kontuz `GridPane`-rekin: Javako `add(nodoa, zutabea, errenkada)` metodoan zutabea lehenik doa. FXMLan `GridPane.columnIndex` eta `GridPane.rowIndex` dira. Edukiontzi bakoitzak bere atributu estatikoak ditu: ikus 6. atala.

## 3. FXMLa eta kontrolatzailea lotzea

### 3.1 Lehen eta orain

| | Orain arte (Java hutsa) | FXMLrekin |
|---|---|---|
| Bista | Java klase bat | `.fxml` fitxategi bat |
| Nork sortzen du kontrolatzailea | SceneManager-ak: `new LoginController(...)` | `FXMLLoader`-ek, `fx:controller` irakurrita |
| Kontrolatzaileak zer jasotzen du | **Balioak**: bistak testu-eremuak irakurri eta kontrolatzailearen metodo bati pasatzen dizkio | **Nodoak**: `FXMLLoader`-ek `@FXML` eremuak betetzen ditu (injekzioa), eta kontrolatzaileak irakurtzen ditu balioak |
| Nola lotzen dira gertaerak | Bistak: `setOnAction(...)`, eta kontrolatzailearen metodo bati deitzen dio | FXMLak: `onAction="#agurtu"`, kontrolatzailearen metodo bati |

Bistak (FXMLak) badaki zein den bere kontrolatzailea. Kontrolatzaileak ez du bista sortzen: nodoak jasotzen ditu.

**Kontuz: "kontrolatzailea" ez da gauza bera bi diseinuetan.**
- *Lehen*, kontrolatzaileak **balioak** jasotzen zituen (`String`, `int`...), eta ez zekien interfazea nolakoa zen. Logika eta datuak zituen: MVCko kontrolatzailea. Horregatik zen errazagoa probatzeko, interfazerik gabe.
- *FXMLrekin*, kontrolatzaileak **nodoak** jasotzen ditu (`TextField`, `Label`...), eta bistaren parte bat bihurtzen da: lehen bistak egiten zuena egiten du (botoiak entzun, testu-eremuak irakurri), eta logika ere bai.

Bereizketa berreskuratu nahiko balitz, FXMLko kontrolatzaileak nodoak irakurri eta **balioak** beste logika-geruza bati pasa liezaioke (DAOa, zerbitzu bat):

```java
@FXML
private void agurtu() {
    agurraDAO.gorde(izenaField.getText());   // balioa, ez nodoa
}
```

### 3.2 Adibidea: agurra

Leiho txiki bat: izena idatzi, botoia sakatu, eta agurra agertzen da. Bi fitxategi daude, eta lau lotura (zenbakiak iruzkinetan).

**`agurra.fxml`** (`src/main/resources/eus/adibidea/`):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.layout.VBox?>

<!-- (1) fx:controller: erro-elementuan bakarrik, klasearen izen osoarekin -->
<VBox xmlns="http://javafx.com/javafx" xmlns:fx="http://javafx.com/fxml"
      fx:controller="eus.adibidea.controller.AgurraController"
      spacing="10">

    <Label text="Zure izena:"/>                       <!-- fx:id gabe: kontrolatzaileak ez du behar -->
    <TextField fx:id="izenaField"/>                   <!-- (2) fx:id -->
    <Button text="Agurtu" onAction="#agurtu"/>        <!-- (3) onAction -->
    <Label fx:id="agurraLabel"/>                      <!-- (2) fx:id -->
</VBox>
```

**`AgurraController.java`** (`src/main/java/eus/adibidea/controller/`):

```java
package eus.adibidea.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AgurraController {          // (1) fx:controller-en izen bera

    @FXML private TextField izenaField;  // (2) fx:id="izenaField": izen eta mota bera
    @FXML private Label agurraLabel;     // (2) fx:id="agurraLabel"

    @FXML
    private void initialize() {          // (4) automatikoki deitzen zaio, eremuak bete ondoren
        agurraLabel.setText("Idatzi zure izena.");
    }

    @FXML
    private void agurtu() {              // (3) onAction="#agurtu": izen bera, # gabe
        agurraLabel.setText("Kaixo, " + izenaField.getText() + "!");
    }
}
```

Zer gertatzen da:
- **(1)** FXMLa kargatzean, `fx:controller`-ek esaten dio FXMLLoader-i zein klasetako objektu bat sortu. Lotura hau gabe, beste hiruak ez dabiltza.
- **(2)** `fx:id` bakoitzeko, FXMLLoader-ek izen bereko `@FXML` eremuan jartzen du nodoa. Horregatik, `agurtu()`-k `izenaField.getText()` erabil dezake: eremua ez da `null`.
- **(3)** Botoia sakatzean, kontrolatzaileko `agurtu()` metodoari deitzen zaio.
- **(4)** `initialize()` behin exekutatzen da, pantaila erakutsi aurretik.

### 3.3 Lotura-arauak

| Lotura | FXMLan | Kontrolatzailean | Araua |
|---|---|---|---|
| (1) Kontrolatzailea | `fx:controller="eus.adibidea.controller.AgurraController"` | `public class AgurraController` | Erro-elementuan bakarrik; izen osoa (paketea + klasea). FXML bakoitzak kontrolatzaile bakarra |
| (2) Nodoak | `fx:id="izenaField"` | `@FXML private TextField izenaField;` | Izen berdin-berdina (maiuskulak barne) eta mota bateragarria |
| (3) Gertaerak | `onAction="#agurtu"` | `@FXML private void agurtu()` | `#` = "kontrolatzaileko metodoa". Argumenturik gabe, edo `ActionEvent` bat |
| (4) Hasiera | (ezer ez) | `@FXML private void initialize()` | Aukerakoa; izen zehatz hori, argumenturik gabe |

- **`@FXML`** behar da eremua edo metodoa `private` bada. Beti `private` + `@FXML` erabiliko dugu.
- **`fx:id` kontrolatzaileak behar dituen nodoei bakarrik.** Testu finkoko etiketek eta `onAction` duten botoiek ez dute behar.

## 4. FXMLLoader: FXMLa kargatzea

`FXMLLoader` klasea arduratzen da **FXML fitxategia kargatzeaz eta kontrolatzailearekin lotzeaz**. Bi unetan behar da:
- **Aplikazioaren hasieran**, lehen leihoa erakusteko (`App.start()`).
- **Leihoz aldatzean**: pantaila berri bakoitzak bere FXMLa kargatu behar du.

```java
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("agurra.fxml"));
        Parent root = loader.load();        // FXMLa irakurri, nodoak eta kontrolatzailea sortu, lotu
        stage.setScene(new Scene(root));
        stage.show();
    }
}
```

**`load()`-ek zer egiten duen, ordenan:**

1. FXML fitxategia irakurri eta nodo guztiak sortzen ditu.
2. `fx:controller` badago, kontrolatzailea sortzen du, **argumenturik gabeko eraikitzailearekin**.
3. `fx:id` bakoitzeko, izen bereko `@FXML` eremua betetzen du.
4. `onAction="#agurtu"` bezalako atributuak kontrolatzaileko metodoei lotzen dizkie.
5. Kontrolatzaileak `initialize()` metodoa badu, orduan deitzen dio.
6. Erro-nodoa itzultzen du.

Ondorioa: **eraikitzailean `@FXML` eremuak oraindik `null` dira**. Hasierako konfigurazioa `initialize()`-n egiten da.

**Non bilatzen du Javak fitxategia.** Konpilatzean, Mavenek `src/main/java`-ko klaseak eta `src/main/resources`-eko fitxategiak karpeta berean elkartzen ditu: `target/classes`. Han, `App.class` eta `agurra.fxml` karpeta berean geratzen dira, biak `eus/adibidea/` bidean daudelako. Horregatik errepikatzen da pakete-egitura `resources`-en.

| Kodea | Bilatzen duen fitxategia (`target/classes`-en) |
|---|---|
| `App.class.getResource("agurra.fxml")` | `eus/adibidea/agurra.fxml` (erlatiboa: `App`-en paketean) |
| `App.class.getResource("bistak/login.fxml")` | `eus/adibidea/bistak/login.fxml` (erlatiboa, azpikarpeta batekin) |
| `App.class.getResource("/eus/adibidea/agurra.fxml")` | `eus/adibidea/agurra.fxml` (absolutua: errotik) |
| `AgurraController.class.getResource("agurra.fxml")` | `eus/adibidea/controller/agurra.fxml` → **ez dago**: `null` |

- **Erlatiboa** (`/` gabe): erabilitako **klasearen paketetik** abiatzen da. Klasea aldatuz gero, bidea ere aldatzen da.
- **Absolutua** (`/` hasieran): beti errotik. Ez dio axola zein klase erabiltzen den.
- Fitxategia aurkitzen ez bada, `getResource()`-ek `null` itzultzen du, eta errorea geroago agertzen da, `load()` deitzean: `Location is not set`.

## 5. `module-info.java`: `opens`

`FXMLLoader`-ek isla (*reflection*) erabiltzen du eremu eta metodo pribatuetara sartzeko. Moduluek hori debekatzen dute, paketea irekitzen ez bada:

```java
opens eus.adibidea.controller to javafx.fxml;    // kontrolatzaileen paketea
```

Lerro hori paketea sortu ondoren gehitu: pakete hutsa irekitzeak konpilazio-errorea ematen du.

## 6. Layout-ak FXMLan (cheatsheet)

**Bi arau orokor:**
- Edukiontzi guztiek onartzen dute `padding` (barruko marjina): `<padding><Insets top="10" right="10" bottom="10" left="10"/></padding>`.
- `Edukiontzia.propietatea` atributuak (adibidez, `GridPane.rowIndex`) **umean** idazten dira, eta gurasoak bakarrik erabiltzen ditu. Gurasoa beste edukiontzi bat bada, ez du errorerik ematen, baina ez du ezer egiten.

### GridPane: errenkadak eta zutabeak

Formularioetarako. Umeak `children`-en doaz zuzenean, eta bakoitzak bere gelaxka adierazten du.

| Non | Atributua | Zertarako |
|---|---|---|
| GridPane-n | `hgap`, `vgap` | Zutabeen eta errenkaden arteko tartea |
| Umean | `GridPane.rowIndex`, `GridPane.columnIndex` | Gelaxka (0tik hasita; ez badago, 0) |
| Umean | `GridPane.columnSpan`, `GridPane.rowSpan` | Zenbat gelaxka hartzen dituen |
| Umean | `GridPane.halignment` (`LEFT`, `CENTER`, `RIGHT`) | Lerrokatzea gelaxkan |

```xml
<GridPane hgap="10" vgap="10">
    <Label text="Izenburua:" GridPane.rowIndex="0" GridPane.columnIndex="0"/>
    <TextField GridPane.rowIndex="0" GridPane.columnIndex="1"/>
    <Label fx:id="mezuaLabel" GridPane.rowIndex="1" GridPane.columnIndex="0" GridPane.columnSpan="2"/>
</GridPane>
```

### BorderPane: bost gune

Leihoaren egitura orokorrerako. Posizioa **ez da atributu bat**: umea gunearen elementuaren barruan sartzen da (`<top>`, `<bottom>`, `<left>`, `<right>`, `<center>`, minuskulaz). Java: `setTop(nodoa)`, `setCenter(nodoa)`...

**Gune bakoitzak nodo bakarra** hartzen du. Gauza bat baino gehiago jartzeko, bildu HBox, VBox edo GridPane batean.

| Non | Atributua | Zertarako |
|---|---|---|
| Umean | `BorderPane.margin` | Marjina bere gunean |
| Umean | `BorderPane.alignment` (`CENTER`, `TOP_LEFT`...) | Lerrokatzea bere gunean |

```xml
<BorderPane>
    <top>
        <Label text="Liburuak bilatu">
            <BorderPane.margin><Insets bottom="15"/></BorderPane.margin>
        </Label>
    </top>
    <center>
        <GridPane> ... </GridPane>
    </center>
    <bottom>
        <HBox> ... </HBox>
    </bottom>
</BorderPane>
```

### HBox eta VBox: lerro batean

HBox: ezkerretik eskuinera. VBox: goitik behera. Umeak `children`-en doaz zuzenean, ordenan.

| Non | Atributua | Zertarako |
|---|---|---|
| HBox/VBox-en | `spacing` | Umeen arteko tartea |
| HBox/VBox-en | `alignment` (`CENTER`, `CENTER_LEFT`, `CENTER_RIGHT`...) | Umeen lerrokatzea |
| Umean | `HBox.hgrow` / `VBox.vgrow` (`ALWAYS`, `SOMETIMES`, `NEVER`) | Hazi egin daitekeen, lekua betetzeko |
| Umean | `HBox.margin` / `VBox.margin` | Umearen marjina |

```xml
<HBox spacing="10" alignment="CENTER_RIGHT">
    <TextField HBox.hgrow="ALWAYS"/>   <!-- gainerako lekua betetzen du -->
    <Button text="Bilatu"/>
</HBox>
```

### Konbinatzea

Leiho erreal bat edukiontziak bata bestearen barruan jarriz egiten da. Adibidez:

```
BorderPane
├── top     → Label (izenburua)
├── center  → GridPane (Formularioa)
│               └── HBox (Label, TextField), HBox (RadioButton-ak)...
└── bottom  → VBox
                ├── HBox (botoiak, eskuinean)
                └── Label (mezua)
```

## 7. Osagaiak FXMLan (cheatsheet)

| Osagaia | FXMLan (adibidea) | Javan (irakurri / aldatu) | Gertaera ohikoena |
|---|---|---|---|
| `Label` | `<Label text="Izena:"/>` | `getText()`, `setText(...)` | – |
| `Button` | `<Button text="Gorde" onAction="#gorde"/>` | `setDisable(true)` | `onAction` |
| `TextField` | `<TextField promptText="Idatzi hemen"/>` | `getText()`, `setText(...)`, `clear()` | `onAction` (Enter) |
| `PasswordField` | `<PasswordField/>` | `TextField`-en berdina | `onAction` (Enter) |
| `TextArea` | `<TextArea wrapText="true" prefRowCount="4"/>` | `getText()`, `setText(...)` | – (listener bat) |
| `CheckBox` | `<CheckBox text="Bai" selected="true"/>` | `isSelected()`, `setSelected(...)` | `onAction` |
| `RadioButton` | `<RadioButton text="A" toggleGroup="$taldea"/>` | `taldea.getSelectedToggle()` | `onAction` |
| `ComboBox` | `<ComboBox fx:id="aukeraCombo"/>` | `getItems().addAll(...)` (`initialize()`-n), `getValue()` | `onAction` |
| `Slider` | `<Slider min="0" max="100" value="50"/>` | `getValue()`, `setValue(...)` | – (listener bat) |
| `DatePicker` | `<DatePicker/>` | `getValue()` → `LocalDate` | `onAction` |
| `ListView` | `<ListView fx:id="zerrenda"/>` | `getItems()`, `getSelectionModel().getSelectedItem()` | – (listener bat) |

- **"Listener bat"**: osagaiak ez du `onAction`-ik; balioaren aldaketa entzuteko metodoa `initialize()`-n definitzen da (aurrerago ikusiko da).
- **RadioButton-ak** `ToggleGroup` berean egon behar dute. Taldea behin sortzen da `<fx:define>` barruan (ez da nodo bat, ez da ikusten), eta RadioButton guztiek `$` bidez erabiltzen dute:

```xml
<fx:define>
    <ToggleGroup fx:id="taldea"/>
</fx:define>
<RadioButton text="A" toggleGroup="$taldea" selected="true"/>
<RadioButton text="B" toggleGroup="$taldea"/>
```

  Scene Builderrek beste modu batean idatz dezake (taldea lehen RadioButton-aren barruan, `<toggleGroup>` elementuan); biak baliokideak dira.

- Kontrolatzailean, eremuaren mota osagaiarena da: `@FXML private ComboBox<String> aukeraCombo;`, `@FXML private ToggleGroup taldea;`...

## 8. Ohiko akatsak

| Sintoma | Kausa |
|---|---|
| `IllegalStateException: Location is not set` | FXMLaren bidea okerra, edo fitxategia ez dago `resources`-en pakete egokian |
| `LoadException: TextField is not a valid type` | `<?import?>` falta da |
| `NullPointerException` kontrolatzailean | `fx:id` eta eremuaren izena ez datoz bat, `@FXML` falta da, edo eremua eraikitzailean erabili da |
| `LoadException: Error resolving onAction='#agurtu'` | Metodoaren izena ez dator bat, edo `@FXML` falta da |
| `IllegalAccessException` | `opens` falta da `module-info.java`-n |
| `ClassNotFoundException` | `fx:controller`-eko izena ez da osoa edo gaizki idatzita dago |

Errore bat agertzen denean, irakurri mezua osorik, `Caused by:` lerroraino. Gehienetan, izen bat ez dator bat.
