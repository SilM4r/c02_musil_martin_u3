# PGRF1 – Úloha 3: 3D drátový model

Drátový 3D renderer v Javě (Swing). Scéna obsahuje tělesa a křivky, které jde vybírat a transformovat. Kamera se ovládá klávesnicí a myší a projekce jde přepnout mezi perspektivní a pravoúhlou.

## Obsah scény

- **Tělesa:** krychle, jehlan, kužel, válec, koule
- **Kubiky** ze 4 pevných bodů, definované maticemi: Fergusonova, Coonsova a Bézierova, konce mají v protilehlých vrcholech krychle
- **Parametrická křivka** x = t, y = t², z = t³ (neleží v rovině)
- **Osy:** X červená, Y zelená, Z modrá, bez modelovací transformace

Hrany, které leží částečně mimo zobrazovací objem, se zahazují (přísné ořezání).

## Ovládání

### Obecné

| Klávesa / myš | Akce |
|---|---|
| `M` | přepnutí ovládání kamera / těleso |
| `P` | přepnutí projekce perspektivní / pravoúhlá |
| `Tab` | výběr dalšího tělesa |
| klik na těleso | výběr tělesa (nejbližší hrana) |
| tažení myší | rozhlížení kamerou |

### Kamera (režim Kamera)

| Klávesa | Akce |
|---|---|
| `W` `S` `A` `D` | dopředu, dozadu, vlevo, vpravo |
| `Shift` / `Ctrl` | nahoru / dolů |
| `Q` / `E` | natočení doleva / doprava |
| `R` / `F` | náklon nahoru / dolů |

### Vybrané těleso (režim Těleso)

| Klávesa | Akce |
|---|---|
| `W` `S` `A` `D` | posun dopředu, dozadu, vlevo, vpravo (vůči kameře) |
| `Shift` / `Ctrl` | posun nahoru / dolů |
| `Q` / `E` | rotace kolem osy Z |
| `R` / `F` | rotace kolem osy X |
| `T` / `G` | rotace kolem osy Y |
| `+` / `-` | zvětšení / zmenšení |

Vybrané těleso se vykresluje bíle.

## Boční panel

- přepínání režimu ovládání a projekce
- výběr tělesa ze seznamu
- vytvoření nového tělesa: typ, název, barva, střed (nebo „před kamerou“) a parametry (velikost, výška, počet segmentů…)

## Spuštění

Otevřít projekt v IntelliJ IDEA a spustit `src/Main.java`.
