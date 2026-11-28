# 🥛 R&C Generator
### வரவுகள் / வழங்கல்கள் தணிக்கை அறிக்கை செயலி

Trilingual/Bilingual **Receipts & Charges (`வரவுகள் / வழங்கல்கள்`)** statutory audit suite for Primary Milk Producers Cooperative Societies (MPCS) across **Android** (Jetpack Compose) and **Desktop** (Kotlin + FlatLaf).

[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20JVM-2563eb?style=for-the-badge)](https://github.com/Imagiyy/MPCS-Receipts-Charges-Desktop-Android/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2%2B%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](build.gradle.kts)
[![Math](https://img.shields.io/badge/Math-BigDecimal%20(Scale%202)-0f766e?style=for-the-badge)](#mathematical-invariants--benchmark)
[![License](https://img.shields.io/badge/License-All%20Rights%20Reserved-475569?style=for-the-badge)](#license--contact)

```mermaid
flowchart LR
    A["Milk Stock &<br/>Society Profile"] --> B["Day Book Credit (Part 1)<br/>& Debit (Part 2)"]
    B --> C["4-Quadrant Union A/C<br/>& Bank/Cash Contras"]
    C --> D["Comparative R&C +<br/>Schedules 1–9 + 10 Rules"]
    D --> E["A4 Tamil/English PDF<br/>& Excel XML Exports"]
```

---

## ⚡ Quickstart & Builds

Download pre-built binaries (`RCGenerator.exe`, `.jar`, `.apk`) from the public release repo [**Imagiyy/MPCS-Receipts-Charges-Desktop-Android**](https://github.com/Imagiyy/MPCS-Receipts-Charges-Desktop-Android/releases), or build locally with **JDK 17+**:

```bash
git clone https://github.com/Imagiyy/MPCS-Receipts-Charges-Audit.git
cd MPCS-Receipts-Charges-Audit

./gradlew test                  # Verify balance invariants & audit rules
./gradlew :desktop:run          # Launch local JVM FlatLaf desktop app
./gradlew :desktop:fatJar       # -> desktop/build/libs/RCGenerator-standalone-1.0.0.jar
./gradlew :desktop:createExe    # -> desktop/build/launch4j/RCGenerator.exe
./gradlew :app:assembleRelease  # -> app/build/outputs/apk/release/app-release.apk
```

---

## ✨ Key Highlights

- **11 Interactive Audit Modules:** Dashboard, Multi-Society Setup, Milk Stock Reconciliation, Day Book Credit/Debit (`+` custom items), Four-Quadrant Union Account (`Sec B/C/D`), Bank & Cash Tie-out, Comparative R&C Statement, Schedules `1–9`, 10 Statutory Audit Rules, and Dynamic Posting Rules.
- **Exact Financial Mathematics:** All amounts use `BigDecimal` (`scale = 2`, `HALF_UP`) enforcing zero-paisa discrepancies across Cash, Bank, Debtors (`Sch 5`), and Creditors (`Sch 6`).
- **Offline Bilingual UI & Exports (தமிழ் / English):** Instant header toggle backed by bundled `NotoSansTamil.ttf` / `NotoSansDevanagari.ttf` fonts for A4 Landscape PDF (`PDFBox`) and multi-sheet Excel XML outputs.

<details>
<summary>📋 All 11 audit modules, 10 statutory audit checks, and repository structure</summary>

### 10 Automated Statutory Audit Checks
1. R&C Statement balance invariant · 2. Opening Balance == Previous Year Closing · 3. Sundry Debtors roll-forward (`Opening + Payments 5a - Receipts 4a`) · 4. Sundry Creditors roll-forward (`Opening + Receipts 4b - Payments 5b`) · 5. Milk conservation & shortage tolerances · 6. Bank passbook & Day Book contra tie-out · 7. Physical cash closing tie-out · 8. Union expected bank receipt realization · 9. Goods resale at cost check · 10. Year-on-year `>25%` variance flags.

### Project Structure
```text
r&cgenerator/
├── app/       # Android Jetpack Compose UI + domain models, engines & bundled fonts
└── desktop/   # Kotlin FlatLaf desktop UI, DesktopPdfGen (PDFBox), DesktopExcelGen & launchers
```

</details>

---

## 📐 Mathematical Invariants & Benchmark

| Invariant | Equation |
| :--- | :--- |
| **R&C Equilibrium** | `Total Receipts + Opening Balance = Total Payments + Closing Balance` |
| **Cash & Bank Tie-out** | `R&C Closing = Physical Cash + Bank Passbook Closing Balance` |
| **Union Bank Receipt** | `Expected Receipt = Prev Net + Curr Net - Closing Net Receivable` |

Verified on **TPD 728 Vellore MPCS** (`Receipts Turnovers: ₹ 3,69,82,410.00 + Opening ₹ 5,388.00 = ₹ 3,69,87,798.00` vs `Payments + Closing ₹ 6,628.00 = ₹ 3,69,87,798.00`, **`₹ 0.00` discrepancy**).

---

## 📄 License & Contact

**All Rights Reserved © 2026 [Imagiyy](https://github.com/Imagiyy)** (Private source repository; public installers distributed at [rcgenerator-releases](https://github.com/Imagiyy/MPCS-Receipts-Charges-Desktop-Android)).

- **Direct Contact:** [zuwiabrar@gmail.com](mailto:zuwiabrar@gmail.com)
