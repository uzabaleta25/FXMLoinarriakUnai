# 3. saioa: SceneManager-a FXMLrekin

Gaurko helburua: bi leihoen artean nabigatzea, SceneManager batek FXML fitxategiak kargatuz. Aurreko ebaluazioan SceneManager bat egin zen Java hutsean; atal honetan, FXMLrekin zer aldatzen den ikusiko da.

## 1. Lehen: aurreko ebaluazioko SceneManager-a

SceneManager-a objektu bat zen. Pantaila bakoitzerako, hiru gauza egiten zituen: kontrolatzailea sortu (DAOa eta bere burua, `this`, emanez), bista sortu, eta behar bazen datuak pasatu.

```java
public class SceneManager {
    Scene scene;

    public SceneManager(Scene scene) {
        this.scene = scene;
        showLoginView();
    }

    public void showLoginView() {
        ErabiltzaileaDAO erabiltzaileaDAO = new ErabiltzaileaDAO();
        LoginController loginController = new LoginController(this, erabiltzaileaDAO);
        LoginView loginView = new LoginView(loginController);
        scene.setRoot(loginView);
    }

    public void showIrakasleView(Erabiltzailea erabiltzailea) {
        IrakasleaView irakasleaView = new IrakasleaView(this, erabiltzailea);
        scene.setRoot(irakasleaView);
    }
}
```

## 2. Diseinu-erabakiak

FXMLrekin, bi baldintza berri daude:

1. **Bista FXML fitxategi bat da.** Ez dago `new LoginView(...)`-rik: `FXMLLoader`-ek kargatzen du.
2. **FXML bakoitzak bere kontrolatzailea du, eta `FXMLLoader`-ek sortzen du**, argumenturik gabeko eraikitzailearekin. Beraz, **ezin zaio ezer pasatu eraikitzailean**: ez `this`, ez DAOa, ez erabiltzailea. Gainera, pantaila orok du kontrolatzailea; lehen `IrakasleaView`-ak ez zuen.

Lehen eraikitzailean pasatzen ziren hiru gauzak beste modu batean iritsi behar dira. Hartutako erabakiak, bakoitza "lehen / orain" adibide batekin:

**a) Nabigatzeko (`this`) → SceneManager estatikoa.**

```java
// LEHEN: SceneManager-a eraikitzailean jasotzen zen, eta atributu batean gordetzen zen
new LoginController(this, erabiltzaileaDAO);
...
sceneManager.showIrakasleView(e);           // kontrolatzailearen barruan

// ORAIN: metodo estatikoa; ez da objekturik behar, ez da ezer jaso behar
SceneManager.aldatu(Pantaila.IRAKASLEA);    // kontrolatzailearen barruan
```

SceneManager-a objektu bat izan daiteke orain ere, baina orduan kontrolatzaileari kargatu ondoren eman beharko litzaioke, setter batekin, eta pantaila guztietan errepikatu:

```java
// Ez da horrela egingo
FXMLLoader loader = new FXMLLoader(...);
scene.setRoot(loader.load());
LoginController loginController = loader.getController();   // FXMLLoader-ek sortutako kontrolatzailea
loginController.setSceneManager(this);                      // kontrolatzaileak atributu batean gordetzen du
```

Gainera, `setSceneManager()` `initialize()`-ren ondoren iristen da. Estatikoaren desabantaila: edozein lekutatik erabil daiteke, ezkutuan, eta zailagoa da probatzeko. Aplikazio handietan, objektuak pasatzen dira, eta tresna batek automatikoki egiten du lan hori (adibidez, Spring).

**b) DAOa → kontrolatzaileak berak sortzen du**, eta atributu batean gordetzen du.

```java
// LEHEN: SceneManager-ak sortu eta eraikitzailean pasatzen zuen
ErabiltzaileaDAO erabiltzaileaDAO = new ErabiltzaileaDAO();
new LoginController(this, erabiltzaileaDAO);

// ORAIN: kontrolatzailearen atributu bat
public class LoginController {
    private final ErabiltzaileaDAO erabiltzaileaDAO = new ErabiltzaileaDAO();
}
```

