# Git gida: saio berriak jaitsi eta lana igo

## Ideia nagusia

Proiektuak bi biltegirekin lan egiten du: irakaslearenetik **jaitsi** egiten da, eta ikaslearenera **igo**.

```mermaid
flowchart LR
    I["<b>Irakaslearen biltegia</b><br/>remote: irakaslea<br/>GitHub · saioak eta soluzioak"]
    L["<b>Ordenagailu lokala</b><br/>IntelliJ proiektua<br/>hemen egiten da lana"]
    S["<b>Ikaslearen biltegia</b><br/>remote: ikaslearen_izena<br/>GitHub · ikaslearen lana"]
    I -- "Saio hasieran:<br/>1. Fetch<br/>2. Merge irakaslea/master" --> L
    L -- "Lana amaitzean:<br/>3. Commit and Push<br/>ikaslearen_izena : master" --> S
```

Gezien noranzkoa ez da inoiz aldatzen: `irakaslea`-tik ekarri bakarrik, `ikaslearen_izena`-ra eraman bakarrik.

## 1. Behin bakarrik: bi remote-ak konfiguratu

Proiektuak bi remote izan behar ditu, izen hauekin:

| Remote-aren izena | URL | Zertarako |
| --- | --- | --- |
| `irakaslea` | https://github.com/motaegi-izarraitz/FXMLoinarriak | Saio berriak eta soluzioak **jaisteko**. Ez da inoiz hona igotzen. |
| `ikaslearen_izena` | Ikaslearen GitHub biltegiaren URLa | Ikaslearen lana **igotzeko** |

`ikaslearen_izena` idaztean, letra xeheak erabili, hutsunerik eta azentu edo ñ gabe.

IntelliJ-en:

1. **Git → Manage Remotes…** ireki.
2. Zerrendan `origin` agertzen bada, hautatu, arkatza (**Edit**) sakatu eta izena aldatu, URLaren arabera:
    - URLa ikaslearen biltegiarena bada → izena `ikaslearen_izena`.
    - URLa irakaslearena bada → `irakaslea`ren izena.
3. Falta den remote-a gehitzeko, **+** sakatu, izena eta URLa idatzi, eta **OK** sakatu.
4. Zerrendan bi lerro daudela egiaztatu: `irakaslea` eta `ikaslearen_izena`.

## 2. Saio bakoitzaren hasieran: saio berria jaitsi

Hasi aurretik, zure aldaketa guztiekin commit eginda egin (ikus 3. urratsa). Bestela, IntelliJ-ek ez du merge egiten utziko.

1. **Git → Fetch**
    - Bi remote-etako aldaketak jaisten ditu. Oraindik ez da aldaketarik ikusiko proiektuan: normala da.
2. **Git → Merge…** → zerrendan **`irakaslea/master`** aukeratu → **Merge** sakatu.
    - Orain bai: saio berriaren karpeta (eta aurreko saioaren soluzioa) proiektuan agertuko dira.

## 3. Lana amaitzean: ikaslearen biltegira igo

1. **Git → Commit…** (Ctrl+K): aldatutako fitxategiak hautatu eta mezu argi bat idatzi (adib. `3. saioa: 2. ariketa eginda`).
2. **Commit and Push…** sakatu.
3. **GARRANTZITSUA: Push leihoaren goialdean begiratu.** Hau agertu behar da:

    `master → ikaslearen_izena : master`

    - `irakaslea` agertzen bada, remote-aren izenean klik egin eta `ikaslearen_izena` aukeratu.
4. **Push** sakatu.

**Beti `ikaslearen_izena : master`, inoiz ez `irakaslea`.**

## Ohiko arazoak

| Zer gertatzen da | Zergatik | Zer egin |
| --- | --- | --- |
| Push egitean: *Permission denied* edo *403* | Push egiteko `irakaslea` aukeratu da | Push leihoan remote-a `ikaslearen_izena`-ra aldatu |
| Merge zerrendan ez da `irakaslea/master` agertzen | Ez da Fetch egin | **Git → Fetch** egin, eta gero berriro Merge |
| Merge egitean: *Your local changes would be overwritten* | Commit egin gabeko aldaketak daude | Lehenik Commit, gero Merge |
| *Conflicts* leihoa agertzen da | Ikasleak eta irakasleak fitxategi bera aldatu dute | Leihoa ez itxi eta ezer ez sakatu itsuan: irakasleari deitu |
| *refusing to merge unrelated histories* | Ikaslearen biltegia irakaslearenetik abiatu gabe sortu zen | Irakasleari deitu (behin bakarrik konpontzen da) |
