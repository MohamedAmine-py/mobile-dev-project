# GarageManager

**GarageManager** is an Android application (French UI) built for managing an automotive repair garage: tracking clients, their vehicles, and mechanical repair interventions with local SQLite persistence.

---

## 1. Overview & Tech Stack

- **Package:** `com.emsi.garagemanager` (`applicationId`: `com.emsi.garagemanager`)
- **Language:** Java (Java 11 source/target compatibility; no Kotlin or Jetpack Compose)
- **UI:** XML layouts with `AppCompat` (`1.7.1`), `Material` (`1.10.0`), and `ConstraintLayout` (`2.1.4`) using `Theme.MaterialComponents.Light.DarkActionBar`
- **Database:** Local SQLite via `android.database.sqlite.SQLiteOpenHelper` (no Room)
- **Android SDK (`app/build.gradle.kts`):**
  - `minSdk`: `24`
  - `compileSdk`: `37`
  - `targetSdk`: `37`
- **Build System:** Gradle `9.6.0` / Android Gradle Plugin `9.5.3` (`libs.versions.toml`)

---

## 2. Login Credentials (Testing)

Hard-coded test credentials in `LoginActivity.java`:

- **Username:** `admin`
- **Password:** `1234`

This is the administrator. Employee accounts are created in the **Employés** screen; their passwords are stored hashed (`PasswordUtil`).

| Role | Screens |
| :--- | :--- |
| Administrateur | Everything |
| Mécanicien | Own repairs (use / return parts), stock (read only) |
| Vendeur | Stock and its own sales |
| Assistant | Clients and repairs (no deletion) |

The signed-in user is kept in `Session` (`SharedPreferences`). Each screen calls `Session.checkAccess(...)` in `onCreate` and closes if the role is not allowed.

---

## 3. Screen-by-Screen Feature List

All 16 activities are declared in `app/src/main/AndroidManifest.xml` and display a French title in the ActionBar.

**Back arrow:** every screen except `SplashActivity`, `LoginActivity`, and `HomeActivity` shows a back arrow in the ActionBar, which closes the screen with `finish()`.

**UI improvements:** consistent spacing, cards, and button colors on all screens; icons and colored counters on the home screen; colored status badges in the repair list; centered empty-list messages; a two-column landscape layout for `ClientDetailActivity` (`layout-land/`), and scrollable dialogs.

**Manifest permissions:** `INTERNET` and `ACCESS_NETWORK_STATE` (car brands API), `POST_NOTIFICATIONS` (requested at runtime by `HomeActivity` on Android 13+). The dial button and the PDF export need no permission.

### 1. `SplashActivity` (`activity_splash.xml`)
- **Purpose:** Launch/splash screen (`MAIN` / `LAUNCHER` activity). Displays the garage logo (`ic_garage`), app name (`GarageManager`), and subtitle inside a `ConstraintLayout` + `FrameLayout` card. Uses a `Handler` (`Looper.getMainLooper()`) to navigate to `LoginActivity` after `2000` ms and calls `finish()`.
- **Widgets:** `ConstraintLayout`, `FrameLayout`, `ImageView`, `TextView`.
- **Intent Extras:**
  - *Receives:* None.
  - *Sends:* Launches `LoginActivity` (no extras).

### 2. `LoginActivity` (`activity_login.xml`)
- **Purpose:** Authenticates the user against `VALID_USERNAME` (`"admin"`) and `VALID_PASSWORD` (`"1234"`). Validates empty inputs with `EditText.setError(...)` and shows a `Toast` for invalid credentials. On success, opens `HomeActivity` and calls `finish()`.
- **Widgets:** `ScrollView`, `LinearLayout`, `ImageView`, `TextView`, `EditText` (`etUsername`, `etPassword`), `AppCompatButton` (`btnLogin`).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends to `HomeActivity`:* `"username"` (`String`).

