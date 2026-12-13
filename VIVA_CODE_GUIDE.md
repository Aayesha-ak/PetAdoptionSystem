# Pet Adoption Processing System — Complete Viva & Code Guide

This guide explains the **actual current implementation** of your **Pet Adoption Processing System** (`D:\PetAdoptionSystem`). Every package, class name, method name, and file location in this document matches the existing code in `src/`.

---

## 1. Project Introduction and Objectives

### Introduction
The **Pet Adoption Processing System** is a **Java Swing desktop application** designed to manage pet shelter registrations, user accounts, pet search, and adoption request processing without needing an external database server.

All records are managed in memory using `ArrayList` collections during runtime and permanently saved to plain text files (`pets.txt`, `users.txt`, `adoptions.txt`) along with generated text certificates (`certificates/certificate_<AdoptionID>.txt`).

### Objectives
- Provide a **role-based desktop interface** separating **Admin** and **User** (adopter) workflows.
- Allow **Admins** to register pets (`Dog` or `Cat`), view/search all pets, and **approve or reject** adoption requests.
- Allow **Users** to register accounts securely, browse or search available pets, submit adoption requests, and track request statuses.
- Persist all pets, users (with salted SHA-256 hashed passwords), and adoption requests across application restarts using **Core Java File Handling**.
- Automatically generate an official **text adoption certificate** when an adoption request is approved.
- Demonstrate core Object-Oriented Programming (OOP) and Core Java concepts cleanly for MCA evaluation.

---

## 2. Technology Used and Project Architecture

### Technology Stack
- **Language:** Java (compiled and run with **Java 21**, bytecode major version `65`)
- **Desktop GUI:** Java Swing & AWT (`javax.swing.*`, `java.awt.*`)
- **Collections:** `java.util.ArrayList`
- **File Handling:** `java.io` (`File`, `FileReader`, `BufferedReader`, `FileWriter`, `BufferedWriter`, `IOException`)
- **Security:** `java.security.MessageDigest` (`SHA-256`), `java.security.SecureRandom`, `java.util.HexFormat`
- **Dates:** `java.time.LocalDate`
- **Database:** None (intentionally uses file-based persistence instead of JDBC)

### Layered Architecture
The source code in `src/` is organized into **7 packages** separating UI, business logic, data models, contracts, exceptions, and utilities:

```text
src/
├── main/         -> Application entry point (Main.java)
├── interfaces/   -> Contract for adoptable pets (Adoptable.java)
├── exceptions/   -> Custom checked exceptions
├── model/        -> Entity & OOP hierarchy classes (Animal, Dog, Cat, UserAccount, Admin, User, Adopter, Adoption)
├── service/      -> Business logic & validation (AuthService, PetService, AdoptionService)
├── util/         -> File persistence & password hashing (FileStorageUtil, PasswordUtil)
└── ui/           -> Java Swing frames, panels, and dialogs
```

**Data flow:**
`Swing UI (ui)` → `Service Layer (service)` → `Models (model)` & `FileStorageUtil / PasswordUtil (util)` → `pets.txt`, `users.txt`, `adoptions.txt`, `certificates/`

---

## 3. Package-by-Package and File-by-File Explanation

### Package `main`
- **`src/main/Main.java`** (`Main`)
  - Contains `main(String[] args)`.
  - Sets the native OS Swing look-and-feel (`UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())`).
  - Launches `MainFrame` on the Swing Event Dispatch Thread using `SwingUtilities.invokeLater(...)`.

### Package `interfaces`
- **`src/interfaces/Adoptable.java`** (`Adoptable`)
  - Defines the constant `double DEFAULT_ADOPTION_FEE = 500.0;`.
  - Declares `boolean isAvailableForAdoption();` and `String getAdoptionStatus();`.

### Package `exceptions`
- **`src/exceptions/InvalidLoginException.java`** (`InvalidLoginException extends Exception`)
  - Thrown by `AuthService` when login credentials, role access, or user registration inputs fail validation.
- **`src/exceptions/InvalidAdoptionException.java`** (`InvalidAdoptionException extends Exception`)
  - Thrown by `AdoptionService` for invalid adopter age, blank address, duplicate pending requests, unauthorized non-admin action, or already-processed requests.
- **`src/exceptions/AlreadyAdoptedException.java`** (`AlreadyAdoptedException extends Exception`)
  - Thrown by `AdoptionService` when a user applies for or an admin tries to approve a pet that is already adopted.

### Package `model`
- **`src/model/Animal.java`** (`abstract class Animal implements Adoptable`)
  - Base class for pets. Holds `petCounter` (starts at `100`), `ID_PREFIX = "PET-"`, `petId`, `name`, `gender` (defaults to `"Not Specified"`), `age`, `vaccinated`, and `adopted`.
  - Provides `getGender()` / `setGender(String)` and `syncCounterFromId(String)` to prevent duplicate IDs after loading `pets.txt`.
  - Has 3 overloaded constructors (with vaccination flag, without vaccination flag, and `protected` restoration constructor for file loading).
  - Implements `isAvailableForAdoption()` and `getAdoptionStatus()` from `Adoptable`.
  - Declares 3 abstract methods: `getSpecies()`, `getCareNote()`, and `displayDetails()`.
- **`src/model/Dog.java`** (`Dog extends Animal`)
  - Implements `getSpecies()` (`"Dog"`), `getCareNote()` (`"Needs daily walks and outdoor exercise."`), and `displayDetails()`.
- **`src/model/Cat.java`** (`Cat extends Animal`)
  - Implements `getSpecies()` (`"Cat"`), `getCareNote()` (`"Comfortable indoors with a litter box."`), and `displayDetails()`.
- **`src/model/UserAccount.java`** (`abstract class UserAccount`)
  - Base account class storing `name`, `username`, `password`.
  - `checkPassword(String)` delegates verification to `PasswordUtil.verifyPassword(inputPassword, password)`.
  - Declares abstract methods `getRole()` and `getDashboardTitle()`.
- **`src/model/Admin.java`** (`Admin extends UserAccount`)
  - Adds `adminId`; overrides `getRole()` (`"Admin"`) and `getDashboardTitle()` (`"Admin Dashboard"`).
- **`src/model/User.java`** (`User extends UserAccount`)
  - Adds `userCounter` (starts at `100`), `USER_ID_PREFIX = "USR-"`, `userId`, and `contactNumber`.
  - Provides `syncCounterFromId(String)` and `generateNextUserId()`.
  - Overrides `getRole()` (`"User"`) and `getDashboardTitle()` (`"User Dashboard"`).
