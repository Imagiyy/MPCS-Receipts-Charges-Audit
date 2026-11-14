# R&C Generator (வரவுகள் / வழங்கல்கள் தணிக்கை அறிக்கை செயலி)
**Receipts & Charges Audit Report App for Primary Milk Producers' Cooperative Societies**  
*Platform: Android (Kotlin 2.2+, Jetpack Compose, Material 3, Room, Decimal Arithmetic)*

---

## 1. Overview & Purpose

The **R&C Generator** is an Android application designed specifically for auditors and secretaries of Primary Milk Producers' Cooperative Societies (தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கங்கள்) in Tamil Nadu.

The app ingests annual accumulated head-wise ledger figures and produces:
1. **The Final Audit Receipts & Charges (R&C) Statement** in the standardized Tamil cooperative format (matching the official audit layout with S.No, Ledger Folio No, Particulars in Tamil & English, Schedule No, Current Year, and Comparative Previous Year columns).
2. **Sundry Debtors Schedule (Schedule 5 - வரவேண்டிய இனங்கள் இருப்பு அறிக்கை)** with opening, additions, collections, and closing balances.
3. **Sundry Creditors Schedule (Schedule 6 - கொடுபட வேண்டியது இருப்பு அறிக்கை)** with opening, additions, payments, and closing balances.
4. **Union Account Roll-Forward Statement (ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் அறிக்கை)** with gross milk sales, classified bill deductions (Classes A to E), net bill, realization, and closing receivable.
5. **Milk Quantity & Value Reconciliation (பால் அளவு மற்றும் மதிப்பு ஒப்புரவு அறிக்கை)** with purchase, local sale, union sale, employee free milk, and derived shortage/excess valuation.
6. **Bank Reconciliation & Cash Tie-out (வங்கி மற்றும் கைரொக்கம் ஒப்புரவு அறிக்கை)** with contra checks (withdrawals and deposits) and zero unreconciled difference validation.
7. **Automated Audit Check Verification Engine** evaluating Rules 1 through 10 (PASS / WARNING / FAIL).
8. **Year-on-Year Variance Table** flagging any head fluctuating by more than 25% or newly introduced/discontinued.
9. **Export Engine**:
   - High-resolution, multi-page **PDF Audit Report** drawn with the bundled Google **Noto Sans Tamil** font so that conjunct letters (மெய், உயிர்மெய் எழுத்துக்கள்) render flawlessly offline.
   - Tabular **Excel Spreadsheet** (`.xls`) with multi-worksheet support.
   - Instant sharing via Android Share Sheet (`Intent.ACTION_SEND`).

---

## 2. Core Accounting & Mathematical Invariants

- **Strict Decimal Arithmetic**: No floating-point (`Float`/`Double`) arithmetic is used for financial calculations. All monetary computations are performed using `java.math.BigDecimal` with scale = 2 and `RoundingMode.HALF_UP`.
- **Equilibrium Invariant**:
  $$\text{Total Receipts} + \text{Opening Balance} = \text{Total Payments} + \text{Closing Balance}$$
  The current-year opening balance must equal the previous-year closing balance.
- **Cash and Bank Tie-Out**:
  $$\text{R\&C Closing Balance} = \text{Cash in Hand (Year End)} + \text{Bank Pass Book Closing Balance}$$
  Any unreconciled discrepancy is flagged as an error and blocks final report sign-off.
- **Contra Entries**:
  - Bank withdrawals (Part 1d Day Book) vs Bank passbook debits.
  - Cash deposits (Part 2d Day Book) vs Bank passbook credits.
  Contras are excluded from R&C lines and verified against each other in the cash/bank tie-out.
- **Sundry Debtors Roll-Forward (வரவேண்டியவை)**:
  $$\text{Debtor Closing} = \text{Opening} + \text{Payments 5a (Additions)} - \text{Receipts 4a (Collections)}$$
- **Sundry Creditors Roll-Forward (கொடுபட வேண்டியவை)**:
  $$\text{Creditor Closing} = \text{Opening} + \text{Receipts 4b (Additions)} - \text{Payments 5b (Payments)}$$

---

## 3. Acceptance Test: TPD 728 (2024–25)