### 3. `HomeActivity` (`activity_home.xml`, `menu_home.xml`)
- **Purpose:** Main dashboard ("Tableau de bord"). Greets the logged-in user, displays live intervention counters (`Aujourd'hui`, `En cours`, `Terminées`) recomputed from SQLite in `onResume()`, provides quick-access buttons to clients, repairs, and statistics, requests the `POST_NOTIFICATIONS` runtime permission on Android 13+ (API 33+; if refused, the app keeps working without notifications), logs lifecycle callbacks (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`) via `Log.d("HomeActivity", ...)`, and provides an options menu with **À propos** and **Déconnexion** (clears back stack and returns to `LoginActivity`).
- **Widgets:** `ScrollView`, `LinearLayout`, `TableLayout`, `TableRow`, `ImageView`, `TextView`, `AppCompatButton` (`btnClients`, `btnRepairs`, `btnStatistics`), Options Menu (`menu_home.xml`), `AlertDialog` (About info & Logout confirmation).
- **Intent Extras:**
  - *Receives:* `"username"` (`String`, falls back to `"Utilisateur"` if missing/empty).
  - *Sends:* Launches `ClientListActivity`, `RepairListActivity`, or `StatisticsActivity` (no extras); on logout, launches `LoginActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`.

### 4. `ClientListActivity` (`activity_client_list.xml`, `list_item_card.xml`, `dialog_client.xml`)
- **Purpose:** Displays all clients from SQLite sorted alphabetically, with real-time name filtering via `TextWatcher` + `DatabaseHelper.searchClients(...)` and `notifyDataSetChanged()`. Reloads in `onResume()`. Includes an **Ajouter un client** button opening a validated `AlertDialog` form (`name`, `phone`) that inserts a new client into SQLite.
- **Widgets:** `LinearLayout`, `FrameLayout`, `EditText` (`etSearchClient`), `ListView` (`lvClients` with `ArrayAdapter<Client>` and empty view `tvEmptyClients`), `AppCompatButton` (`btnAddClient`), `AlertDialog` (`dialog_client.xml`).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends to `ClientDetailActivity`:* `"client_id"` (`long`).

### 5. `ClientDetailActivity` (`activity_client_detail.xml`, `dialog_client.xml`, `dialog_vehicle.xml`, `menu_client_detail.xml`)
- **Purpose:** Displays the selected client's name, phone, and list of registered vehicles from SQLite. Tapping a vehicle preselects it (`selectedVehicleId`). Includes an **Appeler** button (implicit `Intent.ACTION_DIAL` opening the dialer with the client's number; a `Toast` is shown if no dialer app exists), an **Ajouter un véhicule** button (validated `AlertDialog` for `brand`, `model`, `plate`), a **Nouvelle intervention** button (checks that the client has at least one vehicle), and an options menu to **Modifier le client** (`AlertDialog` updating client + synced repair `client_name`) or **Supprimer le client** (`AlertDialog` confirmation deleting the client, vehicles, and repairs). Reloads in `onResume()`.
- **Car brands (REST API):** When the vehicle dialog opens, the brands are downloaded from the NHTSA vPIC API (`GetMakesForVehicleType/car`) with `HttpURLConnection` (8 s connect and read timeouts) in a background `Thread`, while a `ProgressBar` (`pbBrands`) is visible. The JSON is parsed with `org.json`, duplicates are removed and the list is sorted (`TreeSet`), then the UI is updated with `runOnUiThread`. Without a network (`ConnectivityManager`), or on a timeout, HTTP error, or invalid JSON, a French `Toast` is shown and the local list `default_brands` (`strings.xml`, 22 brands) is used. A successful download is kept in a static field, so it happens once per app run. The API is American: some brands (e.g. Dacia, Citroën) are missing from it, but any brand can be typed freely.
- **Widgets:** `LinearLayout`, `FrameLayout`, `TextView`, `ListView` (`lvVehicles` with `ArrayAdapter<Vehicle>` and empty view `tvEmptyVehicles`), `AppCompatButton` (`btnCallClient`, `btnAddVehicle`, `btnNewRepair`), `AutoCompleteTextView` (`etDialogVehicleBrand` with `ArrayAdapter<String>`), `ProgressBar` (`pbBrands`), Options Menu (`menu_client_detail.xml`), `AlertDialog` (`dialog_client.xml`, `dialog_vehicle.xml`, delete confirmation).
- **Intent Extras:**
  - *Receives:* `"client_id"` (`long`).
  - *Sends to `AddRepairActivity`:* `"client_id"` (`long`), and optionally `"vehicle_id"` (`long`) if a vehicle was tapped.
  - *Implicit Intent:* `Intent.ACTION_DIAL` with `tel:<client phone>` (no extras).

### 6. `AddRepairActivity` (`activity_add_repair.xml`)
- **Purpose:** Form to create a new repair intervention for a client. Pre-fills the client's vehicles in a `Spinner` (selecting `"vehicle_id"` if passed), lets the user choose a service type (`Vidange`, `Freins`, `Pneus`, `Diagnostic`), replaced parts (`Filtre à huile`, `Plaquettes`, `Batterie`, `Courroie`), date (`DatePickerDialog`), optional time (`TimePickerDialog`), and optional description. Validates that service type and date are provided, inserts the `Repair` with status `"En cours"` into SQLite, shows a `Toast`, navigates to `RepairListActivity`, and calls `finish()`.
- **Widgets:** `ScrollView`, `LinearLayout`, `TableLayout`, `TableRow`, `TextView`, `Spinner` (`spinnerVehicle` with `ArrayAdapter<Vehicle>`), `RadioGroup` / `RadioButton` (`rgServiceType`), `CheckBox` (`cbOilFilter`, `cbBrakePads`, `cbBattery`, `cbBelt`), `EditText` (`etDate`, `etTime`, `etDescription`), `DatePickerDialog`, `TimePickerDialog`, `AppCompatButton` (`btnSaveRepair`).
- **Intent Extras:**
  - *Receives:* `"client_id"` (`long`), optional `"vehicle_id"` (`long`).
  - *Sends:* Launches `RepairListActivity` with `FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` (no extras).

### 7. `RepairListActivity` (`activity_repair_list.xml`, `list_item_repair.xml`, `menu_repair_popup.xml`, `menu_repair_list.xml`)
- **Purpose:** Displays all repairs from SQLite, filterable by status (`Tous`, `En cours`, `Terminée`) via a `Spinner`. Reloads in `onResume()` and updates via `notifyDataSetChanged()`. Short-clicking a row opens `RepairDetailActivity`. Long-clicking a row or tapping its overflow icon (`ivRepairMenu`) opens a `PopupMenu` with **Modifier** (opens `RepairDetailActivity`), **Terminer** (sets status to `"Terminée"` in SQLite and sends the `ACTION_REPAIR_COMPLETED` broadcast), and **Supprimer** (`AlertDialog` confirmation then deletes from SQLite). Also has an options menu with **Nouvelle intervention** (`ClientListActivity`) and **Accueil** (`HomeActivity`). Registers `RepairCompletedReceiver` in `onStart()` and unregisters it in `onStop()`.
- **Widgets:** `LinearLayout`, `FrameLayout`, `Spinner` (`spinnerStatusFilter`), `ListView` (`lvRepairs` with custom `RepairAdapter extends ArrayAdapter<Repair>` and empty view `tvEmptyRepairs`), `ImageView` (`ivRepairMenu`), `PopupMenu` (`menu_repair_popup.xml`), Options Menu (`menu_repair_list.xml`), `AlertDialog` (delete confirmation).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends to `RepairDetailActivity`:* `"repair_id"` (`long`), `"vehicle"` (`String`), `"type"` (`String`), `"date"` (`String`), `"status"` (`String`).
  - *Sends via Options Menu:* Launches `ClientListActivity` or `HomeActivity` (`FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP`).
  - *Broadcast (`ACTION_REPAIR_COMPLETED`):* `"vehicle_label"` (`String`), `"client_name"` (`String`).

### 8. `RepairDetailActivity` (`activity_repair_detail.xml`)
- **Purpose:** Loads a repair by `"repair_id"` from SQLite and displays all fields (`vehicleLabel`, `clientName`, `serviceType`, `parts`, `date` + `time`, `description`, `status`). Allows marking the repair as `"Terminée"` (disabled if already completed; also sends the `ACTION_REPAIR_COMPLETED` broadcast), exporting it to PDF, deleting it (with `AlertDialog` confirmation), or returning to the list (`finish()`). Registers `RepairCompletedReceiver` in `onStart()` and unregisters it in `onStop()`.
- **PDF export:** **Exporter en PDF** creates a single A4 page (595x842) with `PdfDocument`, `Canvas`, and `Paint`, and saves it as `repair_<id>.pdf` in `getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)`. A `Toast` shows the file path or an error. Long text is wrapped, but text longer than one page is cut off.
- **Widgets:** `ScrollView`, `LinearLayout`, `TextView`, `AppCompatButton` (`btnMarkCompleted`, `btnExportPdf`, `btnDeleteRepair`, `btnBack`), `AlertDialog` (delete confirmation).
- **Intent Extras:**
  - *Receives:* `"repair_id"` (`long`) — also passed `"vehicle"`, `"type"`, `"date"`, `"status"` from `RepairListActivity`, though `RepairDetailActivity` reads the full record from SQLite using `"repair_id"`.
  - *Sends:* No activity Intent (calls `finish()` back to `RepairListActivity`).
  - *Broadcast (`ACTION_REPAIR_COMPLETED`):* `"vehicle_label"` (`String`), `"client_name"` (`String`).

### 9. `StatisticsActivity` (`activity_statistics.xml`)
- **Purpose:** Shows the total, completed, and in-progress repairs, the percentage of completed repairs, and the number of repairs per service type (`Vidange`, `Freins`, `Pneus`, `Diagnostic`, plus `Autres` for any other service name). Shows a French message if there are no repairs.
- **Widgets:** `ScrollView`, `LinearLayout`, `TextView`, horizontal `ProgressBar` (`pbCompleted`).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends:* None.

### 10. Stock: `StockActivity`, `PartDetailActivity`, `PartFormActivity`, `StockHistoryActivity`
- **Purpose:** Stock summary (references, quantity, value, out of stock, low stock), search by name or SKU, category filter, sorting, and add / edit / delete of parts. A quantity only changes through a movement (`Entrée`, `Vente`, `Sortie`, `Ajustement`, `Retour`) recorded with date, employee, and reason. A negative stock is refused, and an alert is shown when the minimum is reached.
- **Repairs:** `RepairDetailActivity` can assign a mechanic, use a part (removed from the stock), or return it. Changing or deleting a repair never removes parts a second time.

### 11. Employees: `EmployeeListActivity`, `EmployeeDetailActivity`, `EmployeeFormActivity`
- **Purpose:** Employee counts, search, filters by role and status, add / edit / delete, optional login account, and the activity of each employee (assigned repairs and stock movements). Administrator only.

### `RepairCompletedReceiver` (`BroadcastReceiver`, no layout)
- **Purpose:** Receives `com.emsi.garagemanager.ACTION_REPAIR_COMPLETED` and shows a "Véhicule prêt" notification with the vehicle and client name (`NotificationCompat`, with a `NotificationChannel` on API 26+). The broadcast is limited to the app with `setPackage(...)`, and the receiver is registered in code with `ContextCompat.RECEIVER_NOT_EXPORTED`, so it is not declared in the manifest.
- **Intent Extras:**
  - *Receives:* `"vehicle_label"` (`String`), `"client_name"` (`String`).

---

## 4. Navigation Flow

```text
SplashActivity (2s delay)
   └─► LoginActivity (admin / 1234)
          └─► HomeActivity ("username")
                 ├── [Menu: Déconnexion] ──────────────────────► LoginActivity (clear task)
                 ├── [Button: Clients] ──► ClientListActivity
                 │                            └─► ClientDetailActivity ("client_id")
                 │                                   ├── [Button: Appeler] ──► Phone dialer (ACTION_DIAL)
                 │                                   └─► AddRepairActivity ("client_id", optional "vehicle_id")
                 │                                          └─► RepairListActivity (CLEAR_TOP | SINGLE_TOP)
                 ├── [Button: Stock] ──► StockActivity ──► PartDetailActivity / PartFormActivity / StockHistoryActivity
                 ├── [Button: Employés] ──► EmployeeListActivity ──► EmployeeDetailActivity / EmployeeFormActivity
                 ├── [Button: Statistiques] ──► StatisticsActivity
                 └── [Button: Interventions] ──► RepairListActivity
                                                    ├── [Menu: Nouvelle intervention] ──► ClientListActivity
                                                    ├── [Menu: Accueil] ────────────────► HomeActivity (CLEAR_TOP | SINGLE_TOP)
                                                    └── [Click / Popup: Modifier] ──────► RepairDetailActivity ("repair_id", ...)

