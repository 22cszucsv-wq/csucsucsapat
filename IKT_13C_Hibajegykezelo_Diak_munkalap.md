**DIÁK MUNKALAP   •   EGY PÉLDÁNY VIZSGAREMEKCSAPATONKÉNT** 

# **Tervező és munkamegosztási lap** 

### **Vizsgaremekcsapat neve és a gyakorló Git-tár linkje** 
Csúcs csapat, github.com/22cszucsv-wq/csucsucsapat


|**Csapattag**|**Induló szerep**|**Első feladat és határidő**|
|Szűcs Viktor|Backend fejlesztő|Spring Boot alapstruktúra modell és GET végpont összerakása (2. óra vége)|
|Záhonyi Máté|Frontend fejlesztő|HTML felület űrlap és lista megjelenítése JS fetch kéréssel (2–3. óra)|
|Máté Kevin Krisztofer|Dokumentátor és tesztelő|Tervező lap kitöltése GitHub README megírása és Postman tesztek (5–6. óra)|



## **Osztályok és feladataik** 

|**Osztály vagy interfész**<br>**Mi a feladata?**|**Melyik részt hívja?**|
|Hibajegy|Tárolja egy hibajegy adatait (id helyszin kategoria leiras allapot)||
|HibajegyRepository|A memóriában kezeli a hibajegyek listáját meg a mentést és a keresést|Hibajegy|
|HibajegyService|Ellenőrzi a beküldött mezőket (helyszín 10–200 karakteres leírás kategória) és a szabályos állapotváltást|HibajegyRepository|Fogadja a GET POST és PATCH kéréseket a /api/hibajegyek címen és visszaadja a HTTP választ|HibajegyService



## **A felület vázlata** 

Jelöljétek az új hibajegy űrlapját, a listát, az állapotváltó gombot és a hibaüzenet helyét. 

**Rajz vagy rövid vázlat** 

Legfelül van az oldal címe alatta az új hibajegy űrlapja a helyszín kategória és leírás mezőkkel meg a küldés gombbal. Az űrlap alatt kap helyet a hibaüzenet doboz ami pirossal írja ki a hibát ha valami elromlik. Legalul van a hibajegyek táblázata és minden sor végén ott az állapotváltó gomb kivéve a MEGOLDVA soroknál mert ott nem kattintható.

**Mit mutatunk meg közösen a 2. óra végén?** 

A böngésző megnyitásakor a frontend GET kéréssel lekéri a futó Spring Boot szervertől a 3 induló mintahibajegyet és kiírja őket a táblázatba.

IKT projektmunka II.  ·  13.C      4 
+**DIÁK MUNKALAP   •   5–6. PROJEKTÓRA** 

x
# **Tesztelési és hibakeresési lap** 

## **Négy kötelező JUnit-teszt** 

Írjatok négy független egységtesztet a Service osztályhoz: sikeres létrehozás UJ állapottal, hibás adat, szabályos és tiltott állapotváltás. A két hibás esetnél ellenőrizzétek, hogy a tárolt adat változatlan. 

## **Kézi tesztelés böngészővel és Postmannel** 

Írjátok be a státuszkódot vagy a felületen látott eredményt. Hiba esetén a javítás utáni eredményt is rögzítsétek. 

|**ID**|**Próba**|**Elvárt eredmény**|**Tényleges**|
|---|---|---|---|
|T1|Induló alkalmazásnál nyissátok meg<br>a weboldalt.|GET 200. Három minta látható valódi API-<br>adatból.|GET 200 megjelent mind a 3 induló minta a táblázatban|
|T2|Küldjetek be érvényes hibát az<br>űrlapon.|POST 201. Egy új UJ hibajegy jelenik meg<br>oldalfrissítés nélkül.|POST 201 a 4-es ID-jű új UJ hibajegy rögtön megjelent a lista végén frissítés nélkül|
|T3|Postmanben küldjetek be 9<br>karakteres leírást.|POST 400 és hibaüzenet JSON-ban. A lista<br>változatlan.|POST 400 visszajött a hibaüzenet JSON-ban a lista változatlan maradt|
|T4|A T2 során létrehozott jegyet<br>léptessétek kétszer az oldalon.|Két PATCH 200. A lista előbb FOLYAMATBAN,<br>majd MEGOLDVA állapotot mutat.|Két PATCH 200 először FOLYAMATBAN lett aztán MEGOLDVA és eltűnt az aktív gomb|
|T5|Postmanben egy UJ jegyhez<br>küldjetek MEGOLDVA állapotot.|PATCH 409 és hibaüzenet JSON-ban. A jegy<br>UJ marad.|PATCH 409 visszajött a tiltott állapotváltás JSON üzenet a jegy UJ maradt|
|T6|Érvényes állapottal kérjetek<br>módosítást egy nem létező<br>azonosítóra.|PATCH 404 és hibaüzenet JSON-ban. A lista<br>változatlan.|PATCH 404 nem található JSON hibaüzenet a lista nem változott|
|T7|Töltsetek ki érvényes űrlapot.<br>Állítsátok le a szervert, majd a<br>nyitva maradt oldalon próbáljatok<br>menteni.|A felület jelzi, hogy a szerver nem érhető el.<br>A beírt adatok megmaradnak.|Elsőre csak konzolhiba volt javítás után kiírta az oldal hogy nem érhető el a szerver és a mezők tartalma is megmaradt|
|T8|Nyissatok meg egy UJ jegyet két<br>lapon. Léptessétek az első lapon,<br>majd frissítés nélkül próbáljátok<br>ugyanezt a másodikon.|A második PATCH 409. A felületen<br>megjelenik a szerver üzenete.|Második lapon PATCH 409 jött vissza és megjelent a felületen a szerver hibaüzenete|



**Egy megtalált hiba és a javítás újrapróbálásának eredménye** 

A T7-es próbánál amikor leállítottuk a szervert az oldal nem írt ki semmit a felületre csak a böngésző konzoljában dobott hibát. A JS kódban a fetch hívás után beraktunk egy catch ágat ami ilyenkor kiírja hogy a szerver nem érhető el és nem törli ki az űrlap mezőit. Újrapróbálásnál rendesen megjelent a hibaüzenet és a beírt szöveg is megmaradt.

**Melyik kódrészt tettétek olvashatóbbá? Melyik teszt igazolja a működését?** 

A HibajegyService osztályban az állapotváltást ellenőrző if-else részt bontottuk szét tisztábban hogy külön látszódjon az UJ → FOLYAMATBAN meg a FOLYAMATBAN → MEGOLDVA lépés ne legyen összezsúfolva. A működését a T4 T5 és T8 kézi tesztek mellett az állapotváltós JUnit tesztek igazolják.

IKT projektmunka II.  ·  13.C      5 

