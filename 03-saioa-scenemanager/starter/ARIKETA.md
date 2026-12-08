# 3. saioa: SceneManager-a FXMLrekin

**Helburua:** bi leihoen artean nabigatzea, SceneManager batek FXML fitxategiak kargatuz.

Proiektu hau 2. saioko soluzioa da. Bi leiho ditu (`bilaketa.fxml` eta `liburu-form.fxml`), baina orain `App` klasea aldatuz bakarrik ikus daiteke bakoitza.

## Urratsak

**1. Pantailak eta SceneManager-a (15')** — `eus.liburutegia` paketean:
- `Pantaila` enum-a: balio bat pantaila bakoitzeko, FXML fitxategiaren izenarekin.
- `SceneManager` klasea:
  - `init(Scene scene)`: eszena gorde.
  - `aldatu(Pantaila pantaila)`: FXMLa kargatu eta eszenaren erroa aldatu.

**2. App (5')**
- `start()` metodoan: eszena sortu, `SceneManager`-ari pasatu eta bilaketa-pantaila erakutsi.

**3. Nabigazioa (15')**
- Bilaketa-leihoan: "Liburu berria" botoia → formularioa.
- Formularioan: "Atzera" botoia → bilaketa.

**4. Probatu eta pentsatu (10')**
- Idatzi testu bat bilaketan, joan formulariora eta itzuli. Zer gertatu da testuarekin? Zergatik?

**5. Gorde eta mezua (10')**
- Formularioan "Gorde" sakatzean, bilaketara itzuli eta bertan erakutsi "Gordeta: ..." mezua.
- Laguntza: `FXMLLoader`-en `getController()` metodoak kargatutako pantailaren kontrolatzailea itzultzen du.