"Terminer" / "Marquer comme terminée" ──► broadcast ACTION_REPAIR_COMPLETED ──► RepairCompletedReceiver ──► notification
```

---

## 5. Database (`DatabaseHelper`)

Database file: `garagemanager.db` (`DATABASE_VERSION = 2`), foreign key constraints enabled via `db.setForeignKeyConstraintsEnabled(true)` in `onConfigure(...)`.

**Version 2** adds 3 tables (`employees`, `parts`, `stock_movements`) and the optional column `repairs.mechanic_id`. `onUpgrade` only adds them, so existing data is kept. `DatabaseHelper.addMovement(...)` is the only method that changes a quantity; it uses a transaction. Seed data is only inserted on a fresh install, and the new tables start empty.

### Tables & Columns

1. **`clients`**
   - `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
   - `name` (`TEXT NOT NULL`)
   - `phone` (`TEXT NOT NULL`)
2. **`vehicles`**
   - `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
   - `client_id` (`INTEGER NOT NULL`, `FOREIGN KEY(client_id) REFERENCES clients(id) ON DELETE CASCADE`)
   - `brand` (`TEXT NOT NULL`)
   - `model` (`TEXT NOT NULL`)
   - `plate` (`TEXT NOT NULL`)
3. **`repairs`**
   - `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
   - `client_id` (`INTEGER NOT NULL`, `FOREIGN KEY(client_id) REFERENCES clients(id) ON DELETE CASCADE`)
   - `vehicle_label` (`TEXT NOT NULL`)
   - `client_name` (`TEXT NOT NULL`)
   - `service_type` (`TEXT NOT NULL`)
   - `parts` (`TEXT NOT NULL`)
   - `date` (`TEXT NOT NULL`)
   - `time` (`TEXT NOT NULL`)
   - `description` (`TEXT NOT NULL`)
   - `status` (`TEXT NOT NULL` — `"En cours"` or `"Terminée"`)

