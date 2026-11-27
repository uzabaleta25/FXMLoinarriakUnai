# 2. saioa: Scene Builder

## 1. Zer da Scene Builder

FXML fitxategiak sagu bidez sortzen eta editatzen laguntzen duen tresna bat da. Eskuz idatzitako XML bera sortzen du. Gordetzean, fitxategia osorik berridazten du, eta eskuz idatzitako iruzkinak gal daitezke.

Lau gune ditu:

- **Library** (ezkerrean, goian): osagaiak. Arrastatuz eta jareginez kokatzen dira.
- **Hierarchy** (ezkerrean, behean): nodoen zuhaitza. Hemen errazagoa da nodoak hautatzea eta mugitzea.
- **Inspector** (eskuinean), hiru fitxa:
  - *Properties*: testua, CSSa...
  - *Layout*: tamaina, marjinak, GridPaneko errenkada eta zutabea...
  - *Code*: `fx:id` eta gertaerak (`On Action`...). **Hemen lotzen da FXMLa kontroladorearekin.**
- **Controller** (ezkerrean, behean): kontroladorearen klasea (`fx:controller`).

Kontroladorearen eskeletoa sortzen ere laguntzen du: ***View → Show Sample Controller Skeleton***. `fx:id` duten nodo guztien `@FXML` eremuak sortzen ditu. Kopiatuz eta itsatsiz gero, izen-akatsak saihesten dira.

## 2. Edukiontziak (layout-ak)

| Edukiontzia | Zertarako |
|---|---|
| `BorderPane` | Leihoaren egitura orokorra: bost gune (top, bottom, left, right, center) |
| `GridPane` | Errenkadak eta zutabeak: formularioak |
| `HBox` / `VBox` | Osagaiak lerro batean, horizontalean edo bertikalean |

Xehetasunak: 1. saioko gidako 8. atala.

## 3. Osagaiak

| Osagaia | Zertarako | Zer du berezia |
|---|---|---|
| `ComboBox` | Zerrenda bateko aukera bat | Aukerak `initialize()`-n betetzen dira, kodez |
| `Slider` | Zenbaki bat tarte batean | `min`, `max`, `value` FXMLan; balioaren aldaketa listener batekin |
| `RadioButton` + `ToggleGroup` | Aukera bakarra hainbatetatik | Talde berean egon behar dute; bestela, biak aukeratu daitezke |
| `CheckBox` | Bai/ez | `isSelected()` |

Ezagutzen diren beste guztiak (`Label`, `TextField`, `Button`...) modu berean erabiltzen dira. *Library*-n gehiago daude: `DatePicker`, `Spinner`, `ListView`, `TableView`...

## 4. `initialize()`: zertarako

FXMLLoader-ek automatikoki deitzen dio, `@FXML` eremu guztiak bete ondoren. **FXMLan idatzi ezin dena** egiteko erabiltzen da. Adibidez, ComboBox bat betetzeko:

```java
@FXML
private void initialize() {
    generoaCombo.getItems().addAll("Guztiak", "Eleberria", "Poesia");
    generoaCombo.getSelectionModel().selectFirst();
}
```

**Zergatik ez eraikitzailean:** FXMLLoader-ek lehenik kontroladorea sortzen du (eraikitzailea), eta gero betetzen ditu `@FXML` eremuak. Eraikitzailea exekutatzen denean, `generoaCombo` oraindik `null` da, eta `NullPointerException` bat jaurtiko luke. `initialize()` eremuak bete ondoren exekutatzen da.

## 5. Gertaerak: bi modu

**a) FXMLko atributuak**, osagaiak zerbait *egiten* duenean. Scene Builderren: *Code → On Action*.

```xml
<Button text="Bilatu" onAction="#bilatu"/>
<TextField onAction="#bilatu"/>   <!-- TextField batean: Enter sakatzean -->
```