- **`src/model/Adopter.java`** (`Adopter`)
  - Represents an applicant applying to adopt a pet: `adopterId`, `name`, `contactNumber`, `age`, `address`.
  - Has 2 overloaded constructors: `Adopter(User, int, String)` and `Adopter(String, String, String, int, String)` (used when loading from `adoptions.txt`).
- **`src/model/Adoption.java`** (`Adoption`)
  - Represents an adoption request linking an `Animal` (`pet`) and an `Adopter` (`adopter`).
  - Holds `adoptionCounter` (starts at `1000`), `ID_PREFIX = "ADP-"`, status constants (`STATUS_PENDING`, `STATUS_APPROVED`, `STATUS_REJECTED`), `adoptionId`, `requestDate`, `status`, and `remarks`.
  - Provides `syncCounterFromId(String)` and 3 overloaded constructors.

### Package `service`
- **`src/service/AuthService.java`** (`AuthService`)
  - Holds `ArrayList<UserAccount> accountList`.
  - Constructor creates the predefined admin (`ADM-01`, `"admin"`, hashed `"admin123"`) and loads saved `User` accounts from `users.txt`.
  - Provides `login(username, password, selectedRole)`, overloaded `registerUser(...)`, `isDuplicateUserId(...)`, `isDuplicateUsername(...)`, and `suggestNextUserId()`.
- **`src/service/PetService.java`** (`PetService`)
  - Holds `ArrayList<Animal> petList`.
  - Constructor calls `loadPetsFromFile()` to load `pets.txt`.
  - Provides `registerPet(Animal)` (saves to `pets.txt`), `savePets()`, `isDuplicatePetId(String)`, `getAllPets()`, `getTotalPets()`, `findPetById(String)`, and 4 overloaded `findPets(...)` methods.
- **`src/service/AdoptionService.java`** (`AdoptionService`)
  - Holds `ArrayList<Adoption> adoptionList` and a reference to `PetService`.
  - `AdoptionService(PetService)` loads saved adoption requests from `adoptions.txt`.
  - Provides overloaded `submitAdoptionRequest(...)`, `approveRequest(adoptionId, performedBy)`, `rejectRequest(adoptionId, performedBy)`, `hasPendingRequest(userId, petId)`, overloaded `getAdoptionRequests(...)`, `getAdoptionRequestsByStatus(status)`, `findAdoptionById(adoptionId)`, and `getPendingRequestsCount()`.

### Package `util`
- **`src/util/PasswordUtil.java`** (`PasswordUtil`)
  - Uses `SecureRandom`, `MessageDigest` (`SHA-256`), and `HexFormat` to hash passwords (`sha256$<saltHex>$<hashHex>`) and verify login attempts.
- **`src/util/FileStorageUtil.java`** (`FileStorageUtil`)
  - Central file-handling utility reading and writing `pets.txt`, `users.txt`, `adoptions.txt`, and generating `certificates/certificate_<AdoptionID>.txt`.

### Package `ui`
- **`src/ui/MainFrame.java`** (`MainFrame extends JFrame`)
  - Single main desktop window (`940x620`) using `CardLayout` to switch between `LoginPanel`, `UserRegistrationPanel`, `AdminDashboardPanel`, and `UserDashboardPanel`.
  - Creates the shared `PetService`, `AuthService`, and `AdoptionService(petService)` instances.
- **`src/ui/LoginPanel.java`** (`LoginPanel extends JPanel`)
  - Role dropdown (`Admin`, `User`), username field, password field, **Login** button, and **Register as User** button. Displays the test admin hint (`admin` / `admin123`).
- **`src/ui/UserRegistrationPanel.java`** (`UserRegistrationPanel extends JPanel`)
  - Form for `User ID` (pre-filled via `suggestNextUserId()`), `Full Name`, `Username`, `Password`, and `Contact Number`.
- **`src/ui/AdminDashboardPanel.java`** (`AdminDashboardPanel extends JPanel`)
  - Admin workspace with sidebar navigation and `CardLayout` switching between:
    - Overview (live counts: Total Pets, Available, Adopted, Pending Requests)
    - `PetRegistrationPanel`
    - `PetListPanel` (`availableOnly = false`)
    - `PetSearchPanel` (Admin mode)
    - `AdminAdoptionRequestsPanel`
- **`src/ui/UserDashboardPanel.java`** (`UserDashboardPanel extends JPanel`)
  - User workspace with sidebar navigation switching between:
    - `PetListPanel` (`availableOnly = true`)
    - `PetSearchPanel` (`availableOnlyMode = true`)
    - `MyAdoptionRequestsPanel`
- **`src/ui/PetRegistrationPanel.java`** (`PetRegistrationPanel extends JPanel`)
  - Admin form to register a `Dog` or `Cat` (including `genderComboBox` with `"Male"` and `"Female"` options) and view all registered pets (including the `"Gender"` column) in a `JTable`.
- **`src/ui/PetListPanel.java`** (`PetListPanel extends JPanel`)
  - Reusable `JTable` panel displaying either all pets (Admin) or only available pets (User), showing Pet ID, Name, Species, Gender, Age, Vaccination Status, Adoption Status, and Fee, with **Refresh**, **View Details**, and optional **Apply for Adoption**.
- **`src/ui/PetSearchPanel.java`** (`PetSearchPanel extends JPanel`)
  - Search/filter form (`Pet ID`, `Species`, `Adoption Status`) delegating filtering to `PetService.findPets(...)` and displaying results including `"Gender"` in a `JTable`.
- **`src/ui/PetDetailsDialog.java`** (`PetDetailsDialog extends JDialog`)
  - Modal dialog displaying full pet info (`Pet ID`, `Name`, `Species`, `Gender` via `pet.getGender()`, `Age`, `Vaccination Status`, `Adoption Status`), fee (`Adoptable.DEFAULT_ADOPTION_FEE`), and species care note via `pet.getCareNote()`.
- **`src/ui/AdoptionRequestDialog.java`** (`AdoptionRequestDialog extends JDialog`)
  - Modal form pre-filled with logged-in user's ID, name, and contact number; takes age (`18–120`), address, and optional remarks.
- **`src/ui/AdminAdoptionRequestsPanel.java`** (`AdminAdoptionRequestsPanel extends JPanel`)
  - Admin table with status filter (`All`, `Pending`, `Approved`, `Rejected`), **View Details**, **Approve**, and **Reject** buttons.
- **`src/ui/MyAdoptionRequestsPanel.java`** (`MyAdoptionRequestsPanel extends JPanel`)
  - Displays only the currently logged-in user's requests (`adoptionService.getAdoptionRequests(currentUser.getUserId())`).

---

## 4. OOP Concepts with Exact Examples from the Project

