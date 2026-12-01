# 2. saioa: Scene Builder

## 1. Zer da Scene Builder

FXML fitxategiak sagu bidez sortzen eta editatzen laguntzen duen tresna bat da. Eskuz idatzitako XML bera sortzen du. Gordetzean, fitxategia osorik berridazten du, eta eskuz idatzitako iruzkinak gal daitezke.

Lau gune ditu:

- **Library** (ezkerrean, goian): osagaiak. Arrastatuz eta jareginez kokatzen dira.
- **Hierarchy** (ezkerrean, behean): nodoen zuhaitza. Hemen errazagoa da nodoak hautatzea eta mugitzea.
- **Inspector** (eskuinean), hiru fitxa:
  - *Properties*: testua, CSSa...
  - *Layout*: tamaina, marjinak, GridPaneko errenkada eta zutabea...
  - *Code*: `fx:id` eta gertaerak (`On Action`...). **Hemen lotzen da FXMLa kontrolatzailearekin.**
- **Controller** (ezkerrean, behean): kontrolatzailearen klasea (`fx:controller`).

Kontrolatzailearen eskeletoa sortzen ere laguntzen du: ***View → Show Sample Controller Skeleton***. `fx:id` duten nodo guztien `@FXML` eremuak sortzen ditu. Kopiatuz eta itsatsiz gero, izen-akatsak saihesten dira.

Layout-ak eta osagai guztien FXMLa: 1. saioko gidako 6. eta 7. atalak (cheatsheet-ak).

## 2. Osagaien balioak irakurri eta berrezarri

Kontrolatzaileak osagaien balioak irakurri behar ditu (adibidez, botoi bat sakatzean) eta, batzuetan, hasierako egoerara itzuli.

| Osagaia | Balioa irakurri | Hasierako egoerara itzuli |
|---|---|---|
| `TextField` | `oharraField.getText()` | `oharraField.clear()` |
| `ComboBox<String>` | `tamainaCombo.getValue()` | `tamainaCombo.getSelectionModel().selectFirst()` |
| `Slider` | `(int) kopuruaSlider.getValue()` | `kopuruaSlider.setValue(1)` |
| `CheckBox` | `azukreaCheck.isSelected()` | `azukreaCheck.setSelected(false)` |
| `RadioButton` + `ToggleGroup` | `((RadioButton) esneaTaldea.getSelectedToggle()).getText()` | `esneaTaldea.selectToggle(esneaTaldea.getToggles().get(0))` |

**RadioButton-en kasua.** `getSelectedToggle()`-k `Toggle` bat itzultzen du, ez `RadioButton` bat. Testua lortzeko, cast bat behar da: `(RadioButton)`. Ez badago aukerarik hautatuta, `null` itzultzen du; horregatik, komeni da bat hautatuta uztea FXMLan (`selected="true"`).

**ToggleGroup FXMLan.** Taldea behin sortzen da, eta RadioButton guztiek erabiltzen dute. `ToggleGroup` ez da nodo bat (ez da pantailan ikusten); horregatik sortzen da `<fx:define>` barruan: "sortu objektu hau, baina ez gehitu interfazeari".

```xml
<fx:define>
    <ToggleGroup fx:id="esneaTaldea"/>
</fx:define>
<RadioButton text="Esnearekin" toggleGroup="$esneaTaldea" selected="true"/>   <!-- $ = lehendik dagoen taldea -->
<RadioButton text="Esnerik gabe" toggleGroup="$esneaTaldea"/>
```

Scene Builderren: RadioButton bakoitzean, *Properties → Toggle Group*, izen bera idatzita. Scene Builderrek beste modu batean idatz dezake (taldea lehen RadioButton-aren barruan, `<toggleGroup>` elementuan); biak baliokideak dira.

Kontrolatzailean: `@FXML private ToggleGroup esneaTaldea;`

## 3. `initialize()`: zertarako?

FXMLLoader-ek automatikoki deitzen dio, `@FXML` eremu guztiak bete ondoren. **Pantaila erakutsi aurretik prestatu behar dena** egiteko erabiltzen da, FXMLan idatzi ezin dena edo kodez egitea errazagoa dena:

```java
@FXML
private void initialize() {
    // 1. Zerrendak bete
    tamainaCombo.getItems().addAll("Txikia", "Ertaina", "Handia");
    tamainaCombo.getSelectionModel().selectFirst();

    // 2. Hasierako testuak
    laburpenaLabel.setText("Aukeratu eta sakatu Eskatu.");

    // 3. Hasierako egoera: botoia desgaituta
    ezeztatuButton.setDisable(true);

    // 4. Listener-ak erregistratu (ikus 4. atala)
    kopuruaSlider.valueProperty().addListener((obs, zaharra, berria) ->
            kopuruaLabel.setText(String.valueOf(berria.intValue())));
}
```

**Zergatik ez eraikitzailean:** FXMLLoader-ek lehenik kontrolatzailea sortzen du (eraikitzailea), eta gero betetzen ditu `@FXML` eremuak. Eraikitzailea exekutatzen denean, `tamainaCombo` oraindik `null` da, eta `NullPointerException` bat jaurtiko luke. `initialize()` eremuak bete ondoren exekutatzen da.

## 4. Gertaerak: bi modu

**a) FXMLko atributuak**, osagaiak zerbait *egiten* duenean. Scene Builderren: *Code → On Action*.

```xml
<Button text="Eskatu" onAction="#eskatu"/>
<TextField fx:id="oharraField" onAction="#eskatu"/>   <!-- TextField batean: Enter sakatzean -->
<CheckBox fx:id="azukreaCheck" text="Azukrea" onAction="#azukreaAldatu"/>
```

```java
@FXML
private void eskatu() {
    RadioButton esnea = (RadioButton) esneaTaldea.getSelectedToggle();
    laburpenaLabel.setText((int) kopuruaSlider.getValue() + " kafe " + tamainaCombo.getValue()
            + ", " + esnea.getText()
            + (azukreaCheck.isSelected() ? ", azukrearekin" : ""));
    ezeztatuButton.setDisable(false);
}

@FXML
private void azukreaAldatu() {
    laburpenaLabel.setText(azukreaCheck.isSelected() ? "Azukrea gehituta" : "Azukrerik gabe");
}
```

Ez daude osagai guztietan:
- Sagu- eta teklatu-gertaerak (`onMouseClicked`, `onKeyReleased`...) **osagai guztiek** dituzte.
- `onAction` **batzuek bakarrik**: `Button`, `CheckBox`, `RadioButton`, `TextField`, `ComboBox`... Ez dute `Label`-ek eta `Slider`-ek, adibidez.

Scene Builderren *Code* fitxan ikusten da osagai bakoitzak zein gertaera dituen.

**b) Listener bat `initialize()`-n**, osagaiaren *balio bat aldatzen* denean. Osagai guztiekin funtzionatzen du, guztiek baitituzte propietateak (`valueProperty()`, `textProperty()`, `selectedProperty()`...). Adibidez, Slider-ak ez du "balioa aldatu da" atributurik:

```java
kopuruaSlider.valueProperty().addListener((obs, zaharra, berria) ->
        kopuruaLabel.setText(String.valueOf(berria.intValue())));
```

Testu-eremu bat idatzi ahala:

```java
oharraField.textProperty().addListener((obs, zaharra, berria) ->
        karaktereakLabel.setText(berria.length() + " karaktere"));
```


## 5. CSSa

Web-eko CSSaren antzekoa da, bi desberdintasunekin: propietateek `-fx-` aurrizkia dute, eta fitxategia FXMLari lotzen zaio:

```xml
<stylesheets>
    <URL value="@kafea.css"/>   <!-- @ = FXMLarekiko bide erlatiboa -->
</stylesheets>
```

CSS fitxategia FXMLa dagoen `resources` karpeta berean gordetzen da. Scene Builderren: erro-nodoa hautatu → *Properties → Stylesheets* → `+`.

**Ideia nagusia: kontrolek klase bat dute automatikoki; edukiontziek ez, eta eskuz jarri behar zaie.**

