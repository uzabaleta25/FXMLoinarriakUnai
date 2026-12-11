# 4. saioa: TableView + DAOa (MySQL)

**Helburua:** bilaketaren emaitzak taula batean erakustea, datu-basetik hartuta, eta formularioan gordetako liburua taula horretan agertzea.

Proiektu hau 3. saioko soluzioa da, eta gauza hauek ditu gehituta, eginda:

| Fitxategia | Zer den |
|---|---|
| `liburutegia.sql` | Datu-basea eta 15 liburu |
| `src/main/resources/konexioa.properties.adibidea` | Konexioaren datuen eredua |
| `pom.xml` | MySQLren driver-a (`mysql-connector-j`) |
| `module-info.java` | Bi lerro berri: `requires java.sql` eta `opens eus.liburutegia.model` (gidako 3. atala) |
| `model/Liburua.java` | Modeloa: datu-baseko liburu bat |
| `dao/Konexioa.java`, `dao/LiburuDAO.java` | Datu-basearekiko sarbidea. **Ez da SQLrik idatzi behar** |
| `liburu-form.fxml`, `LiburuFormController` | **Hiru eremu berri:** Generoa (`ComboBox`), Formatua (`RadioButton`-ak) eta Eskuragarri (`CheckBox`). Datu-baseko taulak sei datu ditu, eta formularioak denak eskatzen ditu orain. Eremuak eta `initialize()`-ko generoen zerrenda eginda daude; `gorde()`-k oraindik ez ditu erabiltzen |

`LiburuDAO`-ren metodoak:

```java
List<Liburua> getAll()
List<Liburua> bilatu(String testua, String generoa, int urteMin, String formatua, boolean eskuragarri)
void gehitu(Liburua liburua)
void eguneratu(Liburua liburua)   
void ezabatu(int id)              
```

## Urratsak

**0. Prestaketa (10')**
- Egiaztatu MySQL martxan dagoela, eta exekutatu `liburutegia.sql` (MySQL Workbench).
- Sortu `konexioa.properties` zure datuekin (gidako 2. atala).
- Irakurri `module-info.java`-ko bi lerro berriak, `LiburuDAO`-ren metodoen iruzkinak eta `Liburua`-ren eraikitzaileak.

**1. Diseinua (15')** — `bilaketa.fxml` eta `App`
- Irizpideen azpian, liburuen taula bat, `liburuakTaula` izenekoa. Biak erdiko gunean (`center`) daude, `VBox` baten barruan, eta taulak geratzen den altuera hartu behar du. Botoiak eta mezua oraingoz dauden lekuan geratzen dira (9. urratsean berrantolatuko dira). Bost zutabe izango ditu: Izenburua, Egilea, Urtea, Generoa eta Formatua. Zutabe bakoitzak `Liburua`-ren atributu bat erakutsi behar du (gidako 4. atala).
- Leihoa handiagoa izan behar da (720 × 640, adibidez), taula sartzeko.

**2. Taula bete (10')** — `BilaketaController`
- Gehitu sortu berri duzun taula kontrolatzailean (4. atala).
- Kontrolatzaileak `LiburuDAO` bat behar du (6. atala).
- Pantaila kargatzean, taulak datu-baseko liburu guztiak erakutsi behar ditu (4. eta 5. atalak).
- **Exekutatu:** taulan 15 liburu agertu behar dira.

**3. Bilatu (10')**
- "Bilatu" sakatzean, taulak irizpideekin bat datozen liburuak bakarrik erakutsi behar ditu. Orain arteko mezua ordeztu egiten da (1. eta 6. atalak).
- Mezuak aurkitutako liburuen kopurua erakutsi behar du: "4 liburu aurkitu dira."
- Probatu, urtea 1950era jaitsita: "atxaga" testua; "Poesia" generoa; "Digitala" formatua. (Urtea 2000n utziz gero, liburu gutxi agertzen dira: datu gehienak zaharragoak dira.)

**4. Garbitu (5')**
- Irizpideak garbitzeaz gain, taulak liburu guztiak erakutsi behar ditu berriz.

**5. Gorde (10')** — `LiburuFormController`
- "Gorde" sakatzean, liburu berria datu-basean gorde behar da, formularioko **sei datuekin**, eta bilaketara itzuli (gidako 6. atala).
- Izenburua eta egilea ezin dira hutsik egon: hala bada, errore-mezua, gorde gabe.
- Kontuan izan: urtea testu bat da formularioan, eta zenbaki osoa `Liburua`-n. Formatua bilaketa-pantailan bezala irakurtzen da (3. saioa).
- **Exekutatu:** gorde liburu bat. Taulan agertu behar da.

**6. Probatu eta pentsatu (5')**
- Idatzi testu bat bilaketan, joan formulariora, gorde liburu bat eta itzuli.
- Liburu berria taulan dago, baina bilaketako testua ez. Zergatik bata bai eta bestea ez?

**7. Ezabatu (10')** — `bilaketa.fxml` eta `BilaketaController`
- "Ezabatu" botoi bat, oraingoz beste botoien ondoan. Taulan hautatutako liburua ezabatzen du, baieztapena eskatu ondoren. Ezer hautatu ez bada, mezu bat erakusten du (gidako 7. atala).
- Datu-basetik ezabatu ondoren, liburuak taulatik ere desagertu behar du, taula datu-basetik berriz kargatu gabe. Nola? Zergatik funtzionatzen du?

**8. Editatu (10')** — `BilaketaController` eta `LiburuFormController`
- Errenkada batean klik bikoitza egitean, formularioa liburu horren datuekin irekitzen da, eta "Gorde" sakatzean liburua aldatzen da, ez da berri bat sortzen (7. atala).
- Datuak formulariora pasatzeko, 3. saioko eredua erabili.
- Formularioak jakin behar du liburu berria den ala editatzen ari den.
- Gehitu "Editatu" botoi bat ere, Ezabatu-ren ondoan. Klik bikoitzaren gauza bera egiten du hautatutako liburuarekin; ezer hautatu ez bada, mezu bat erakusten du. Klik bikoitza ez da ikusten: botoiak erakusten dio erabiltzaileari editatu daitekeela.

**9. Botoien kokapena (10')** — `bilaketa.fxml`

Orain botoi guztiak lerro berean daude, eta ez dago argi bakoitzak zeri eragiten dion. Berrantolatu, botoi bakoitza eragiten dion edukiaren ondoan egon dadin (gidako 8. atala):
- Garbitu eta Bilatu: irizpideekin batera, haien azken lerroan.
- Editatu eta Ezabatu: taularen azpian, hautatutako liburuari eragiten diotelako. Mezua ere taularen azpian, ezkerrean.
- Liburu berria: goiburuan, izenburuaren ondoan. Ez dago bilaketari ez hautapenari lotuta.