1. **Classes and Objects**
   - Classes are blueprints (`Dog`, `Cat`, `User`, `Adoption`, `PetService`); objects are runtime instances created with `new`, e.g., `new Dog(name, age, true)` in `PetRegistrationPanel.handleRegisterPet()` and `new MainFrame()` in `Main.main()`.
2. **Encapsulation**
   - Fields are marked `private` and accessed via getters/setters with validation.
   - Example 1: In `Animal.java`, `age`, `name`, `gender`, `vaccinated`, and `adopted` are `private`; `setAge(int age)` prevents negative ages by setting `0` if `age < 0`.
   - Example 2: `gender` is stored as a `private String gender;` in `Animal.java` and accessed through `getGender()` and `setGender(String gender)`. If `gender` is `null` or blank, `setGender()` safely sets `"Not Specified"`; otherwise it stores the trimmed value (`"Male"` or `"Female"`).
3. **Inheritance**
   - `Dog extends Animal` and `Cat extends Animal` reuse `petId`, `name`, `age`, `vaccinated`, `adopted`, and `Adoptable` methods.
   - `Admin extends UserAccount` and `User extends UserAccount` reuse `name`, `username`, `password`, and `checkPassword()`.
   - Swing classes extend `JFrame` (`MainFrame`), `JPanel` (`LoginPanel`, `AdminDashboardPanel`, etc.), and `JDialog` (`PetDetailsDialog`, `AdoptionRequestDialog`).
4. **Abstraction**
   - `abstract class Animal` cannot be instantiated directly (`new Animal(...)` is illegal); subclasses must implement `getSpecies()`, `getCareNote()`, and `displayDetails()`.
   - `abstract class UserAccount` defines common account state while leaving `getRole()` and `getDashboardTitle()` abstract.
   - `interface Adoptable` hides implementation details behind a contract (`isAvailableForAdoption()`, `getAdoptionStatus()`).
5. **Polymorphism**
   - `PetService` stores `ArrayList<Animal> petList`, which holds both `Dog` and `Cat` objects (`Animal newPet = ...` in `PetRegistrationPanel`).
   - `AuthService` stores `ArrayList<UserAccount> accountList`, which holds both `Admin` and `User` objects.
   - In `PetDetailsDialog.createDetailsPanel()`, `pet.getCareNote()` and `pet.getSpecies()` dynamically invoke `Dog`'s or `Cat`'s overridden method at runtime without `if/else` or `instanceof`.
   - In `MainFrame.handleLoginSuccess(UserAccount)`, `account` can be an `Admin` or `User` returned polymorphically by `AuthService.login(...)`.
6. **Method Overloading** *(same method name, different parameter lists in the same class)*
   - `PetService`: 4 versions of `findPets(...)`:
     - `findPets(String species)`
     - `findPets(boolean availableOnly)`
     - `findPets(String species, boolean onlyAvailable)`
     - `findPets(String petId, String species, String adoptionStatus)`
   - `AuthService`: `registerUser(User newUser)` and `registerUser(String userId, String name, String username, String password, String contactNumber)`
   - `AdoptionService`: `submitAdoptionRequest(User, Animal, int, String)` and `submitAdoptionRequest(User, Animal, int, String, String)`; plus `getAdoptionRequests()` and `getAdoptionRequests(String userId)`
7. **Method Overriding** *(subclass replaces parent's/interface's method)*
   - `Dog` and `Cat` override `getSpecies()`, `getCareNote()`, and `displayDetails()` from `Animal`.
   - `Admin` and `User` override `getRole()` and `getDashboardTitle()` from `UserAccount`.
   - `Animal` overrides `isAvailableForAdoption()` and `getAdoptionStatus()` from `Adoptable`.
   - Swing table models override `isCellEditable(int row, int column)` returning `false` so users cannot edit table cells directly.
8. **Constructors (& Constructor Overloading)**
   - `Animal`: 3 constructors (`(String, int, boolean)`, `(String, int)` calling `this(name, age, false)`, and `protected Animal(String, String, int, boolean, boolean)`).
   - `Dog` & `Cat`: 3 constructors each, calling `super(...)`.
   - `User`: 2 constructors (`User(userId, name, username, password, contact)` and `User(name, username, password, contact)` auto-generating ID).
   - `Adopter`: 2 constructors (`Adopter(User, int, String)` and `Adopter(String, String, String, int, String)`).
   - `Adoption`: 3 constructors (`(Animal, Adopter)`, `(Animal, Adopter, String)`, `(String, Animal, Adopter, String, String, String)`).
   - `PetListPanel`, `PetSearchPanel`, and `AdoptionService` also use overloaded constructors.
9. **Interfaces**
   - `Adoptable` (`src/interfaces/Adoptable.java`) defines `DEFAULT_ADOPTION_FEE = 500.0` (implicitly `public static final`) and adoption status methods implemented by `Animal`.

---

## 5. `ArrayList` Usage and Why It Is Used

### Where `ArrayList` Is Used
- `PetService.petList`: `ArrayList<Animal>` storing all registered `Dog` and `Cat` objects.
- `AuthService.accountList`: `ArrayList<UserAccount>` storing the `Admin` and all registered `User` objects.
- `AdoptionService.adoptionList`: `ArrayList<Adoption>` storing all adoption requests.
- Filtered return lists in `PetService.findPets(...)`, `AdoptionService.getAdoptionRequests(String userId)`, `AdoptionService.getAdoptionRequestsByStatus(String status)`, and `FileStorageUtil.loadPets()`, `loadUsers()`, `loadAdoptions()`.

### Why `ArrayList` Is Used Instead of Fixed Arrays
- Fixed arrays (`Animal[]`) have a fixed size set at creation time; an `ArrayList` grows and shrinks dynamically as pets, users, and requests are added.
- Supports generics (`ArrayList<Animal>`, `ArrayList<UserAccount>`, `ArrayList<Adoption>`) for compile-time type safety and polymorphism.
- Easy iteration with enhanced `for-each` loops (`for (Animal pet : petList)`).

---

## 6. File Handling in Depth

All file I/O is implemented in **`src/util/FileStorageUtil.java`** using standard `java.io` classes.

### Files Managed
| File / Folder | Format / Purpose |
| :--- | :--- |
| `pets.txt` | `petId\|name\|species\|age\|vaccinated\|adopted\|gender` (older 6-column lines without `gender` still load with `"Not Specified"`) |
| `users.txt` | `userId\|name\|username\|passwordHash\|contactNumber` |
| `adoptions.txt` | `adoptionId\|petId\|userId\|requestDate\|status\|adopterName\|contactNumber\|adopterAge\|address\|remarks` |
| `certificates/certificate_<AdoptionID>.txt` | Formatted adoption certificate created on Admin approval |

