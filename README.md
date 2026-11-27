# Poängkollen

En svensk Android-app för viktminskning och vardagskoll byggd i **Kotlin** och **Jetpack Compose** (Material 3 med mörkt tema). Appen kombinerar näringsviktad poängberäkning, streckkodsskanning med butikskoll och träningsbonus i en offline-först-arkitektur.

---

## Funktioner

* **Näringsviktade matpoäng:** Räknar ut poäng per 100 g baserat på kalorier, mättat fett, socker, protein och fiber (belönar protein och fiber, straffar socker och mättat fett). Stöder snabbval för portioner (`50 g`, `100 g`, `150 g`, `200 g`), egen gramvikt och manuell inmatning.
* **Streckkodsläsare & Butikskoll:** Skannar livsmedel i realtid med CameraX och ML Kit mot Open Food Facts API (med prioritering av svenska produktnamn via `product_name_sv`). Öppnar ett bottom sheet för att kolla poäng i butiken *utan* att logga.
* **Offline-cache i butik:** När ett livsmedel loggas sparas produktdata lokalt i Room-databasen så att återkommande skanningar fungerar direkt även utan täckning i matbutiken.
* **Dagsmål & Veckobonus:** Håller koll på dagligt mål (standard `26 p/dag`) och flexibel veckobudget (standard `35 p/vecka`). Oanvända dagspoäng förs automatiskt över till `Veckobonus`, medan överskridna dagar dras av. Båda målen kan justeras direkt i appen.
* **Träning & bonuspoäng:** Snabbval för promenader, gympass och löpning samt kalkylator för egna förbrända kalorier (`kcal`) som adderas direkt till `Veckobonus`.
* **100 % svenskt gränssnitt:** All synlig text, felmeddelanden och etiketter hanteras centralt i `res/values/strings.xml`.

---

## Skärmdumpar

> Tips: Lägg till 3 skärmdumpar från emulatorn eller mobilen i mappen `docs/screenshots/` och uppdatera filnamnen nedan.

| Idag | Butikskoll (Skanna) | Träning |
| :---: | :---: | :---: |
| ![Idag](docs/screenshots/idag.png) | ![Butikskoll](docs/screenshots/butikskoll.png) | ![Träning](docs/screenshots/traning.png) |

---

## Arkitektur

Appen följer **MVVM** med enkelriktat dataflöde (**UDF**) och tydlig separation mellan domänlogik, datalager och gränssnitt:

* **UI-lager (`ui/`):** Stateless Jetpack Compose-skärmar (`TodayScreen`, `ScannerScreen`, `TrainingScreen`) som observerar `StateFlow` och engångshändelser (`SharedFlow`) från `PoangkollenViewModel`.
* **Domänlager (`domain/`):** Ren, ramverksoberoende Kotlin-logik i `PointsCalculator` för poängviktning, aktivitetsbonus och veckoberäkning – verifierad med lokala enhetstester.
* **Datalager (`data/`):** `PoangkollenRepository` fungerar som enda sanningskälla och kopplar ihop lokal lagring i **Room** (`cached_products`, `food_log_entries`, `activity_log_entries`, `user_budget`) med **Retrofit** mot Open Food Facts.

### Projektstruktur

```text
app/src/main/java/se/poangkollen/app/
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs (CachedProduct, FoodLog, ActivityLog, UserBudget)
│   │   ├── entity/       # Databastabeller
│   │   └── AppDatabase.kt
│   ├── remote/           # OpenFoodFactsApi, DTOs och NetworkModule
│   └── repository/       # PoangkollenRepository (offline-först)
├── domain/
│   └── PointsCalculator.kt
├── ui/
│   ├── components/       # StoreCheckBottomSheet, ManualFoodDialog, BudgetSettingsDialog
│   ├── scanner/          # BarcodeCameraPreview och ML Kit BarcodeAnalyzer
│   ├── screens/          # TodayScreen, ScannerScreen, TrainingScreen
│   ├── theme/            # Material 3 mörkt tema
│   ├── viewmodel/        # PoangkollenViewModel och UiState-modeller
│   └── PoangkollenApp.kt
├── MainActivity.kt
└── PoangkollenApplication.kt
```

---

## Teknikstack

| Område | Teknik |
| :--- | :--- |
| **Språk** | Kotlin |
| **UI & Navigering** | Jetpack Compose, Material 3 (Dark Theme), Navigation Compose |
| **Arkitektur & State** | MVVM, Coroutines, `StateFlow`, `SharedFlow` |
| **Lokal databas** | Room + KSP |
| **Nätverk & API** | Retrofit, Gson, OkHttp, Open Food Facts API v2 |
| **Kamera & Skanning** | CameraX (`camera2`, `lifecycle`, `view`), ML Kit Barcode Scanning |
| **Testning** | JUnit 4 (`PointsCalculatorTest`) |

---

## Kom igång

### Förutsättningar
* Android Studio (Ladybug eller nyare)
* Android SDK med **Min SDK 26** (Android 8.0)

### Kör projektet
1. Klona repot:
   ```bash
   git clone [https://github.com/Entz0/poangkollen-android.git](https://github.com/Entz0/poangkollen-android.git)
   ```
2. Öppna projektmappen i Android Studio och vänta på att Gradle-synkroniseringen slutförs.
3. Kör appen på en fysisk Android-enhet (rekommenderas för kameraskanning) eller emulator.
    * På emulator utan riktig streckkod kan du använda knappen **Skriv streckkod** i fliken **Skanna** (t.ex. `7310865004703`).

### Kör enhetstester
```bash
./gradlew testDebugUnitTest
```

---

## Datakälla & behörigheter

* **Produktdata:** Hämtas från [Open Food Facts](https://world.openfoodfacts.org/) under Open Database License (ODbL).
* **`CAMERA`:** Används enbart lokalt för streckkodsläsning via CameraX och ML Kit.
* **`INTERNET`:** Används för uppslag av nya streckkoder mot Open Food Facts.