4. **`employees`**: name, phone, email, address, `role`, hire date, salary, `active`, `username` (`UNIQUE`), `password` (hash)
5. **`parts`**: name, `sku` (`UNIQUE`), category, brand, description, `quantity` (`CHECK >= 0`), minimum, prices, supplier, location, date
6. **`stock_movements`**: `part_id`, `employee_id`, `repair_id` (foreign keys, `ON DELETE SET NULL`), copied names, type, signed quantity, date, reason

### Seeded Data (`onCreate` -> `seedInitialData`)
- **5 Clients & 8 Vehicles:**
  1. `Youssef El Amrani` (`06 12 34 56 78`) — Dacia Duster (`12345-A-6`), Renault Clio 5 (`45678-B-1`)
  2. `Salma Bennani` (`06 23 45 67 89`) — Peugeot 208 (`98765-D-26`)
  3. `Karim Tazi` (`06 34 56 78 90`) — Volkswagen Golf 8 (`11223-E-1`), Hyundai Tucson (`33445-H-7`)
  4. `Nadia Chraibi` (`06 45 67 89 01`) — Toyota Corolla (`55667-A-15`)
  5. `Omar Berrada` (`06 56 78 90 12`) — Citroën C3 (`77889-B-20`), Ford Focus (`99001-D-1`)