### Core File Classes Used
- **`File`**: Represents file and folder paths (`getPetsFile()`, `getUsersFile()`, `getAdoptionsFile()`, `getCertificatesDirectory()`), checks `file.exists()`, `file.length()`, and creates the `certificates` folder via `certificatesDir.mkdirs()`.
- **`FileReader` & `BufferedReader`**:
  - `FileReader` reads characters from a file; wrapping it in `BufferedReader` buffers reads and gives `reader.readLine()` to process one record per line efficiently.
- **`FileWriter` & `BufferedWriter`**:
  - `new FileWriter(file, false)` opens the file in overwrite mode so the complete updated `ArrayList` is saved cleanly without duplicate lines. Wrapping it in `BufferedWriter` adds `writer.write(...)` and `writer.newLine()`.
- **`try-with-resources` & `IOException`**:
  - Every read/write uses `try (BufferedReader reader = ...)` or `try (BufferedWriter writer = ...)` so streams are automatically closed even if an `IOException` occurs (replacing manual `finally { close(); }` blocks).

### How Persistence Works Across Restarts
1. **Startup (Loading):**
   - `MainFrame()` instantiates `PetService()` → loads `pets.txt` into `petList`.
   - `MainFrame()` instantiates `AuthService()` → adds built-in `Admin` (`admin` / `admin123`), then loads `users.txt` into `accountList`.
   - `MainFrame()` instantiates `AdoptionService(petService)` → loads `adoptions.txt`, matches each `petId` to the live `Animal` object via `petService.findPetById(petId)`, and adds to `adoptionList`.
   - Missing or empty `.txt` files are handled safely (`if (!file.exists() || file.length() == 0) return ...`).
   - **Saving & Loading `gender` + Backward Compatibility (`pets.txt`):**
     - `FileStorageUtil.savePets()` writes `clean(pet.getGender())` as the **7th pipe-separated field** in `pets.txt`.
     - `FileStorageUtil.loadPets()` checks `if (fields.length < 6) continue;` and then reads `String gender = (fields.length >= 7) ? fields[6].trim() : "Not Specified";` before calling `pet.setGender(gender)`. Older 6-column pet records without a Gender column automatically get `"Not Specified"` instead of being skipped or crashing.
   - Duplicate IDs/usernames are skipped on load (`isDuplicatePetId`, `isDuplicateUserId`, `isDuplicateUsername`, `findAdoptionById`).
2. **Preventing ID Collisions After Restart:**
   - `Animal.syncCounterFromId(petId)`, `User.syncCounterFromId(userId)`, and `Adoption.syncCounterFromId(adoptionId)` advance the static counters (`petCounter`, `userCounter`, `adoptionCounter`) to the highest numeric ID loaded from disk.
3. **Saving Changes Immediately:**
   - Registering a pet (`PetService.registerPet`) → calls `savePets()`.
   - Registering a user (`AuthService.registerUser`) → calls `FileStorageUtil.saveUsers(accountList)`.
   - Submitting a request (`AdoptionService.submitAdoptionRequest`) → calls `FileStorageUtil.saveAdoptions(adoptionList)`.
   - Approving a request (`AdoptionService.approveRequest`) → saves `adoptions.txt`, calls `petService.savePets()` (persisting `"Adopted"`), and creates the certificate file.
   - Rejecting a request (`AdoptionService.rejectRequest`) → saves `adoptions.txt`.

---

## 7. Exception Handling and Custom Exceptions

### Checked Custom Exceptions (`src/exceptions/`)
All three extend `java.lang.Exception`, making them **checked exceptions** (callers must handle them with `try-catch` or declare `throws`):
1. **`InvalidLoginException`**: Thrown in `AuthService.login(...)` and `AuthService.registerUser(...)` for empty fields, non-7–15 digit contact numbers, duplicate User ID/username, unknown username, role mismatch, or wrong password.
2. **`AlreadyAdoptedException`**: Thrown in `AdoptionService.submitAdoptionRequest(...)` and `AdoptionService.approveRequest(...)` if `!pet.isAvailableForAdoption()`.
3. **`InvalidAdoptionException`**: Thrown in `AdoptionService` for null user/pet, duplicate pending request (`hasPendingRequest`), age `< 18` or `> 120`, blank address, non-admin trying to approve/reject (`requireAdmin`), or processing a non-pending request (`requirePendingAdoption`).

### Built-in Exception Handling
- **`NumberFormatException`**: Caught in `PetRegistrationPanel` (invalid pet age), `AdoptionRequestDialog` (invalid adopter age), `Animal.syncCounterFromId`, `User.syncCounterFromId`, `Adoption.syncCounterFromId`, and `FileStorageUtil` when parsing numbers.
- **`IOException`**: Caught in `FileStorageUtil` methods (`loadPets`, `savePets`, `loadUsers`, `saveUsers`, `loadAdoptions`, `saveAdoptions`, `generateAdoptionCertificate`).

---

## 8. Password Hashing and Login Verification

Implemented in **`src/util/PasswordUtil.java`** and used by **`AuthService`** and **`UserAccount`**:

1. **Why plain-text passwords are never saved:** Storing raw passwords in `users.txt` would expose user credentials if anyone opens the file.
2. **Hashing (`PasswordUtil.hashPassword`):**
   - Generates a random 16-byte salt using `SecureRandom`.
   - Converts the salt to lowercase hex using `HexFormat.of().formatHex(salt)`.
   - Computes `MessageDigest.getInstance("SHA-256")` over `saltHex + plainPassword` in UTF-8.
   - Stores the result as `sha256$<saltHex>$<hashHex>`.
3. **Registration (`AuthService.registerUser`):**
   - Validates non-empty fields first, then hashes the password via `PasswordUtil.hashPassword(password)` before storing in `accountList` and writing `users.txt`.
4. **Login (`AuthService.login` + `UserAccount.checkPassword`):**
   - `AuthService.login(username, password, selectedRole)` checks username, verifies `account.getRole().equalsIgnoreCase(selectedRole)`, and calls `account.checkPassword(password)`.
   - `UserAccount.checkPassword` calls `PasswordUtil.verifyPassword(inputPassword, password)`, which extracts `saltHex` and `expectedHashHex` from `sha256$<saltHex>$<hashHex>`, hashes `inputPassword` with the same `saltHex`, and compares `expectedHashHex.equals(actualHashHex)`.

---

## 9. Java Swing GUI Components and Event Handling