**c) Datuak (erabiltzailea) → kargatu ondoren, setter batekin.** `aldatu()`-k kargatutako pantailaren kontrolatzailea itzultzen du, eta horri ematen zaizkio datuak.

```java
// LEHEN: bistaren eraikitzailean
new IrakasleaView(this, erabiltzailea);

// ORAIN: pantaila kargatu, haren kontrolatzailea jaso, eta setter-a deitu
IrakasleaController irakasleaController = SceneManager.aldatu(Pantaila.IRAKASLEA);
irakasleaController.setErabiltzailea(e);
```

**d) Pantailen izenak → enum batean.** 1. saioan ikusi zen izen bat gaizki idaztea exekuzio-errorea dela. Enum batekin, `Pantaila.LOGINN` idazteak konpilazio-errorea ematen du, eta izenak leku bakarrean daude.

```java
// Testu soila: akatsa exekutatzean agertzen da
SceneManager.aldatu("lgoin.fxml");

// Enum-a: akatsa konpilatzean agertzen da
SceneManager.aldatu(Pantaila.LOGIN);
```

Eszenari dagokionez, ez da ezer aldatzen: `App`-ek sortzen du, eta SceneManager-ak `scene.setRoot(...)` erabiltzen du, lehen bezala.

## 3. Orain: kodea FXMLrekin

Aplikazio bera, FXMLrekin. Lehenik SceneManager-a:

```java
public final class SceneManager {

    private static Scene scene;

    public static void init(Scene mainScene) {
        scene = mainScene;
    }

    public static <T> T aldatu(Pantaila pantaila) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(pantaila.getFxml()));
            scene.setRoot(loader.load());              // lehen bezala: setRoot
            return loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException("Ezin izan da kargatu: " + pantaila.getFxml(), e);
        }
    }
}
```

**`<T> T` zer den.** `aldatu()`-k kargatutako pantailaren kontrolatzailea itzultzen du, baina pantaila bakoitzak bere kontrolatzaile mota du (`LoginController`, `IrakasleaController`...). `<T> T` idazteari esker, metodo bakarrak **edozein kontrolatzaile** itzul dezake, cast-ik gabe. Bi zati ditu:

```java
public static <T> T aldatu(Pantaila pantaila)
//            ↑   ↑
//            |   itzulera-mota: metodoak T motako zerbait itzultzen du
//            mota-parametroa deklaratzen da: "T izeneko mota bat egongo da"
```

- **`<T>`** deklarazioa da, aldagai bat deklaratzea bezala: metodoari esaten dio `T` mota baten izena dela. Hori gabe, Javak `T` izeneko klase bat bilatuko luke, eta errorea emango luke.
- **`T`** (bigarrena) deklaratutako mota hori erabiltzen da, itzulera-mota gisa.
- **Nork erabakitzen du `T` zer den?** Deitzaileak, emaitza gordetzen duen aldagaiaren motaren arabera:

```java
IrakasleaController irakasleaController = SceneManager.aldatu(Pantaila.IRAKASLEA);  // T = IrakasleaController
LoginController loginController = SceneManager.aldatu(Pantaila.LOGIN);              // T = LoginController
SceneManager.aldatu(Pantaila.LOGIN);   // emaitza ez da gordetzen: datuak pasatzeko ez bada, nahikoa
```

Generikorik gabe, `Object` itzuli beharko litzateke, eta deitzaileak cast bat egin: `(IrakasleaController) SceneManager.aldatu(...)`. `FXMLLoader`-en `getController()` metodoa ere horrela definituta dago: `public <T> T getController()`.

**Kontuz:** Javak ez du egiaztatzen kontrolatzailearen mota zuzena den. Okerreko motako aldagai batean gordez gero (adibidez, `LoginController` bat `Pantaila.IRAKASLEA`-rekin), `ClassCastException` bat jaurtiko da exekuzioan.

`App` klasean, lehen bezala, eszena sortu eta SceneManager-ari pasatzen zaio:

```java
public void start(Stage stage) {
    Scene scene = new Scene(new Pane(), 520, 420);   // erro hutsa, lehen pantaila kargatu arte
    SceneManager.init(scene);
    SceneManager.aldatu(Pantaila.LOGIN);

    stage.setTitle("Aplikazioa");
    stage.setScene(scene);
    stage.show();
}
```