- **6 Repairs** (dated relative to install day: `today`, `yesterday`, `twoDaysAgo` in `dd/MM/yyyy` format):
  - 3 `"En cours"` (`Dacia Duster` today `09:00`, `Peugeot 208` today `10:30`, `Citroën C3` yesterday `15:45`)
  - 3 `"Terminée"` (`Volkswagen Golf 8` today `14:00`, `Toyota Corolla` yesterday `11:15`, `Renault Clio 5` 2 days ago `16:30`)

### `DatabaseHelper` Methods & Constants
- **Constants:** `STATUS_IN_PROGRESS` (`"En cours"`), `STATUS_COMPLETED` (`"Terminée"`).
- **Lifecycle:** `onConfigure(SQLiteDatabase)`, `onCreate(SQLiteDatabase)`, `onUpgrade(SQLiteDatabase, int, int)`.
- **Client CRUD:** `insertClient(Client)`, `getAllClients()`, `searchClients(String)`, `getClientById(long)`, `updateClient(Client)`, `deleteClient(long)`.
- **Vehicle CRUD:** `insertVehicle(Vehicle)`, `getAllVehicles()`, `getVehiclesByClientId(long)`, `getVehicleById(long)`, `updateVehicle(Vehicle)`, `deleteVehicle(long)`.
- **Repair CRUD:** `insertRepair(Repair)`, `getAllRepairs()`, `getRepairsByStatus(String)`, `getRepairById(long)`, `updateRepair(Repair)`, `updateRepairStatus(long, String)`, `deleteRepair(long)`.
- **Dashboard Counters & Date Helper:** `countRepairsByDate(String)`, `countRepairsByStatus(String)`, `getTodayDate()`.
- **Statistics (read-only):** `countAllRepairs()` (`COUNT`), `countRepairsByService()` (`COUNT` + `GROUP BY`, returns a `HashMap<String, Integer>`).