### Key Swing Components Used
- **`JFrame`** (`MainFrame`): Main desktop window (`EXIT_ON_CLOSE`, centered with `setLocationRelativeTo(null)`).
- **`CardLayout`**: Used in `MainFrame` (switching Login / Register / Admin Dashboard / User Dashboard) and inside both `AdminDashboardPanel` and `UserDashboardPanel` for sidebar navigation.
- **`JPanel` & Layout Managers**: `BorderLayout`, `GridLayout`, `FlowLayout`, `GridBagLayout` (for centering login/registration cards).
- **Input Controls**: `JTextField`, `JPasswordField`, `JComboBox<String>` (such as `speciesComboBox`, `genderComboBox` with `"Male"` / `"Female"`, and `vaccinationComboBox` in `PetRegistrationPanel`), `JButton`, `JLabel`.
- **Tables**: `JTable` + `DefaultTableModel` (with `isCellEditable` returning `false`) wrapped in `JScrollPane`. In `PetRegistrationPanel.refreshPetTable()`, `PetListPanel.refreshList()`, and `PetSearchPanel.populateTable()`, each pet row includes `pet.getGender()` under the `"Gender"` column.
- **Dialogs**: `JDialog` (`PetDetailsDialog`, `AdoptionRequestDialog` — both modal) and `JOptionPane` (`showMessageDialog`, `showConfirmDialog`). `PetDetailsDialog.createDetailsPanel()` displays `Gender:` with `new JLabel(pet.getGender())` inside a `GridLayout(9, 2, 10, 8)`.

### Pet Registration & Gender Flow in the UI
- In `PetRegistrationPanel.createFormPanel()`, the Admin selects `"Male"` or `"Female"` from `genderComboBox`.
- When **Register Pet** is clicked, `handleRegisterPet()` reads `(String) genderComboBox.getSelectedItem()`, creates the `Dog` or `Cat`, sets `newPet.setGender(gender)`, registers it via `petService.registerPet(newPet)` (saving to `pets.txt`), refreshes the table (`refreshPetTable()`), and resets `genderComboBox` in `clearForm()`.

### Event Handling
- **`ActionListener` via Lambdas / Method References:**
  - Buttons (`loginButton.addActionListener(e -> handleLogin())`, `approveBtn.addActionListener(e -> handleApprove())`, etc.).
  - Enter key in `passwordField` (`LoginPanel`) and `petIdField` (`PetSearchPanel`).
  - `statusFilterCombo` change in `AdminAdoptionRequestsPanel`.
- **`MouseAdapter` (Double-click on table rows):**
  - `PetListPanel` and `PetSearchPanel` detect `e.getClickCount() == 2` on a selected `JTable` row to open `PetDetailsDialog`.

---

## 10. Complete Adoption Workflow

1. **User browses or searches available pets:**
   - User logs in (`UserDashboardPanel`) and sees only available pets in `PetListPanel` (`availableOnly = true`) or `PetSearchPanel` (`availableOnlyMode = true`).
2. **User opens details & applies:**
   - Clicking **View Details** opens `PetDetailsDialog` (shows `pet.getCareNote()`, fee, status).
   - Clicking **Apply for Adoption** opens `AdoptionRequestDialog` pre-filled with the logged-in user's ID, name, and contact number.
