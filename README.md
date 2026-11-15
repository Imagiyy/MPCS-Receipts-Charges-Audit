# R&C Generator (வரவுகள் / வழங்கல்கள் தணிக்கை அறிக்கை செயலி)
### *Primary Milk Producers Cooperative Society Receipts & Charges Audit System*
**Trilingual Cooperative Accounting & Audit Suite · Android & Standalone Windows Desktop**

[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Windows%20Desktop-blue.svg)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2+-purple.svg)](#)
[![Language](https://img.shields.io/badge/Languages-Tamil%20%7C%20English%20%7C%20Hindi-brightgreen.svg)](#)
[![Math](https://img.shields.io/badge/Arithmetic-Exact%20BigDecimal%20(Scale%202)-orange.svg)](#)
[![Audit](https://img.shields.io/badge/Status-100%25%20Balanced%20%26%20Verified-success.svg)](#)

---

## 1. Overview & Purpose

The **R&C Generator** is a specialized, production-ready audit accounting platform built specifically for auditors, inspecting officers, and secretaries of **Primary Milk Producers' Cooperative Societies (MPCS / தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கங்கள் / प्राथमिक दुग्ध उत्पादक सहकारी समिति)**.

The application ingests annual accumulated ledger figures and automates the production of the complete statutory audit report matching official cooperative audit standards:

1. **Official Receipts & Charges (R&C) Statement (வரவுகள் / வழங்கல்கள் அறிக்கை)**: Two-page comparative statement layout with S.No, Ledger Folio No, Particulars in 3 languages, Schedule No, Current Year, and Comparative Previous Year columns.
2. **Sundry Debtors Roll-Forward Schedule (Schedule 5 - வரவேண்டிய இனங்கள் இருப்பு அறிக்கை)**: Head-wise roll-forward tracking opening balance, additions/disbursements, collections, and closing dues.
3. **Sundry Creditors Roll-Forward Schedule (Schedule 6 - கொடுபட வேண்டியது இருப்பு அறிக்கை)**: Head-wise roll-forward tracking opening balance, additions/received amounts, payments, and closing liabilities.
4. **Itemized Schedules 1, 8, & 9**: Detailed breakdowns for Miscellaneous Incomes (Sch 1), Trade Expenses (Sch 8), and Establishment Expenses (Sch 9).
5. **Four-Quadrant Union Account Roll-Forward (ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் அறிக்கை)**: Accounting for previous year dues (Section B), current year gross sales and itemized deductions (Section C), closing pending dues (Section D), and the Expected Bank Receipt tie-out.
6. **Milk Stock Quantity & Value Reconciliation (பால் அளவு மற்றும் மதிப்பு ஒப்புரவு அறிக்கை)**: Full stock reconciliation tracking purchase, local sale, union dispatch, employee free milk, and derived shortage/excess valuation.
7. **Bank Reconciliation & Cash Tie-out (வங்கி மற்றும் கைரொக்கம் ஒப்புரவு அறிக்கை)**: Passbook reconciliation with contra handling (withdrawals and cash deposits) ensuring zero unreconciled variance with physical cash in hand.
8. **Automated Audit Check Engine**: 10 statutory validation rules (PASS / WARNING / FAIL) with real-time discrepancy detection.
9. **Multi-Format Export Engine**:
   - High-fidelity **A4 Landscape PDF Audit Reports** rendered with bundled Google **Noto Sans Tamil** and **Noto Sans Devanagari** TrueType fonts for native conjunct letter shaping.
   - Multi-worksheet **Excel XML Spreadsheets** (`.xml` / `.xls`) with tailored cooperative accounting styles.

---

## 2. Downloads & Running the Application

### A. Standalone Windows Desktop App
The desktop application requires **no installation** and runs on Windows 10, Windows 11, and Windows Server (64-bit and 32-bit).

* **Download Package**: Grab `RCGenerator-Windows-1.0.0.zip` or `RCGenerator.exe` from the [Latest Releases](https://github.com/Imagiyy/r-cgenerator/releases).
* **Launch Options**:
  - **Option 1**: Double-click **`RCGenerator.exe`** (standalone Windows PE executable).
  - **Option 2**: Double-click **`RCGenerator.bat`** (automated Java environment detector and launcher).
  - **Option 3**: Run the fat JAR directly: `java -jar RCGenerator-standalone-1.0.0.jar`.

### B. Linux & macOS Desktop
Run directly using the cross-platform standalone JAR:
```bash
java -jar desktop/build/libs/RCGenerator-standalone-1.0.0.jar
# OR launch with Gradle:
./gradlew :desktop:run
```

### C. Android Mobile Application
Download and install **`app-release.apk`** from [Releases](https://github.com/Imagiyy/r-cgenerator/releases) onto any Android device (Android 8.0+ / API 26+).

---

## 3. Trilingual Capability (தமிழ் | English | हिन्दी)

The application features full trilingual support across both the Android mobile app and the Windows desktop app:

| Language | Cooperative Name | Core Statement Name |
| :--- | :--- | :--- |
| **தமிழ் (Tamil)** | தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம் | வரவுகள் மற்றும் வழங்கல்கள் தணிக்கை அறிக்கை |
| **English** | Primary Milk Producers Cooperative Society | Receipts and Charges Audit Statement |
| **हिन्दी (Hindi)** | प्राथमिक दुग्ध उत्पादक सहकारी समिति | प्राप्तियां एवं भुगतान लेखा परीक्षा विवरण |

- **Instant Switching**: Switch languages on the fly from the top header dropdown without reloading or losing unsaved work.
- **Embedded Conjunct Fonts**: Ships with offline Google Noto Sans Tamil and Noto Sans Devanagari fonts so that complex conjunct letters (மெய், உயிர்மெய், संयुक्ताक्षर) shape accurately without external network access.
- **Localized Exports**: Export PDFs and Excel sheets in whichever language the auditor or department requires.

---

## 4. The 11 Core Interactive Audit Modules

```
┌────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│ 🥛 R&C GENERATOR  [ Society: TPD 728 Vellore ▼ ] [+ New]  [ Language: தமிழ் ▼ ] [✓ BALANCED] [PDF] [Excel]│
├────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│ [🏠 Dashboard] [🏛 Setup] [🥛 Milk] [📈 Credit] [📉 Debit] [🏭 Union] [🏦 Bank] [📋 R&C] [📊 Sch] [🛡 Audit]│
└────────────────────────────────────────────────────────────────────────────────────────────────────────┘
```

1. **🏠 Executive Dashboard**:
   - Society profile card displaying registration code, village, union, auditor, and financial years.
   - Dynamic Balance Status Banner: Green `✓ BALANCED` when receipts match payments, red `⚠ DIFFERENCE` when out of balance.
   - Cash & Bank tie-out card summarizing closing balances and contra reconciliations.
   - Quick one-click navigation shortcuts to all modules.
2. **🏛 Society Profile Setup**:
   - Trilingual society name, society code (e.g. `TPD 728`), village, union, auditor designation, and audit dates.
   - Multi-society switcher allowing auditors to manage and toggle between multiple societies on the same device.
3. **🥛 Milk Quantity & Value Accounting**:
   - Yearly accumulated purchases, local sales, union dispatch, and employee free milk.
   - Automatic calculation of average purchase rate, local sales rate, balance disposal liters, and derived shortage / excess valuation.
4. **📈 Day Book Credit (Part 1 - Incomes & Collections)**:
   - Direct incomes (local sales auto-fill, paisa varavu).
   - Sundry Debtors collection items (cattle feed, by-products, semen, mineral mix, insurance, member advance, secretary advance receivable).
   - Sundry Creditors received items (secretary advance payable, excess, EPF deduction, FBF deduction, loan).
   - Dynamic **"Others – Add Multiple Items"** button with custom head naming and assignment.
5. **📉 Day Book Debit (Part 2 - Expenses & Disbursements)**:
   - Trade expenses (can welding, cleaning materials, others).
   - Establishment & Contingencies expenses (salary, travel, EB bill, pooja, uniform, EPF charges, festival allowances).
   - Standalone **Audit Fee** line item per Tamil cooperative standards.
   - Sundry Debtors paid items (milk disbursement, advances) and Sundry Creditors payments (omissions, EPF/FBF paid).
   - Dynamic **"Others"** button with customizable classifications.
6. **🏭 Four-Quadrant Union Account Roll-Forward**:
   - **Section B (Previous Year Receivables)**: Gross carry-forward, itemized deductions, and calculated net dues.
   - **Section C (Current Year Receivables)**: Gross milk dispatch, classified deductions (Class A: Goods, Class B: Recoveries, Class C: Advances, Class D: Taxes, Class E: Incentives), and calculated net bill.
   - **Section D (Closing Pending Dues)**: Unpaid gross receivable and deductions carried forward to next year.
   - **Bank Realization Formula**:
     $$\text{Expected Bank Receipt} = \text{Prev Net} + \text{Curr Net} - \text{Closing Net Receivable}$$
7. **🏦 Bank & Cash Tie-out**:
   - Reconciles Bank Passbook Opening Balance + Total Credits − Total Debits = Calculated Closing Balance.
   - Bank withdrawals (contra from Day Book Credit 1d) recorded as *Withdrawn Investments* (திரும்பப் பெற்ற முதலீடுகள்) in R&C Payments.
   - Cash deposits into bank (contra from Day Book Debit 2d) recorded as *Investments Made in Bank* (செய்யப்பட்ட முதலீடுகள்) in R&C Receipts.
   - Reconciles physical cash in hand with zero variance.
8. **📋 Official Comparative R&C Statement**:
   - Two-sided audit table (Receipts on left/top, Payments on right/bottom) showing S.No, Folio, Particulars, Schedule No, Current Year, and Previous Year comparative columns.
   - Full balancing equation verified down to ₹ 0.00 difference.
9. **📊 Itemized Schedules 1 through 9**:
   - Schedule 5: Sundry Debtors Roll-Forward (Opening + Payments 5a − Receipts 4a = Closing).
   - Schedule 6: Sundry Creditors Roll-Forward (Opening + Receipts 4b − Payments 5b = Closing).
   - Schedules 1, 8, & 9: Itemized roll-ups for Miscellaneous Income, Trade Expenses, and Establishment Expenses.
10. **🛡 Automated Audit Checks (Rules 1 to 10)**:
    - Rule 1: R&C Statement Balance Invariant.
    - Rule 2: Current Opening Balance == Previous Year Closing Balance.
    - Rule 3: Sundry Debtors Closing Balance Roll-Forward Consistency.
    - Rule 4: Sundry Creditors Closing Balance Roll-Forward Consistency.
    - Rule 5: Milk Stock Quantity Conservation & Shortage Tolerances.
    - Rule 6: Bank Passbook Reconciliation with Day Book Contras.
    - Rule 7: Physical Cash in Hand Closing Balance Tie-out.
    - Rule 8: Union Expected Bank Receipt vs Bank Inflow Realization.
    - Rule 9: Goods Resale at Cost (Zero Margin Verification for Cattle Feed & By-products).
    - Rule 10: Year-on-Year Variance Thresholds (flags heads fluctuating by >25%).
11. **⚙ Dynamic Posting Rules Engine**:
    - Editable head-to-line mapping table allowing auditors to reassign transaction heads to different R&C lines or change debtor/creditor balance effects without writing code.

---

## 5. Mathematical & Financial Invariants

- **Strict Decimal Arithmetic**: No floating-point (`Float` / `Double`) math. Every monetary calculation is performed using `java.math.BigDecimal` with scale = 2 and `RoundingMode.HALF_UP`.
- **Equilibrium Invariant**:
  $$\text{Total Receipts} + \text{Opening Balance} = \text{Total Payments} + \text{Closing Balance}$$
- **Cash and Bank Tie-Out**:
  $$\text{R\&C Closing Balance} = \text{Cash in Hand (Year End)} + \text{Bank Pass Book Closing Balance}$$
- **Sundry Debtors Roll-Forward (வரவேண்டியவை)**:
  $$\text{Closing Debtors} = \text{Opening} + \text{Payments 5a (Additions)} - \text{Receipts 4a (Collections)}$$
- **Sundry Creditors Roll-Forward (கொடுபட வேண்டியவை)**:
  $$\text{Closing Creditors} = \text{Opening} + \text{Receipts 4b (Additions)} - \text{Payments 5b (Payments)}$$

---

## 6. Acceptance Benchmark: TPD 728 Vellore MPCS

The system includes the reference benchmark dataset for **TPD 728 Vellore Primary Milk Producers Cooperative Society**, verified by unit test down to the last paisa (₹ 0.00 difference):

| Metric | Receipts Side | Payments Side |
| :--- | :--- | :--- |
| **Total Turnovers** | ₹ 3,69,82,410.00 | ₹ 3,69,81,170.00 |
| **Opening / Closing Balance** | ₹ 5,388.00 *(Opening)* | ₹ 6,628.00 *(Closing)* |
| **Grand Total** | **₹ 3,69,87,798.00** | **₹ 3,69,87,798.00** |
| **Unreconciled Difference** | **₹ 0.00** | **₹ 0.00** |
| **Balance Status** | **✓ PERFECTLY BALANCED** | **✓ PERFECTLY BALANCED** |

---

## 7. Project Architecture & Building from Source

```
r&cgenerator/
├── app/                      # Android Mobile Application (Jetpack Compose, Material 3)
│   ├── src/main/assets/fonts # Bundled NotoSansTamil.ttf & NotoSansDevanagari.ttf
│   └── src/main/java/com/audit/rcgenerator/
│       ├── domain/model/     # Pure Kotlin JVM Models (100% Android-independent)
│       ├── domain/engine/    # Pure JVM Calculation & Validation Engines
│       └── ui/               # Android Compose Screens & ViewModels
├── desktop/                  # Standalone Windows & Cross-Platform Desktop Module
│   ├── src/main/kotlin/com/audit/rcgenerator/desktop/
│   │   ├── Main.kt           # Desktop Application Entry & FlatLaf Window
│   │   ├── DesktopTabPanels  # Complete 11 Interactive Module Tabs
│   │   ├── DesktopPdfGen     # Standalone PDFBox Report Generator
│   │   └── DesktopExcelGen   # Multi-sheet Excel XML Generator
│   └── scripts/              # Windows Batch Launchers (RCGenerator.bat)
```

### Build Commands

```bash
# 1. Run all unit tests & verify mathematical balance invariants
./gradlew test

# 2. Run the desktop application locally
./gradlew :desktop:run

# 3. Build standalone Fat JAR
./gradlew :desktop:fatJar
# -> Output: desktop/build/libs/RCGenerator-standalone-1.0.0.jar

# 4. Cross-compile standalone Windows .exe
./gradlew :desktop:createExe
# -> Output: desktop/build/launch4j/RCGenerator.exe

# 5. Build full Windows distribution ZIP bundle
./gradlew :desktop:packageDistribution
# -> Output: desktop/build/distributions/RCGenerator-Windows-1.0.0.zip

# 6. Build Android Release APK
./gradlew :app:assembleRelease
# -> Output: app/build/outputs/apk/release/app-release.apk
```

---

## 8. License & Credits

Developed for the **Department of Cooperative Audit** and **Primary Milk Producers' Cooperative Societies**.  
Built with Kotlin, FlatLaf, Apache PDFBox, and Jetpack Compose.