---

## 6. Project Structure

```text
mobile-dev-project/
├── apk/
│   └── GarageManager.apk                                # Pre-built debug APK
├── app/
│   ├── build.gradle.kts                                 # Module Gradle config (SDK 24/37, Java 11, deps)
│   └── src/main/
│       ├── AndroidManifest.xml                          # Declares all 16 activities, permissions, and app theme
│       ├── java/com/emsi/garagemanager/
│       │   ├── SplashActivity.java                      # 2s splash screen redirecting to LoginActivity
│       │   ├── LoginActivity.java                       # Login form with admin/1234 validation
│       │   ├── HomeActivity.java                        # Dashboard, navigation, lifecycle logs, menu, notification permission
│       │   ├── ClientListActivity.java                  # Searchable client ListView + add client dialog
│       │   ├── ClientDetailActivity.java                # Client info, dial button, vehicles, brands API, edit/delete client
│       │   ├── AddRepairActivity.java                   # New repair form with pickers and validation
│       │   ├── RepairListActivity.java                  # Filterable repair ListView, PopupMenu, options menu, broadcast
│       │   ├── RepairDetailActivity.java                # Full repair details, complete/PDF/delete actions, broadcast
│       │   ├── StatisticsActivity.java                  # Repair totals, completion percentage, counts per service
│       │   ├── RepairCompletedReceiver.java             # BroadcastReceiver showing the "Véhicule prêt" notification
│       │   ├── DatabaseHelper.java                      # SQLiteOpenHelper schema, seeding, CRUD, and statistics methods
│       │   ├── Client.java                              # Client model (id, name, phone, vehicles)
│       │   ├── Vehicle.java                             # Vehicle model (id, clientId, brand, model, plate)
│       │   └── Repair.java                              # Repair model (id, clientId, vehicle, service, date, status...)
│       └── res/
│           ├── drawable/
│           │   ├── bg_button.xml                        # Rounded accent-colored button shape
│           │   ├── bg_button_danger.xml                 # Rounded red button shape for delete actions
│           │   ├── bg_button_primary.xml                # Rounded dark-blue primary button shape
│           │   ├── bg_button_secondary.xml              # Rounded outlined white button shape
│           │   ├── bg_card.xml                          # Rounded white card with gray border
│           │   ├── bg_input.xml                         # Rounded white EditText input border
│           │   ├── ic_garage.xml                        # Vector garage + wrench logo
│           │   └── ic_more_vert.xml                     # Three-dot overflow icon for repair rows
│           ├── layout/
│           │   ├── activity_splash.xml                  # Splash layout (ConstraintLayout + FrameLayout)
│           │   ├── activity_login.xml                   # Login card form inside ScrollView
│           │   ├── activity_home.xml                    # Dashboard welcome card, TableLayout counters, buttons
│           │   ├── activity_client_list.xml             # Search bar, client ListView, add client button
│           │   ├── activity_client_detail.xml           # Client card, dial button, vehicle ListView, add vehicle/repair buttons
│           │   ├── activity_add_repair.xml              # Repair creation form (Spinner, RadioGroup, CheckBoxes...)
│           │   ├── activity_repair_list.xml             # Status filter Spinner and repair ListView
│           │   ├── activity_repair_detail.xml           # Repair details card and action buttons
│           │   ├── activity_statistics.xml              # Statistics cards and horizontal ProgressBar
│           │   ├── dialog_client.xml                    # AlertDialog layout for adding/editing a client
│           │   ├── dialog_vehicle.xml                   # AlertDialog layout for adding a vehicle (brand suggestions, ProgressBar)
│           │   ├── list_item_card.xml                   # Single-TextView rounded card row for ArrayAdapter
│           │   └── list_item_repair.xml                 # Repair row (vehicle, service, date, status, overflow menu)
│           ├── menu/
│           │   ├── menu_home.xml                        # Home options menu (À propos, Déconnexion)
│           │   ├── menu_client_detail.xml               # Client detail options menu (Modifier, Supprimer)
│           │   ├── menu_repair_list.xml                 # Repair list options menu (Nouvelle intervention, Accueil)
│           │   └── menu_repair_popup.xml                # Repair row PopupMenu (Modifier, Terminer, Supprimer)
│           └── values/
│               ├── colors.xml                           # Garage color palette (primary navy, accent orange, etc.)
│               ├── strings.xml                          # All French UI strings, labels, errors, dialogs, and local brand list
│               ├── themes.xml                           # Light theme with DarkActionBar
│               └── ../values-night/themes.xml           # Keeps consistent light ActionBar theme in dark mode
└── gradle/
    └── libs.versions.toml                               # Dependency and AGP version catalog
```