Ez daude osagai guztietan:
- Sagu- eta teklatu-gertaerak (`onMouseClicked`, `onKeyReleased`...) **osagai guztiek** dituzte.
- `onAction` **batzuek bakarrik**: `Button`, `CheckBox`, `RadioButton`, `TextField`, `ComboBox`... Ez dute `Label`-ek eta `Slider`-ek, adibidez.

Scene Builderren *Code* fitxan ikusten da osagai bakoitzak zein gertaera dituen.

**b) Listener bat `initialize()`-n**, osagaiaren *balio bat aldatzen* denean. Osagai guztiekin funtzionatzen du, guztiek baitituzte propietateak (`valueProperty()`, `textProperty()`, `selectedProperty()`...). Adibidez, Slider-ak ez du "balioa aldatu da" atributurik:

```java
urteaSlider.valueProperty().addListener((obs, zaharra, berria) ->
        urteaLabel.setText(String.valueOf(berria.intValue())));
```

Oraingoz, errezeta gisa hartzen da: "balio bat aldatzean zerbait egin nahi bada, honela". Aurrerago ikusiko da zergatik funtzionatzen duen.

## 6. CSSa

Web-eko CSSaren antzekoa da, bi desberdintasunekin: propietateek `-fx-` aurrizkia dute, eta fitxategia FXMLari lotzen zaio:

```xml
<stylesheets>
    <URL value="@estiloa.css"/>   <!-- @ = FXMLarekiko bide erlatiboa -->
</stylesheets>
```

`estiloa.css` FXMLa dagoen `resources` karpeta berean gordetzen da (`resources/eus/liburutegia/`).

**Ideia nagusia: kontrolek klase bat dute automatikoki; edukiontziek ez, eta eskuz jarri behar zaie.**

Kontrol bakoitzak estilo-klase bat du lehenetsita: `Button` → `.button`, `Label` → `.label`, `TextField` → `.text-field`, `ComboBox` → `.combo-box`, `CheckBox` → `.check-box`... Edukiontziek (`BorderPane`, `GridPane`, `HBox`, `VBox`) ez dute.

Web-eko CSSan bezala, puntuak (`.`) klasea adierazten du, eta `#` ikurrak id-a.

| CSSan | FXMLan | Zeri aplikatzen zaio |
|---|---|---|
| `.button` | Ezer ez: kontrolaren klase lehenetsia da | Mota horretako kontrol guztiei |
| `.nagusia` | `styleClass="nagusia"` | Klase hori dutenei. Edukiontzi bati estiloa emateko modu ohikoena |
| `#mezuaLabel` | `fx:id="mezuaLabel"` | Osagai bakar horri |

Kasu bereziak:
- **`.root`**: eszenaren erro-nodoari automatikoki ematen zaio, edozein motatakoa izanda ere.
- **`:hover`** sasi-klasea: sagua gainean dagoenerako.
- **Kontuz:** mota bat identifikatzeko puntua behar du, web-eko CSS-an ez bezala. Adibidez, botoi guztiak: CSS: `button`, JavaFX: `.button`.

## 7. Ohiko akatsak

| Sintoma | Kausa |
|---|---|
| Scene Builderren gordetakoa ez da agertzen exekutatzean | IntelliJek ez du fitxategia berriz kargatu: *File → Reload All from Disk* |
| ComboBox-a hutsik | `initialize()`-k ez du `@FXML`, edo izena gaizki dago, eta ez zaio deitzen |
| Bi RadioButton-ak aukeratu daitezke | Ez daude `ToggleGroup` berean |
| `NullPointerException` `getSelectedToggle()` deitzean | Ez dago aukerarik hautatuta: `selected="true"` jarri behar zaio lehenengoari |
| CSSa ez da aplikatzen | Fitxategia ez dago FXMLaren karpeta berean, edo `-fx-` aurrizkia falta da |
| Scene Builderrek ez du kontroladorearen klasea aurkitzen | Normala da: izen osoa eskuz idazten da |