Kontrol bakoitzak estilo-klase bat du lehenetsita: `Button` → `.button`, `Label` → `.label`, `TextField` → `.text-field`, `ComboBox` → `.combo-box`, `CheckBox` → `.check-box`... Edukiontziek (`BorderPane`, `GridPane`, `HBox`, `VBox`) ez dute.

Web-eko CSSan bezala, puntuak (`.`) klasea adierazten du, eta `#` ikurrak id-a.

| CSSan | FXMLan | Zeri aplikatzen zaio |
|---|---|---|
| `.button` | Ezer ez: kontrolaren klase lehenetsia da | Mota horretako kontrol guztiei |
| `.txartela` | `styleClass="txartela"` (Scene Builderren: *Properties → Style Class*) | Klase hori dutenei. Edukiontzi bati estiloa emateko modu ohikoena |
| `#laburpenaLabel` | `fx:id="laburpenaLabel"` | Osagai bakar horri |

Kasu bereziak:
- **`.root`**: eszenaren erro-nodoari automatikoki ematen zaio, edozein motatakoa izanda ere.
- **`:hover`** sasi-klasea: sagua gainean dagoenerako.
- **Kontuz:** mota bat identifikatzeko puntua behar du, web-eko CSS-an ez bezala. Adibidez, botoi guztiak: CSS: `button`, JavaFX: `.button`.

**Adibidea: `kafea.css`**

```css
/* Leiho osoa */
.root {
    -fx-font-size: 14px;
    -fx-background-color: #fdf6ec;
}

/* Botoi guztiak */
.button {
    -fx-background-color: #6f4e37;
    -fx-text-fill: white;
    -fx-background-radius: 6;
    -fx-cursor: hand;
}

.button:hover {
    -fx-background-color: #4b3326;
}

/* Klase propioa: styleClass="txartela" duen VBox bat */
.txartela {
    -fx-background-color: white;
    -fx-border-color: #d9c7b3;
    -fx-padding: 15;
    -fx-spacing: 10;
}

/* Id-a: fx:id="laburpenaLabel" */
#laburpenaLabel {
    -fx-text-fill: #6f4e37;
    -fx-font-weight: bold;
}
```

Propietate erabilienak:

| Propietatea | Zertarako | Adibidea |
|---|---|---|
| `-fx-background-color` | Atzeko kolorea | `#fdf6ec`, `white` |
| `-fx-text-fill` | Testuaren kolorea (kontroletan) | `white` |
| `-fx-font-size` | Letra-tamaina | `14px` |
| `-fx-font-weight` | Letra lodia | `bold` |
| `-fx-font-style` | Letra etzana | `italic` |
| `-fx-border-color` | Ertzaren kolorea | `#d9c7b3` |
| `-fx-background-radius` | Izkina biribilduak | `6` |
| `-fx-padding` | Barruko marjina | `15` |
| `-fx-cursor` | Saguaren kurtsorea | `hand` |

## 6. Ohiko akatsak

| Sintoma | Kausa |
|---|---|
| Scene Builderren gordetakoa ez da agertzen exekutatzean | IntelliJek ez du fitxategia berriz kargatu: *File → Reload All from Disk* |
| ComboBox-a hutsik | `initialize()`-k ez du `@FXML`, edo izena gaizki dago, eta ez zaio deitzen |
| Bi RadioButton-ak aukeratu daitezke | Ez daude `ToggleGroup` berean |
| `NullPointerException` `getSelectedToggle()` deitzean | Ez dago aukerarik hautatuta: `selected="true"` jarri behar zaio lehenengoari |
| `ClassCastException` `getSelectedToggle()` deitzean | Cast-a ez dator bat: taldean `RadioButton`-ak daude, ez beste motako osagaiak |
| CSSa ez da aplikatzen | Fitxategia ez dago FXMLaren karpeta berean, edo `-fx-` aurrizkia falta da |
| Testuaren kolorea ez da aldatzen | Web-eko `color` erabili da: JavaFXn `-fx-text-fill` |
| Scene Builderrek ez du kontrolatzailearen klasea aurkitzen | Normala da: izen osoa eskuz idazten da |