3. **Request submission (`AdoptionService.submitAdoptionRequest`):**
   - Validates user, pet availability (`AlreadyAdoptedException`), no duplicate pending request (`hasPendingRequest`), age `18–120`, and non-empty address.
   - Creates `Adopter` and `Adoption` (`ADP-1001`, status `"Pending"`, today's `LocalDate`), adds to `adoptionList`, and calls `FileStorageUtil.saveAdoptions(adoptionList)` (`adoptions.txt`).
4. **Admin reviews requests (`AdminAdoptionRequestsPanel`):**
   - Admin logs in (`admin` / `admin123`), opens **Adoption Requests**, optionally filters by status (`All`, `Pending`, `Approved`, `Rejected`), and clicks **View Details**.
5. **Admin Approves (`AdoptionService.approveRequest`):**
   - Verifies `Admin` role (`requireAdmin`), verifies request is still `"Pending"` (`requirePendingAdoption`), and verifies pet is still available.
   - Sets `adoption.setStatus("Approved")` and `pet.setAdopted(true)`.
   - Persists `adoptions.txt` (`FileStorageUtil.saveAdoptions`) and `pets.txt` (`petService.savePets()`).
   - Generates `certificates/certificate_<AdoptionID>.txt` via `FileStorageUtil.generateAdoptionCertificate(adoption)`.
6. **Admin Rejects (`AdoptionService.rejectRequest`):**
   - Verifies `Admin` role and `"Pending"` status, sets `adoption.setStatus("Rejected")`, saves `adoptions.txt`. The pet stays `"Available for Adoption"`.
7. **User tracks status (`MyAdoptionRequestsPanel`):**
   - Shows only requests matching `currentUser.getUserId()` with updated `"Pending"`, `"Approved"`, or `"Rejected"` status.

---

## 11. 40 External Viva Questions & Answers

### Architecture & Design
**Q1. What is the main objective of your Pet Adoption Processing System?**
To provide a desktop application where admins manage pets and adoption approvals while users browse available pets, submit adoption requests, track status, and receive adoption certificates, with all data saved to local text files.

**Q2. Why did you use Java File Handling instead of JDBC / MySQL / SQLite?**
This is a Core Java mini project designed to demonstrate standard `java.io` file handling (`File`, `FileReader`, `BufferedReader`, `FileWriter`, `BufferedWriter`) without requiring external database servers, JDBC drivers, or SQL setup. It runs cleanly on any machine with just Java 21.

**Q3. Explain your package structure.**
`main` launches the app; `interfaces` holds contracts (`Adoptable`); `model` holds data entities (`Animal`, `Dog`, `Cat`, `UserAccount`, `Admin`, `User`, `Adopter`, `Adoption`); `exceptions` holds custom exceptions; `service` holds business logic; `util` holds `FileStorageUtil` and `PasswordUtil`; `ui` holds Swing screens and dialogs.

**Q4. Why did you separate `service` classes from `ui` classes?**
To separate business rules, validation, and data storage (`AuthService`, `PetService`, `AdoptionService`) from GUI layout code (`LoginPanel`, `PetRegistrationPanel`, etc.). This makes the code modular, easier to test, and avoids mixing Swing UI code with business logic.

**Q5. What is the entry point of the application and why is `SwingUtilities.invokeLater` used?**
`Main.main()` in `src/main/Main.java`. `SwingUtilities.invokeLater` creates and displays `MainFrame` on the Swing Event Dispatch Thread (EDT), which is required for thread-safe Swing UI initialization.

### OOP Concepts
**Q6. Why is `Animal` an `abstract` class, and why do `Dog` and `Cat` extend it?**
Because `Animal` represents a generic pet template—you should never create an unspecified `"Animal"` object, only a specific `Dog` or `Cat`. Common fields (`petId`, `name`, `age`, `vaccinated`, `adopted`) live once in `Animal`, while species-specific behavior (`getSpecies()`, `getCareNote()`, `displayDetails()`) is enforced via `abstract` methods overridden in `Dog` and `Cat`.

**Q7. Why did you create the `Adoptable` interface in addition to `Animal`?**
An interface defines *what* an adoptable entity can do (`isAvailableForAdoption()`, `getAdoptionStatus()`) and a shared constant (`DEFAULT_ADOPTION_FEE = 500.0`) as a pure contract, separate from `Animal`'s internal state and fields.

**Q8. How does `getCareNote()` demonstrate polymorphism and method overriding?**
`Animal` declares `public abstract String getCareNote()`, and `Dog` and `Cat` override it with species-specific text. In `PetDetailsDialog.createDetailsPanel()`, calling `pet.getCareNote()` on an `Animal` reference automatically executes `Dog`'s or `Cat`'s version at runtime without using `instanceof`.

**Q9. Give an example of polymorphism in your service classes.**
In `PetService`, `ArrayList<Animal> petList` stores both `Dog` and `Cat` objects. In `AuthService`, `ArrayList<UserAccount> accountList` stores both `Admin` and `User` objects, and `account.getRole()` / `account.checkPassword()` work uniformly on `UserAccount`.

**Q10. How do `Admin` and `User` relate to `UserAccount`?**
`UserAccount` is an abstract superclass holding shared fields (`name`, `username`, `password`) and `checkPassword()`. `Admin` adds `adminId`, while `User` adds `userId` and `contactNumber`. Both override `getRole()` and `getDashboardTitle()`.

**Q11. What is the difference between Method Overloading and Method Overriding in your project?**
- *Overloading* (compile-time polymorphism): Same method name, different parameters in the same class—like the four `findPets(...)` methods in `PetService` or two `registerUser(...)` methods in `AuthService`.
- *Overriding* (runtime polymorphism): Subclass redefines an inherited method with the same signature—like `Dog.getSpecies()`, `Cat.getCareNote()`, or `Admin.getRole()`.

**Q12. Explain the overloaded `findPets()` methods in `PetService`.**
`PetService` has 4 `findPets` methods: `findPets(String species)`, `findPets(boolean availableOnly)`, `findPets(String species, boolean onlyAvailable)`, and `findPets(String petId, String species, String adoptionStatus)`. The first three delegate to the 3-argument master method to avoid duplicating filtering logic.

**Q13. Where is Constructor Overloading used in your project?**
In `Animal` (3 constructors, with `Animal(name, age)` calling `this(name, age, false)`), `Dog` & `Cat` (3 constructors calling `super(...)`), `User` (2 constructors), `Adopter` (2 constructors), `Adoption` (3 constructors), `PetListPanel`, `PetSearchPanel`, and `AdoptionService`.

**Q14. How is Encapsulation implemented in `Animal`?**
All fields (`petId`, `name`, `age`, `vaccinated`, `adopted`) are `private` and accessed via getters/setters. `setAge(int age)` protects object integrity by clamping negative ages to `0`.

**Q15. What is the difference between `User` and `Adopter`?**
`User` extends `UserAccount` and represents a registered login account (`userId`, `name`, `username`, `password`, `contactNumber`). `Adopter` represents the applicant details attached to a specific `Adoption` request (reusing `User`'s ID, name, and contact number plus `age` and `address`).

### Collections & ID Management
**Q16. Why did you use `ArrayList` instead of a regular array?**
Because the number of pets, registered users, and adoption requests grows dynamically at runtime, whereas standard Java arrays have a fixed size. `ArrayList` also supports generic type safety (`ArrayList<Animal>`).

**Q17. How are Pet IDs, User IDs, and Adoption IDs generated automatically?**
Using `static` counters (`Animal.petCounter = 100` → `PET-101`, `User.userCounter = 100` → `USR-101`, `Adoption.adoptionCounter = 1000` → `ADP-1001`) shared across all instances of each class.

**Q18. Why does `Animal`, `User`, and `Adoption` have `syncCounterFromId()`?**
Because `static` counters reset to their initial values (`100` / `1000`) whenever the program restarts. When records are loaded from `.txt` files, `syncCounterFromId()` updates each counter to the highest loaded numeric ID so newly created records never collide with saved IDs.

### File Handling & Persistence
**Q19. How does data survive after closing and reopening the application?**
Whenever data changes (pet registered, user registered, request submitted, request approved/rejected), the service calls `FileStorageUtil` to write the updated `ArrayList` to `pets.txt`, `users.txt`, or `adoptions.txt`. When the app starts again, `PetService`, `AuthService`, and `AdoptionService` constructors read those files back into their `ArrayList`s.

**Q20. Why do you wrap `FileReader` in `BufferedReader` and `FileWriter` in `BufferedWriter`?**
`FileReader`/`FileWriter` perform unbuffered character I/O. Wrapping them in `BufferedReader`/`BufferedWriter` improves performance via buffering and provides convenient line-based methods: `readLine()` and `newLine()`.

**Q21. What is `try-with-resources` and why did you use it in `FileStorageUtil`?**
`try (BufferedReader reader = new BufferedReader(new FileReader(file)))` automatically closes the file stream when the `try` block finishes (even if an `IOException` occurs), preventing resource leaks without writing manual `finally` blocks.

**Q22. Why do you pass `false` to `new FileWriter(file, false)` when saving?**
`false` disables append mode and overwrites the file with the complete current `ArrayList`. That ensures status updates (like `"Pending"` → `"Approved"`, or `"Available for Adoption"` → `"Adopted"`) update existing records cleanly instead of appending duplicate lines.

**Q23. What happens if `pets.txt`, `users.txt`, or `adoptions.txt` does not exist on the first run?**
`FileStorageUtil.loadPets()`, `loadUsers()`, and `loadAdoptions()` check `if (!file.exists() || file.length() == 0)` and safely return an empty `ArrayList` without crashing.

**Q24. How do you avoid duplicate records when loading files?**
Each loader checks `containsPetId(...)`, `containsUser(...)` (checking both `userId` and `username`), or `containsAdoptionId(...)`, and each service checks for duplicates again before adding to its `ArrayList`.

**Q25. Why does `line.split("\\|", -1)` have two backslashes (`\\|`)?**
`String.split()` takes a regular expression, where `|` means logical OR. Escaping it as `\\|` tells Java to split on the literal pipe character `|`. Passing `-1` preserves trailing empty fields (such as empty remarks).

### Security & Exceptions
**Q26. How are passwords protected in `users.txt`?**
Plain-text passwords are never stored. `PasswordUtil.hashPassword()` generates a random 16-byte salt with `SecureRandom`, hashes `saltHex + password` using `SHA-256` (`MessageDigest`), and stores `sha256$<saltHex>$<hashHex>`.

**Q27. How does `AuthService.login()` verify a user's password if it is hashed?**
`PasswordUtil.verifyPassword()` splits the stored `sha256$<saltHex>$<hashHex>` string, re-hashes the entered password with that same `saltHex`, and checks whether the resulting hex digest matches the stored `hashHex`.

**Q28. What is the predefined Admin login and where is it initialized?**
Username `admin` and password `admin123` (ID `ADM-01`), initialized inside `AuthService()` constructor with its password hashed in memory via `PasswordUtil.hashPassword("admin123")`.

**Q29. What custom exceptions exist in your project and why are they checked exceptions?**
`InvalidLoginException`, `InvalidAdoptionException`, and `AlreadyAdoptedException`. They extend `Exception` (checked), forcing callers in the UI (`LoginPanel`, `UserRegistrationPanel`, `AdoptionRequestDialog`, `AdminAdoptionRequestsPanel`) to explicitly catch them and show user-friendly `JOptionPane` dialogs.

### Swing UI & Adoption Workflow
**Q30. How do the Admin Dashboard and User Dashboard differ?**
- **`AdminDashboardPanel`** shows system overview stats (Total/Available/Adopted Pets, Pending Requests), **Pet Registration**, **View All Pets** (all statuses), **Pet Search** (All/Available/Adopted), and **Adoption Requests** (Approve/Reject).
- **`UserDashboardPanel`** restricts **Browse & Adopt Pets** and **Search Pets by Species** to `Available` pets only, lets users apply for adoption, and provides **My Adoption Requests** showing only that user's own requests.

**Q31. How does `MainFrame` switch between screens without opening multiple windows?**
It uses a single `JFrame` with a `CardLayout` (`rootCardLayout`) and a `rootPanel` holding `CARD_LOGIN`, `CARD_REGISTER`, `CARD_ADMIN_DASHBOARD`, and `CARD_USER_DASHBOARD`.

**Q32. How does approving an adoption request change a pet's status permanently?**
`AdoptionService.approveRequest()` sets `adoption.setStatus(Adoption.STATUS_APPROVED)`, calls `pet.setAdopted(true)`, saves `adoptions.txt` via `FileStorageUtil.saveAdoptions(adoptionList)`, and calls `petService.savePets()` to update `pets.txt` immediately.

**Q33. What happens if a user tries to apply for an already-adopted pet or submit a second pending request for the same pet?**
`AdoptionService.submitAdoptionRequest()` checks `!pet.isAvailableForAdoption()` (throws `AlreadyAdoptedException`) and `hasPendingRequest(userId, petId)` (throws `InvalidAdoptionException`), blocking the request.

**Q34. How is the adoption certificate generated?**
Inside `AdoptionService.approveRequest()`, `FileStorageUtil.generateAdoptionCertificate(adoption)` ensures the `certificates` folder exists (`mkdirs()`), creates `certificates/certificate_<AdoptionID>.txt`, and writes the formatted Adoption ID, Request Date, Adoption Date (`LocalDate.now()`), Status, Pet Details, Adopter Details, and Remarks using `BufferedWriter(new FileWriter(...))`.

**Q35. What happens when an Admin rejects an adoption request?**
`AdoptionService.rejectRequest()` sets `adoption.setStatus(Adoption.STATUS_REJECTED)` and saves `adoptions.txt`. The pet's `adopted` flag remains `false` (`Available for Adoption`), and no certificate is generated.

### Gender Feature
**Q36. Why did you add `gender` to `Animal` instead of separately inside `Dog` and `Cat`?**
Because both dogs and cats have a gender. Putting `private String gender;` with `getGender()` and `setGender()` in the parent `Animal` class lets `Dog` and `Cat` inherit it automatically without duplicating code.

**Q37. How is `gender` encapsulated and validated in `Animal.java`?**
`gender` is declared `private` in `Animal.java`. `getGender()` returns it, and `setGender(String gender)` checks if the value is `null` or blank—setting `"Not Specified"` if empty, or storing the trimmed string otherwise.

**Q38. How does the Admin choose a pet's gender during registration?**
In `PetRegistrationPanel.createFormPanel()`, `genderComboBox` (`JComboBox<String>`) offers `"Male"` and `"Female"`. When **Register Pet** is clicked, `handleRegisterPet()` reads the selected item and sets it via `newPet.setGender(gender)` before calling `petService.registerPet(newPet)`.

**Q39. How is `gender` saved in `pets.txt` and displayed across the Swing GUI?**
`FileStorageUtil.savePets()` writes `pet.getGender()` as the 7th `|`-separated field in `pets.txt`, and `loadPets()` restores it via `pet.setGender(...)` on startup. It is displayed in the `"Gender"` column of `PetRegistrationPanel`, `PetListPanel`, and `PetSearchPanel`, and as a `Gender:` row in `PetDetailsDialog`.

**Q40. What happens if an existing `pets.txt` file has older 6-column records without `gender`?**
`FileStorageUtil.loadPets()` still accepts lines with at least 6 fields (`fields.length < 6`), checks `if (fields.length >= 7)`, and falls back to `"Not Specified"` when the 7th field is missing—keeping old records backward compatible.

---

## 12. CODE NAVIGATION INDEX

| Viva Question / Concept | Exact Java Filename | Exact Class Name | Exact Method Name | What to Point Out in the Code |
| :--- | :--- | :--- | :--- | :--- |
| Application entry point & EDT launch | `Main.java` | `Main` | `main` | Native look-and-feel + `SwingUtilities.invokeLater` opening `MainFrame` |
| Single window & screen routing | `MainFrame.java` | `MainFrame` | `MainFrame`, `initializeScreens`, `handleLoginSuccess` | Creates shared services (`new AdoptionService(petService)`), `CardLayout` role routing |
| Interface contract & constant | `Adoptable.java` | `Adoptable` | `isAvailableForAdoption`, `getAdoptionStatus` | `DEFAULT_ADOPTION_FEE = 500.0` and interface methods |
| Abstraction & Encapsulation (Pets) | `Animal.java` | `Animal` | `setAge`, `getSpecies`, `getCareNote`, `syncCounterFromId` | `abstract` class, `private` fields, negative-age guard, `PET-` ID counter sync |
| Inheritance & Overriding (Dog) | `Dog.java` | `Dog` | `getSpecies`, `getCareNote`, `displayDetails` | `extends Animal`, `super(...)`, overridden species & care note |
| Inheritance & Overriding (Cat) | `Cat.java` | `Cat` | `getSpecies`, `getCareNote`, `displayDetails` | `extends Animal`, `super(...)`, overridden species & care note |
| Polymorphism in GUI (no `instanceof`) | `PetDetailsDialog.java` | `PetDetailsDialog` | `createDetailsPanel` | Calls `pet.getCareNote()` on `Animal` reference |
| Abstraction & Encapsulation (Accounts) | `UserAccount.java` | `UserAccount` | `checkPassword`, `getRole`, `getDashboardTitle` | `abstract` class delegating password check to `PasswordUtil` |
| Role Inheritance (Admin vs User) | `Admin.java`, `User.java` | `Admin`, `User` | `getRole`, `getDashboardTitle`, `syncCounterFromId` | `extends UserAccount`, role strings `"Admin"` / `"User"`, `USR-` counter |
| Polymorphic `ArrayList<UserAccount>` & Auth | `AuthService.java` | `AuthService` | `AuthService`, `login`, `registerUser` | Built-in `admin`, loads `users.txt`, overloaded `registerUser`, saves hashed users |
| Salted SHA-256 Password Hashing | `PasswordUtil.java` | `PasswordUtil` | `hashPassword`, `verifyPassword`, `sha256Hex` | `SecureRandom` salt, `MessageDigest` SHA-256, `HexFormat`, `sha256$salt$hash` |
| Polymorphic `ArrayList<Animal>` & Overloading | `PetService.java` | `PetService` | `PetService`, `registerPet`, `savePets`, `findPets` | Loads `pets.txt`, saves on register, 4 overloaded `findPets` methods |
| Adoption Workflow & Status Persistence | `AdoptionService.java` | `AdoptionService` | `submitAdoptionRequest`, `approveRequest`, `rejectRequest` | Validation, `adoptions.txt` & `pets.txt` updates, certificate call |
| Custom Checked Exceptions | `InvalidLoginException.java`, `InvalidAdoptionException.java`, `AlreadyAdoptedException.java` | `InvalidLoginException`, `InvalidAdoptionException`, `AlreadyAdoptedException` | Constructors | `extends Exception` used for business validation |
| File Handling (`FileReader`/`FileWriter`) | `FileStorageUtil.java` | `FileStorageUtil` | `loadPets`, `savePets`, `loadUsers`, `saveUsers`, `loadAdoptions`, `saveAdoptions` | `File`, `BufferedReader`, `BufferedWriter`, `try-with-resources`, `line.split("\\|", -1)` |
| Adoption Certificate Generation | `FileStorageUtil.java` | `FileStorageUtil` | `generateAdoptionCertificate` | Creates `certificates/` via `mkdirs()` and writes `certificate_<AdoptionID>.txt` |
| Admin vs User Dashboards | `AdminDashboardPanel.java`, `UserDashboardPanel.java` | `AdminDashboardPanel`, `UserDashboardPanel` | `createContentCards`, `loadSession` | Admin (`availableOnly = false`) vs User (`availableOnly = true`) |
| Admin Approval / Rejection UI | `AdminAdoptionRequestsPanel.java` | `AdminAdoptionRequestsPanel` | `handleApprove`, `handleReject` | Calls `approveRequest` / `rejectRequest` inside `try-catch`, refreshes table |
| User Request Submission UI | `AdoptionRequestDialog.java` | `AdoptionRequestDialog` | `handleSubmit` | Pre-filled user info, catches `AlreadyAdoptedException | InvalidAdoptionException` |
| Pet Gender Encapsulation | `Animal.java` | `Animal` | `getGender`, `setGender` | `private String gender`, defaults null/blank to `"Not Specified"` |
| Gender Selection in Pet Registration | `PetRegistrationPanel.java` | `PetRegistrationPanel` | `createFormPanel`, `handleRegisterPet`, `clearForm`, `refreshPetTable` | `genderComboBox` (`"Male"`, `"Female"`), `newPet.setGender(gender)`, `"Gender"` table column |
| Saving & Loading Gender + Old Records | `FileStorageUtil.java` | `FileStorageUtil` | `savePets`, `loadPets` | 7th field in `pets.txt`, defaults to `"Not Specified"` if `fields.length < 7` |
| Gender Display in Pet Lists & Details | `PetListPanel.java`, `PetSearchPanel.java`, `PetDetailsDialog.java` | `PetListPanel`, `PetSearchPanel`, `PetDetailsDialog` | `refreshList`, `populateTable`, `createDetailsPanel` | `"Gender"` column in `JTable`s and `Gender:` label with `pet.getGender()` |

---

## LAST-MINUTE VIVA REVISION

### 10-Second Summary Points
- **What is it?** A Java 21 Swing desktop Pet Adoption System with Admin & User roles and text-file persistence (no JDBC/database).
- **Default Admin Login:** `admin` / `admin123` (created in `AuthService` constructor).
- **Files Created Automatically:** `pets.txt`, `users.txt`, `adoptions.txt`, and `certificates/certificate_<AdoptionID>.txt`.
- **Password Format:** `sha256$<saltHex>$<hashHex>` (`PasswordUtil` — never plain text).
- **ID Prefixes:** `PET-101+` (`Animal`), `USR-101+` (`User`), `ADP-1001+` (`Adoption`), synced on startup via `syncCounterFromId()`.
- **Pet Gender:** Stored as `private String gender` in `Animal` (`"Male"`, `"Female"`, or `"Not Specified"` for old 6-column `pets.txt` records).

### Key Code Locations to Open Quickly During Viva
1. **Entry point:** `src/main/Main.java` → `main()`
2. **Screen switching & service wiring:** `src/ui/MainFrame.java` → `MainFrame()`, `handleLoginSuccess()`
3. **Abstraction + Interface + Encapsulation:** `src/interfaces/Adoptable.java` & `src/model/Animal.java` → `setAge()`, `getGender()`, `setGender()`, `getCareNote()`
4. **Inheritance + Overriding:** `src/model/Dog.java` & `src/model/Cat.java` → `getSpecies()`, `getCareNote()`
5. **Runtime Polymorphism in UI:** `src/ui/PetDetailsDialog.java` → `pet.getCareNote()`
6. **Method Overloading + `ArrayList`:** `src/service/PetService.java` → `findPets(...)` (4 overloads)
7. **Login + Hashing:** `src/service/AuthService.java` → `login()`, `registerUser()` & `src/util/PasswordUtil.java` → `hashPassword()`, `verifyPassword()`
8. **Approval + Pet Status + Certificate Trigger:** `src/service/AdoptionService.java` → `approveRequest()`
9. **File I/O + Certificate Writer:** `src/util/FileStorageUtil.java` → `loadPets()`, `savePets()`, `loadUsers()`, `saveUsers()`, `loadAdoptions()`, `saveAdoptions()`, `generateAdoptionCertificate()`
