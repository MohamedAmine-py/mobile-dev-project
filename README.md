# GarageManager

**GarageManager** is an Android application (French UI) built for managing an automotive repair garage: tracking clients, their vehicles, and mechanical repair interventions with local SQLite persistence.

---

## 1. Overview & Tech Stack

- **Package:** `com.emsi.garagemanager` (`applicationId`: `com.emsi.garagemanager`)
- **Language:** Java (Java 11 source/target compatibility; no Kotlin or Jetpack Compose)
- **UI:** XML layouts with `AppCompat` (`1.6.1`), `Material` (`1.10.0`), and `ConstraintLayout` (`2.1.4`) using `Theme.MaterialComponents.Light.DarkActionBar`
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

---

## 3. Screen-by-Screen Feature List

All 8 activities are declared in `app/src/main/AndroidManifest.xml` and display a French title in the ActionBar.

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
- **Purpose:** Main dashboard ("Tableau de bord"). Greets the logged-in user, displays live intervention counters (`Aujourd'hui`, `En cours`, `Terminées`) recomputed from SQLite in `onResume()`, provides quick-access buttons to clients and repairs, logs lifecycle callbacks (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`) via `Log.d("HomeActivity", ...)`, and provides an options menu with **À propos** and **Déconnexion** (clears back stack and returns to `LoginActivity`).
- **Widgets:** `ScrollView`, `LinearLayout`, `TableLayout`, `TableRow`, `ImageView`, `TextView`, `AppCompatButton` (`btnClients`, `btnRepairs`), Options Menu (`menu_home.xml`), `AlertDialog` (About info & Logout confirmation).
- **Intent Extras:**
  - *Receives:* `"username"` (`String`, falls back to `"Utilisateur"` if missing/empty).
  - *Sends:* Launches `ClientListActivity` or `RepairListActivity` (no extras); on logout, launches `LoginActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`.

### 4. `ClientListActivity` (`activity_client_list.xml`, `list_item_card.xml`, `dialog_client.xml`)
- **Purpose:** Displays all clients from SQLite sorted alphabetically, with real-time name filtering via `TextWatcher` + `DatabaseHelper.searchClients(...)` and `notifyDataSetChanged()`. Reloads in `onResume()`. Includes an **Ajouter un client** button opening a validated `AlertDialog` form (`name`, `phone`) that inserts a new client into SQLite.
- **Widgets:** `LinearLayout`, `FrameLayout`, `EditText` (`etSearchClient`), `ListView` (`lvClients` with `ArrayAdapter<Client>` and empty view `tvEmptyClients`), `AppCompatButton` (`btnAddClient`), `AlertDialog` (`dialog_client.xml`).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends to `ClientDetailActivity`:* `"client_id"` (`long`).

### 5. `ClientDetailActivity` (`activity_client_detail.xml`, `dialog_client.xml`, `dialog_vehicle.xml`, `menu_client_detail.xml`)
- **Purpose:** Displays the selected client's name, phone, and list of registered vehicles from SQLite. Tapping a vehicle preselects it (`selectedVehicleId`). Includes an **Ajouter un véhicule** button (validated `AlertDialog` for `brand`, `model`, `plate`), a **Nouvelle intervention** button (checks that the client has at least one vehicle), and an options menu to **Modifier le client** (`AlertDialog` updating client + synced repair `client_name`) or **Supprimer le client** (`AlertDialog` confirmation deleting the client, vehicles, and repairs). Reloads in `onResume()`.
- **Widgets:** `LinearLayout`, `FrameLayout`, `TextView`, `ListView` (`lvVehicles` with `ArrayAdapter<Vehicle>` and empty view `tvEmptyVehicles`), `AppCompatButton` (`btnAddVehicle`, `btnNewRepair`), Options Menu (`menu_client_detail.xml`), `AlertDialog` (`dialog_client.xml`, `dialog_vehicle.xml`, delete confirmation).
- **Intent Extras:**
  - *Receives:* `"client_id"` (`long`).
  - *Sends to `AddRepairActivity`:* `"client_id"` (`long`), and optionally `"vehicle_id"` (`long`) if a vehicle was tapped.

### 6. `AddRepairActivity` (`activity_add_repair.xml`)
- **Purpose:** Form to create a new repair intervention for a client. Pre-fills the client's vehicles in a `Spinner` (selecting `"vehicle_id"` if passed), lets the user choose a service type (`Vidange`, `Freins`, `Pneus`, `Diagnostic`), replaced parts (`Filtre à huile`, `Plaquettes`, `Batterie`, `Courroie`), date (`DatePickerDialog`), optional time (`TimePickerDialog`), and optional description. Validates that service type and date are provided, inserts the `Repair` with status `"En cours"` into SQLite, shows a `Toast`, navigates to `RepairListActivity`, and calls `finish()`.
- **Widgets:** `ScrollView`, `LinearLayout`, `TableLayout`, `TableRow`, `TextView`, `Spinner` (`spinnerVehicle` with `ArrayAdapter<Vehicle>`), `RadioGroup` / `RadioButton` (`rgServiceType`), `CheckBox` (`cbOilFilter`, `cbBrakePads`, `cbBattery`, `cbBelt`), `EditText` (`etDate`, `etTime`, `etDescription`), `DatePickerDialog`, `TimePickerDialog`, `AppCompatButton` (`btnSaveRepair`).
- **Intent Extras:**
  - *Receives:* `"client_id"` (`long`), optional `"vehicle_id"` (`long`).
  - *Sends:* Launches `RepairListActivity` with `FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` (no extras).

### 7. `RepairListActivity` (`activity_repair_list.xml`, `list_item_repair.xml`, `menu_repair_popup.xml`, `menu_repair_list.xml`)
- **Purpose:** Displays all repairs from SQLite, filterable by status (`Tous`, `En cours`, `Terminée`) via a `Spinner`. Reloads in `onResume()` and updates via `notifyDataSetChanged()`. Short-clicking a row opens `RepairDetailActivity`. Long-clicking a row or tapping its overflow icon (`ivRepairMenu`) opens a `PopupMenu` with **Modifier** (opens `RepairDetailActivity`), **Terminer** (sets status to `"Terminée"` in SQLite), and **Supprimer** (`AlertDialog` confirmation then deletes from SQLite). Also has an options menu with **Nouvelle intervention** (`ClientListActivity`) and **Accueil** (`HomeActivity`).
- **Widgets:** `LinearLayout`, `FrameLayout`, `Spinner` (`spinnerStatusFilter`), `ListView` (`lvRepairs` with custom `RepairAdapter extends ArrayAdapter<Repair>` and empty view `tvEmptyRepairs`), `ImageView` (`ivRepairMenu`), `PopupMenu` (`menu_repair_popup.xml`), Options Menu (`menu_repair_list.xml`), `AlertDialog` (delete confirmation).
- **Intent Extras:**
  - *Receives:* None.
  - *Sends to `RepairDetailActivity`:* `"repair_id"` (`long`), `"vehicle"` (`String`), `"type"` (`String`), `"date"` (`String`), `"status"` (`String`).
  - *Sends via Options Menu:* Launches `ClientListActivity` or `HomeActivity` (`FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP`).

### 8. `RepairDetailActivity` (`activity_repair_detail.xml`)
- **Purpose:** Loads a repair by `"repair_id"` from SQLite and displays all fields (`vehicleLabel`, `clientName`, `serviceType`, `parts`, `date` + `time`, `description`, `status`). Allows marking the repair as `"Terminée"` (disabled if already completed), deleting it (with `AlertDialog` confirmation), or returning to the list (`finish()`).
- **Widgets:** `ScrollView`, `LinearLayout`, `TextView`, `AppCompatButton` (`btnMarkCompleted`, `btnDeleteRepair`, `btnBack`), `AlertDialog` (delete confirmation).
- **Intent Extras:**
  - *Receives:* `"repair_id"` (`long`) — also passed `"vehicle"`, `"type"`, `"date"`, `"status"` from `RepairListActivity`, though `RepairDetailActivity` reads the full record from SQLite using `"repair_id"`.
  - *Sends:* None (calls `finish()` back to `RepairListActivity`).

---

## 4. Navigation Flow

```text
SplashActivity (2s delay)
   └─► LoginActivity (admin / 1234)
          └─► HomeActivity ("username")
                 ├── [Menu: Déconnexion] ──────────────────────► LoginActivity (clear task)
                 ├── [Button: Clients] ──► ClientListActivity
                 │                            └─► ClientDetailActivity ("client_id")
                 │                                   └─► AddRepairActivity ("client_id", optional "vehicle_id")
                 │                                          └─► RepairListActivity (CLEAR_TOP | SINGLE_TOP)
                 └── [Button: Interventions] ──► RepairListActivity
                                                    ├── [Menu: Nouvelle intervention] ──► ClientListActivity
                                                    ├── [Menu: Accueil] ────────────────► HomeActivity (CLEAR_TOP | SINGLE_TOP)
                                                    └── [Click / Popup: Modifier] ──────► RepairDetailActivity ("repair_id", ...)
```

---

## 5. Database (`DatabaseHelper`)

Database file: `garagemanager.db` (`DATABASE_VERSION = 1`), foreign key constraints enabled via `db.setForeignKeyConstraintsEnabled(true)` in `onConfigure(...)`.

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

---

## 6. Project Structure

```text
mobile-dev-project/
├── apk/
│   └── GarageManager.apk                                # Pre-built debug APK
├── app/
│   ├── build.gradle.kts                                 # Module Gradle config (SDK 24/37, Java 11, deps)
│   └── src/main/
│       ├── AndroidManifest.xml                          # Declares all 8 activities and app theme
│       ├── java/com/emsi/garagemanager/
│       │   ├── SplashActivity.java                      # 2s splash screen redirecting to LoginActivity
│       │   ├── LoginActivity.java                       # Login form with admin/1234 validation
│       │   ├── HomeActivity.java                        # Dashboard counters, navigation, lifecycle logs, menu
│       │   ├── ClientListActivity.java                  # Searchable client ListView + add client dialog
│       │   ├── ClientDetailActivity.java                # Client info, vehicle list, add vehicle, edit/delete client
│       │   ├── AddRepairActivity.java                   # New repair form with pickers and validation
│       │   ├── RepairListActivity.java                  # Filterable repair ListView, PopupMenu, options menu
│       │   ├── RepairDetailActivity.java                # Full repair details, complete/delete actions
│       │   ├── DatabaseHelper.java                      # SQLiteOpenHelper schema, seeding, and CRUD methods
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
│           │   ├── activity_client_detail.xml           # Client card, vehicle ListView, add vehicle/repair buttons
│           │   ├── activity_add_repair.xml              # Repair creation form (Spinner, RadioGroup, CheckBoxes...)
│           │   ├── activity_repair_list.xml             # Status filter Spinner and repair ListView
│           │   ├── activity_repair_detail.xml           # Repair details card and action buttons
│           │   ├── dialog_client.xml                    # AlertDialog layout for adding/editing a client
│           │   ├── dialog_vehicle.xml                   # AlertDialog layout for adding a vehicle
│           │   ├── list_item_card.xml                   # Single-TextView rounded card row for ArrayAdapter
│           │   └── list_item_repair.xml                 # Repair row (vehicle, service, date, status, overflow menu)
│           ├── menu/
│           │   ├── menu_home.xml                        # Home options menu (À propos, Déconnexion)
│           │   ├── menu_client_detail.xml               # Client detail options menu (Modifier, Supprimer)
│           │   ├── menu_repair_list.xml                 # Repair list options menu (Nouvelle intervention, Accueil)
│           │   └── menu_repair_popup.xml                # Repair row PopupMenu (Modifier, Terminer, Supprimer)
│           └── values/
│               ├── colors.xml                           # Garage color palette (primary navy, accent orange, etc.)
│               ├── strings.xml                          # All French UI strings, labels, errors, and dialogs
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

Status as of 2026-12-24. Items marked TODO are not yet in the code.

| Requirement | Status | Notes / Planned Implementation |
| :--- | :---: | :--- |
| Multiple activities & Intents | **DONE** | 8 activities wired with explicit `Intent`s and `putExtra` (`username`, `client_id`, `vehicle_id`, `repair_id`, etc.) |
| `ListView` & `ArrayAdapter` | **DONE** | Used in `ClientListActivity`, `ClientDetailActivity`, and `RepairListActivity` (custom `RepairAdapter`) |
| Menus & Dialogs | **DONE** | Options menus (`menu_home`, `menu_client_detail`, `menu_repair_list`), `PopupMenu` (`menu_repair_popup`), `AlertDialog`, `DatePickerDialog`, `TimePickerDialog` |
| SQLite & full CRUD | **DONE** | `DatabaseHelper` has full CRUD (`clients`, `vehicles`, `repairs`), though in the UI vehicles can currently only be added and listed, and repairs cannot be edited |
| Input validation | **DONE** | Empty-field `setError` / `Toast` checks in `LoginActivity`, `ClientListActivity`, `ClientDetailActivity`, and `AddRepairActivity` |
| `ProgressBar` with secondary thread for a long task | **TODO (assigned to \<classmate's name\>)** | Loading car brands from the API in the "Ajouter un véhicule" dialog on a background thread while showing a `ProgressBar` |
| REST API consumption with JSON & connection-error handling | **TODO (assigned to \<classmate's name\>)** | Fetching vehicle brands from the NHTSA vPIC REST API (`org.json`) with connection-error handling and a local fallback list |
| Implicit `Intent` | **TODO (assigned to \<classmate's name\>)** | Adding an "Appeler" button in `ClientDetailActivity` using `Intent.ACTION_DIAL` to dial the client's phone number |
| `BroadcastReceiver` + native Android API (notifications) | **TODO (assigned to \<classmate's name\>)** | Adding `RepairCompletedReceiver` and sending a "Véhicule prêt" notification when a repair is completed |
| Runtime / manifest permissions | **TODO (assigned to \<classmate's name\>)** | Declaring `INTERNET`, `ACCESS_NETWORK_STATE`, and `POST_NOTIFICATIONS` (with runtime permission request on Android 13+) |
| Extra (not in the spec): PDF export | **TODO (assigned to \<classmate's name\>)** | Simple PDF export of a repair summary in `RepairDetailActivity` using `android.graphics.pdf.PdfDocument` |
| Extra (not in the spec): Statistics screen | **TODO (assigned to \<classmate's name\>)** | Simple statistics screen displaying text counters and a horizontal `ProgressBar` |

---

## 10. Current Tasks (Assigned to \<classmate's name\>)

1. **`ProgressBar` + Secondary Thread + NHTSA vPIC REST API (Car Brands in "Ajouter un véhicule")**
   - Fetch car brands as JSON from the NHTSA vPIC API on a background thread (`ExecutorService` / `Thread` + `Handler`) while displaying a `ProgressBar`, with connection-error handling and a local fallback list, inside the "Ajouter un véhicule" dialog.
   - *Likely files:* `AndroidManifest.xml`, `ClientDetailActivity.java`, `dialog_vehicle.xml`, `strings.xml` (and optionally a helper class for the NHTSA API client).

2. **Implicit `Intent`: "Appeler" Button in `ClientDetailActivity`**
   - Add an "Appeler" button in `ClientDetailActivity` that launches `Intent.ACTION_DIAL` with `Uri.parse("tel:" + client.getPhone())`.
   - *Likely files:* `ClientDetailActivity.java`, `activity_client_detail.xml`, `strings.xml`.

3. **`BroadcastReceiver` + Notifications (`RepairCompletedReceiver` — "Véhicule prêt")**
   - Create `RepairCompletedReceiver` (`BroadcastReceiver`), broadcast an event when a repair status changes to `"Terminée"`, and display a `"Véhicule prêt"` notification using `NotificationCompat` / `NotificationManager` (with notification channel for API 26+).
   - *Likely files:* New `RepairCompletedReceiver.java`, `AndroidManifest.xml`, `RepairListActivity.java`, `RepairDetailActivity.java`, `strings.xml`.

4. **Permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`)**
   - Declare `INTERNET`, `ACCESS_NETWORK_STATE`, and `POST_NOTIFICATIONS` in `AndroidManifest.xml`, and request `POST_NOTIFICATIONS` at runtime on Android 13+ (API 33+) before posting notifications.
   - *Likely files:* `AndroidManifest.xml`, `HomeActivity.java` or `RepairListActivity.java` / `RepairDetailActivity.java`, `strings.xml`.

5. **Extra: Simple PDF Export in `RepairDetailActivity` (`PdfDocument`)**
   - Add an export button in `RepairDetailActivity` that generates a single-page PDF summary of the intervention using `android.graphics.pdf.PdfDocument` and saves/shares it.
   - *Likely files:* `RepairDetailActivity.java`, `activity_repair_detail.xml`, `strings.xml` (and `AndroidManifest.xml` / `res/xml/` `FileProvider` if sharing the generated PDF).

6. **Extra: Simple Statistics Screen**
   - Add a dedicated statistics screen showing repair text counters alongside a horizontal `ProgressBar` (e.g., completion ratio) computed from `DatabaseHelper`, reachable from `HomeActivity`.
   - *Likely files:* New `StatsActivity.java` (or similar), new `activity_stats.xml`, `AndroidManifest.xml`, `HomeActivity.java`, `activity_home.xml` or `menu_home.xml`, `DatabaseHelper.java`, `strings.xml`.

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