The application includes the complete reference acceptance dataset for **TPD 728 Thottiyam Primary Milk Producers Cooperative Society**, verified by unit test down to the last paisa (₹ 0.00 difference):

| Metric | Current Year (2024–25) | Comparative Previous Year (2023–24) |
|---|---|---|
| **Total Receipts (மொத்த வரவு)** | **₹ 36,380,328.40** | **₹ 36,621,949.87** |
| **Opening Balance (தொடக்க இருப்பு)** | **₹ 5,388.00** | ₹ 0.00 |
| **Grand Total Receipts (மொத்தம்)** | **₹ 36,385,716.40** | **₹ 36,627,337.87** |
| **Total Payments (மொத்த செலவு)** | **₹ 36,383,626.40** | **₹ 36,628,539.57** |
| **Closing Balance (இறுதி இருப்பு)** | **₹ 2,090.00** | **₹ 5,388.00** |
| **Grand Total Payments (மொத்தம்)** | **₹ 36,385,716.40** | **₹ 36,633,927.57** |
| **Balance Equilibrium Status** | **BALANCED (₹ 0.00 diff)** | **BALANCED** |
| **Cattle Feed Resale = Purchase (Rule 5)** | **₹ 139,419.36** | ₹ 145,200.00 |
| **By-Products Resale = Purchase (Rule 5)** | **₹ 38,487.48** | ₹ 42,100.00 |
| **Cash & Bank Physical Closing (Rule 4)** | **₹ 2,090.00 (₹ 0.00 diff)** | – |

---

## 4. Responses to Section 9 Open Points (Auditor Clarifications)

1. **Direction of Debtors & Creditors**:
   - **Debtors** $\rightarrow$ **வரவேண்டிய இனங்கள்**: Assets / amounts owed to the society. Collections reduce the debtor balance (Receipts 4a), disbursements increase the debtor balance (Payments 5a).
   - **Creditors** $\rightarrow$ **கொடுபட வேண்டியது**: Liabilities / amounts owed by the society. Receipts increase the creditor balance (Receipts 4b), settlements reduce the creditor balance (Payments 5b).
2. **Closing Balance and Contra Treatment**:
   - Confirmed: R&C closing balance matches `Cash in Hand + Bank Pass Book Closing Balance`.
   - Confirmed: Bank withdrawals and direct cash deposits are treated as contra entries and excluded from R&C line totals.
3. **Union Deduction Classification**:
   - **Class A**: Goods supplied (Cattle feed, Mineral mixture, Semen FSS, By-product, Vetfen 600 medicine) $\rightarrow$ Payments 3b/3c/3d. When resold at cost, also generates matching Receipts 2d/2e.
   - **Class B**: Recoveries (Anna fund, NLM insurance, Kalaignar fund, Flag day, Ex gratia) $\rightarrow$ Payments 5a.
   - **Class C**: Advance recovery $\rightarrow$ Payments 5b (reduces Union advance).
   - **Class D**: Tax (TDS Q) $\rightarrow$ Payments 5a (TDS receivable).
   - **Class E**: MPCS incentive (supports plus/minus toggle; if positive addition, reduces net deductions), N2 (Liquid Nitrogen for artificial insemination).
4. **Offsetting Entries**:
   - Free milk to employees: Value recorded in Receipts 2c with employee benefit in establishment expenses.
   - Milk shortage: Value in Receipts 3 with shortage debtor in Payments 5a.
5. **Audit Fees Line**:
   - Audit fee is rendered as its own distinct line item (Payments line 2b), adhering to the Tamil cooperative audit standard format.
6. **Head-wise Entry**:
   - Both head-wise and total entry are supported, with head-wise recommended for Schedule 5 & 6 roll-forwards.
7. **Acceptance Test Data**:
   - Pre-loaded in `SampleData.kt` and loadable with one click on the Dashboard.

---

## 5. Build, Test & APK Generation

### Running the Acceptance & Calculation Engine Tests
```bash
./gradlew test
```
*Output: `BUILD SUCCESSFUL` with all 10 validation rules and TPD 728 acceptance criteria passing.*

### Building the Debug APK
```bash
./gradlew assembleDebug
```
*Generated APK location: `app/build/outputs/apk/debug/app-debug.apk`*