---

## 7. Project Conventions

- **No hard-coded text or colors:** Every UI string must be defined in `res/values/strings.xml` (`@string/...` or `getString(...)`) and every color in `res/values/colors.xml` (`@color/...` or `ContextCompat.getColor(...)`).
- **UI Language:** All user-facing strings, titles, validation errors, and dialogs are in **French**.
- **ActionBar:** Every activity uses the light ActionBar theme (`Theme.MaterialComponents.Light.DarkActionBar`) and sets a localized French title.
- **Back arrow:** Every screen opened from `HomeActivity` calls `setDisplayHomeAsUpEnabled(true)` in `onCreate` and handles `android.R.id.home` in `onOptionsItemSelected`.
- **UI style:** 16dp screen padding, 12dp between cards, buttons and fields at least 48dp high. Button colors: orange = main action, dark blue = secondary, red = delete, outlined = cancel/back.
- **Required Header Comment:** Every Java file and every new/modified XML file must include this header at the top (placed immediately after `<?xml version="1.0" encoding="utf-8"?>` in XML files):

Java template:
```java
/*
 * Projet : GarageManager
 * Fichier : NomDuFichier.java
 * Description : Courte description en français.
 * Responsable(s) :
 * - Benbouselham Mohamed Amine
 */
```

XML template:
```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
 Projet : GarageManager
 Fichier : nom_du_fichier.xml
 Description : Courte description en français.
 Responsable(s) :
 - Benbouselham Mohamed Amine
-->
```

---

## 8. How to Run

1. **Clone the repository** and open the root folder in **Android Studio**.
2. **Configure Gradle JDK:** Go to **File > Settings > Build, Execution, Deployment > Build Tools > Gradle** and select **Android Studio's bundled JBR** (JetBrains Runtime) as the **Gradle JDK** (avoid JREs missing `jlink`, which fail Android SDK JDK image transforms).
3. **Sync & Run:** Wait for Gradle Sync to finish, then select an Android emulator or physical device (API 24+) and click **Run**.
4. **Pre-built APK:** A ready-to-install debug APK is available in the [`apk/`](apk/GarageManager.apk) folder (`apk/GarageManager.apk`).

---

## 9. Course Specification Checklist

