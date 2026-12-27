# Blood Donor Finder (Blood-Doner-)

**Android Application Development — Assignments 1, 2 & 3**  
A native Android application built with **Java** and **XML** featuring a warm cream (`#FAF5F0`) and deep blood-red (`#B51F2B`) editorial design system, full light/dark theme support, local authentication, **SQLite database integration**, **custom RecyclerView Adapters**, **Options/Context/Popup Menus**, **Tab Navigation (`TabLayout` + `ViewPager2`)**, and a **Navigation Drawer (`DrawerLayout` + `NavigationView`)**.

## Student Information
- **Student Name:** Areesha Aftab
- **Registration Number:** 24-ARID-891
- **Class:** BSCS-5-C
- **Course:** Android Application Development
- **Project Name:** Blood Donor Finder
- **Repository:** `https://github.com/animevalor7-eng/Blood-Doner-`

---

## 1. Project Introduction
**Blood Donor Finder** helps patients and attendants connect with registered voluntary blood donors quickly by blood group, city, and availability. Built incrementally across Assignments 1–3 on the same Android Studio project (`com.example.blooddoner`), it demonstrates modern Material 3 UI, local persistence, structured adapters, and standard Android navigation patterns.

---

## 2. Assignment 2 Features (Preserved)
- **Welcome / Splash Screen (`MainActivity`):** Editorial emblem, serif title, tagline, highlight strip, and *Get Started* button.
- **Login Screen (`LoginActivity`):** Email/username & password fields, empty-field validation, password toggle, local authentication (`areesha@blooddonor.app` / `Blood@123`).
- **Registration Screen (`RegisterActivity`):** Full name, email, password, confirm password, 4×2 blood group selector (`GridLayout`), full input validation, and local persistence.
- **Forgot & Reset Password (`ForgotPasswordActivity`, `ResetPasswordActivity`):** Email validation, simulated recovery card, matching password validation, and credential update.
- **Dark Editorial Emergency Details (`EmergencyDetailsActivity`):** Near-black emergency view with readiness checklist, pledge dialog, and share Intent.
- **Profile Screen (`ProfileActivity`):** User info, editable blood group picker, live Light/Dark mode switch (`values-night/colors.xml`), and Logout clearing back stack.

---

## 3. Assignment 3 Features (New)
- **Custom RecyclerView Adapters:** `DonorAdapter`, `BloodRequestAdapter`, and `HistoryAdapter` binding custom editorial card layouts (`item_donor.xml`, `item_blood_request.xml`, `item_history.xml`) with click handling and empty states.
- **SQLite Data Integration (`BloodDonorDbHelper`):** `SQLiteOpenHelper` database (`blood_donor_finder.db`) with three relational-style tables (`donors`, `blood_requests`, `donation_history`), seeded initial records, and full CRUD (`insertDonor`, `getAllDonors`, `updateDonor`, `deleteDonor`, `getAllBloodRequests`, `deleteBloodRequest`, `getAllHistory`).
- **Options Menu (`menu_dashboard_options.xml`):** Toolbar actions for `Home`, `Refresh` (reloads SQLite lists), `Notifications`, `Settings`, and `Logout`.
- **Context Menu (`menu_donor_context.xml`):** Long-press any donor card for `View Details`, `Edit Donor`, and `Delete Donor` (real SQLite update/delete + instant stat refresh).
- **Popup Menu (`menu_card_popup.xml`):** Three-dot button on every donor/request card offering `View Details`, `Edit`, `Delete`, and `Share`.
- **Tab Navigation (`TabLayout` + `ViewPager2` + `DashboardPagerAdapter`):** Three live SQLite-backed tabs: **Donors**, **Blood Requests**, and **History**.
- **Navigation Drawer (`DrawerLayout` + `NavigationView`):** Opened via hamburger icon, featuring a branded blood-red header (`nav_header_dashboard.xml`) showing user name, email, and blood group, plus `Home`, `Find Donors`, `Blood Requests`, `Become a Donor`, `Donation History`, `My Profile`, `Settings`, and `Logout`.

---

## 4. Technologies Used
- **Language:** Java (JDK 11)
- **UI Toolkit:** XML Layouts, Material Components (`material:1.14.0`), `ConstraintLayout`, `LinearLayout`, `GridLayout`, `CoordinatorLayout`, `DrawerLayout`, `TabLayout`, `ViewPager2`, `RecyclerView`
- **Local Storage:** SQLite (`SQLiteOpenHelper`) & `SharedPreferences` (`SessionManager`)
- **Resources:** `values/colors.xml`, `values-night/colors.xml`, `values/strings.xml`, `values/themes.xml`, `values-night/themes.xml`, `res/menu/`, and 30+ vector/shape drawables
- **Build Setup:** Gradle Kotlin DSL (`minSdk 28`, `targetSdk 37`, `compileSdk 37`, AGP `9.5.3`)

---

## 5. Application Navigation Flow
```text
MainActivity (Welcome)
  └── LoginActivity
        ├── RegisterActivity ──► LoginActivity
        ├── ForgotPasswordActivity ──► ResetPasswordActivity ──► LoginActivity
        └── DashboardActivity (DrawerLayout + Toolbar Options Menu + Live SQLite Stats)
              ├── NavigationView Drawer (Home / Find Donors / Requests / Become Donor / History / Profile / Settings / Logout)
              ├── Emergency Request Hero Card ──► EmergencyDetailsActivity (Dark Editorial)
              ├── TabLayout + ViewPager2
              │     ├── Tab 1: DonorsFragment (DonorAdapter + ContextMenu + PopupMenu + FAB CRUD)
              │     ├── Tab 2: RequestsFragment (BloodRequestAdapter + PopupMenu ──► EmergencyDetailsActivity)
              │     └── Tab 3: HistoryFragment (HistoryAdapter + SQLite history)
              └── ProfileActivity (Blood Group Edit + Dark Mode Toggle + Logout ──► LoginActivity)
```

---

## 6. How to Open and Run
1. Clone `https://github.com/animevalor7-eng/Blood-Doner-.git`.
2. Open the folder in **Android Studio** and sync Gradle (JDK 11+, Android SDK 37).
3. Run on an emulator or device running **Android 9.0 (API 28)** or higher.
4. Sign in with **`areesha@blooddonor.app`** / **`Blood@123`** (or register a new account).
5. Use the **hamburger icon** for the Navigation Drawer, **tabs** to switch between Donors / Blood Requests / History, **`+` button** to insert a donor into SQLite, **long-press** a donor for the Context Menu, **three-dot icons** for Popup Menus, and **toolbar overflow** for the Options Menu.