Bi kontrolatzaileak:

```java
public class LoginController {

    @FXML private TextField erabiltzaileaField;
    @FXML private PasswordField pasahitzaField;
    @FXML private Label mezuaLabel;

    private final ErabiltzaileaDAO erabiltzaileaDAO = new ErabiltzaileaDAO();

    @FXML
    private void sartu() {
        Erabiltzailea e = erabiltzaileaDAO.login(erabiltzaileaField.getText(),
                                                 pasahitzaField.getText());
        if (e == null) {
            mezuaLabel.setText("Datu okerrak");
            return;
        }
        IrakasleaController irakasleaController = SceneManager.aldatu(Pantaila.IRAKASLEA);  // nabigatu
        irakasleaController.setErabiltzailea(e);                                            // datuak pasatu
    }
}
```

```java
public class IrakasleaController {

    @FXML private Label ongiEtorriLabel;
    private Erabiltzailea erabiltzailea;

    // Publikoa eta @FXML gabe: beste kontrolatzaile batek deitzen du, ez FXMLak
    public void setErabiltzailea(Erabiltzailea erabiltzailea) {
        this.erabiltzailea = erabiltzailea;
        ongiEtorriLabel.setText("Kaixo, " + erabiltzailea.getIzena());
    }
}
```

(`login()` eta `getIzena()` adibide-izenak dira.)

Azkenik, pantailen zerrenda. Konstante bakoitza (`LOGIN("login.fxml")`, adibidez) eraikitzaileari dei bat da: Javak objektu horiek behin sortzen ditu, klasea kargatzean.

```java
public enum Pantaila {
    LOGIN("login.fxml"),
    IRAKASLEA("irakaslea.fxml");

    private final String fxml;

    Pantaila(String fxml) {
        this.fxml = fxml;
    }

    public String getFxml() { return fxml; }
}
```

## 4. Laburpena eta xehetasunak

| Lehen | Orain |
|---|---|
| `new LoginView(...)` | FXMLLoader-ek kargatzen du FXMLa |
| `new LoginController(this, ...)`: SceneManager-a nabigatzeko | Kontrolatzaileak ez du jaso behar: `SceneManager.aldatu(...)`, estatikoa delako |
| `new LoginController(..., erabiltzaileaDAO)`: DAOa | Kontrolatzaileak berak sortzen du, eta atributu batean gordetzen du |
| `new IrakasleaView(..., erabiltzailea)`: datuak | Kargatu ondoren, setter batekin |
| `new Scene(...)` `App`-en eta `scene.setRoot(...)` | Berdin |

> **Oroigarria: `initialize()`.** Kontrolatzailean idazten den aukerako metodoa da (`initialize` izenarekin, argumenturik gabe, eta `@FXML` `private` bada). FXMLLoader-ek deitzen dio automatikoki; ez zaio eskuz deitzen. `load()` deitzean, ordena hau da:
>
> ```
> 1. Kontrolatzailea sortu (eraikitzailea)      → @FXML eremuak oraindik null
> 2. @FXML eremuak bete (fx:id bakoitzarekin) → nodoak prest
> 3. initialize() deitu                       → hemen erabil daitezke nodoak
> 4. load()-ek itzuli
> 5. load()-en ondoko kodea (adib. setErabiltzailea)
> ```
>
> Horregatik, pantaila prestatzeko kodea (ComboBox bat bete, hasierako testua...) `initialize()`-n doa, ez eraikitzailean.

**Kontuz: datuak ez daude `initialize()`-n.** `initialize()` `load()`-aren barruan exekutatzen da, eta `setErabiltzailea()` geroago deitzen da. Beraz, `initialize()`-n `erabiltzailea` oraindik `null` da. Horregatik eguneratzen da etiketa setter-ean bertan. Hau da akatsik ohikoena FXMLrekin datuak pasatzean.

**`aldatu()`-ren `try/catch`-a:** `load()` metodoak `IOException` jaurti dezake. `aldatu()`-k bertan kudeatzen du, eta horri esker kontrolatzaileek ez dute `try/catch`-ik idatzi behar nabigatzen duten bakoitzean.


