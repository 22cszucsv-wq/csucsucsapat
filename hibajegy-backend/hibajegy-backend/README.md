# Iskolai informatikai hibajegykezelő – backend

## Követelmények
- Java 17
- Maven
- Spring Boot 3.4.5

## Indítás fejlesztés közben
A projekt gyökérmappájában:

```powershell
mvn spring-boot:run
```

Ezután az alkalmazás címe: `http://localhost:8080`

## API-végpontok

### Hibajegyek lekérése
`GET /api/hibajegyek`

### Új hibajegy létrehozása
`POST /api/hibajegyek`

Fejléc: `Content-Type: application/json`

Példa törzs:

```json
{
  "helyszin": "Gépterem, 5-ös gép",
  "kategoria": "SZOFTVER",
  "leiras": "Indításkor bezárul az alkalmazás."
}
```

Sikeres válasz: `201 Created`. Az állapotot a szerver automatikusan `UJ` értékre állítja.

### Állapot módosítása
`PATCH /api/hibajegyek/{id}/allapot`

Fejléc: `Content-Type: application/json`

Példa törzs:

```json
{
  "allapot": "FOLYAMATBAN"
}
```

Csak a következő lépések engedélyezettek:
`UJ -> FOLYAMATBAN -> MEGOLDVA`

## Hibakódok
- `400 Bad Request`: hibás vagy hiányos bemenet
- `404 Not Found`: nem létező hibajegy
- `409 Conflict`: tiltott állapotváltás

A hibaválasz JSON formátumú, például:

```json
{
  "message": "Új hibajegy csak folyamatban állapotba léphet."
}
```

## Tesztek futtatása

```powershell
mvn test
```

## Futtatható JAR készítése és indítása

```powershell
mvn clean package
java -jar target/hibajegykezelo-1.0.0.jar
```

## Adattárolás
A feladatkiírásnak megfelelően az alkalmazás memóriában tárolja a hibajegyeket. Újraindításkor a saját hozzáadott hibajegyek elvesznek, a három induló minta újra létrejön.

## Fontos
A frontend fájljai később a `src/main/resources/static` mappába kerüljenek. Így a felület és az API ugyanarról a Spring Boot alkalmazásról, relatív `/api` útvonalakon működhet.