Status as of 2026-12-27, checked against the code. All course requirements are done.

| Requirement | Status | Notes / Implementing Files |
| :--- | :---: | :--- |
| Multiple activities & Intents | **DONE** | 16 activities wired with explicit `Intent`s and `putExtra` (`username`, `client_id`, `vehicle_id`, `repair_id`, etc.) |
| `ListView` & `ArrayAdapter` | **DONE** | Used in `ClientListActivity`, `ClientDetailActivity`, and `RepairListActivity` (custom `RepairAdapter`) |
| Menus & Dialogs | **DONE** | Options menus (`menu_home`, `menu_client_detail`, `menu_repair_list`), `PopupMenu` (`menu_repair_popup`), `AlertDialog`, `DatePickerDialog`, `TimePickerDialog` |
| SQLite & full CRUD | **DONE** | `DatabaseHelper` has full CRUD (`clients`, `vehicles`, `repairs`), though in the UI vehicles can currently only be added and listed, and repairs cannot be edited |
| Input validation | **DONE** | Empty-field `setError` / `Toast` checks in `LoginActivity`, `ClientListActivity`, `ClientDetailActivity`, and `AddRepairActivity` |
| `ProgressBar` with secondary thread for a long task | **DONE** | `ClientDetailActivity.java`, `dialog_vehicle.xml`: brands loaded in a background `Thread`, `ProgressBar` visible during loading, UI updated with `runOnUiThread` |
| REST API consumption with JSON & connection-error handling | **DONE** | `ClientDetailActivity.java`, `strings.xml` (`default_brands`): NHTSA vPIC API with `HttpURLConnection` and `org.json`; `Toast` and local list if there is no network, a timeout, an HTTP error, or invalid JSON |
| Implicit `Intent` | **DONE** | `ClientDetailActivity.java`, `activity_client_detail.xml`: **Appeler** button using `Intent.ACTION_DIAL` |
| `BroadcastReceiver` | **DONE** | `RepairCompletedReceiver.java`, registered in `RepairListActivity.java` and `RepairDetailActivity.java` |
| Native Android API (notifications) | **DONE** | `RepairCompletedReceiver.java`: "Véhicule prêt" notification with `NotificationChannel` and `NotificationCompat` |
| Runtime / manifest permissions | **DONE** | `AndroidManifest.xml`: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`; runtime request in `HomeActivity.java` (Android 13+) |
| Extra (not in the spec): PDF export | **DONE (extra)** | `RepairDetailActivity.java`, `activity_repair_detail.xml`: one-page summary with `PdfDocument` |
| Extra (not in the spec): Statistics screen | **DONE (extra)** | `StatisticsActivity.java`, `activity_statistics.xml`, `DatabaseHelper.java`: counters and horizontal `ProgressBar` |

---

## 10. Remaining Tasks

These are improvements; `DatabaseHelper` already has the methods, only the UI is missing.

1. **Edit / delete a vehicle in the UI**
   - Vehicles can currently only be added and listed. `updateVehicle(Vehicle)` and `deleteVehicle(long)` exist but are not called from any screen.
   - *Likely files:* `ClientDetailActivity.java`, `dialog_vehicle.xml`, `strings.xml`.

2. **Edit a repair in the UI**
   - The **Modifier** item of the repair `PopupMenu` only opens `RepairDetailActivity`, where the fields cannot be changed. `updateRepair(Repair)` exists but is not called from any screen.
   - *Likely files:* `RepairListActivity.java`, `RepairDetailActivity.java` or `AddRepairActivity.java`, `strings.xml`.

---

## 11. Git Workflow

To keep collaboration smooth and avoid merge conflicts:

1. **Always pull before starting work:**
   ```bash
   git pull origin main
   ```
   *(Replace `main` with your active branch name if working on a shared feature branch.)*
2. **Commit small and often:** Make focused commits per feature or screen with clear messages (e.g., `Add dial intent on ClientDetailActivity`).
3. **Coordinate edited files:** Before editing shared files—especially `AndroidManifest.xml`, `strings.xml`, `DatabaseHelper.java`, or `HomeActivity.java`—let your teammate know which files you are modifying so you don't edit the same lines at the same time.
