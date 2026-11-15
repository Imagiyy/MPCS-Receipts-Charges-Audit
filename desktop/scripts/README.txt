================================================================================
R&C GENERATOR - PRIMARY MILK PRODUCERS COOPERATIVE SOCIETY AUDIT SYSTEM
Version 1.0.0
================================================================================

This package contains the standalone Windows application for generating and
auditing Receipts & Charges (வரவுகள் & வழங்கல்கள் / प्राप्तियां और भुगतान)
statements for Primary Milk Producers Cooperative Societies.

HOW TO RUN:
--------------------------------------------------------------------------------
Option 1 (Recommended):
  Double-click `RCGenerator.exe`.
  This launches the standalone Windows application directly.

Option 2 (Batch Launcher):
  Double-click `RCGenerator.bat`.
  This checks your Java runtime and starts the application with optimized settings.

Option 3 (Direct Java Executable JAR):
  Double-click or run from command prompt:
  java -jar RCGenerator-standalone-1.0.0.jar

REQUIREMENTS:
--------------------------------------------------------------------------------
- Windows 10, Windows 11, or Windows Server (64-bit / 32-bit).
- Java Runtime Environment (JRE) version 17 or 21 (Available free from https://adoptium.net).

KEY FEATURES:
--------------------------------------------------------------------------------
1. 100% Exact Financial Math: Strict BigDecimal decimal arithmetic (Scale 2, HALF_UP).
2. Trilingual Support: Seamless switching between தமிழ் (Tamil), English, and हिन्दी (Hindi).
3. Complete 11 Modules:
   - Module 0: Executive Audit Dashboard & Balance Indicator
   - Module 1: Society Profile Setup (Multi-society switching)
   - Module 2: Milk Stock Accounting & Valuation (Shortage/Excess)
   - Module 3: Day Book Credit (Part 1 - Incomes & Collections)
   - Module 4: Day Book Debit (Part 2 - Expenses & Disbursements)
   - Module 5: Union Account (Sections B, C, D & Expected Bank Receipt)
   - Module 6: Bank & Cash Reconciliation (Passbook & Cash Book Tie-out)
   - Module 7: Official Comparative R&C Audit Statement
   - Module 8: Itemized Schedules 1-9 (Debtors, Creditors, Incomes, Expenses)
   - Module 9: Automated Audit Checks (10 Statutory Validation Rules)
   - Module 10: Dynamic Posting Rules Engine
4. Multi-Format Exports:
   - Official A4 Landscape PDF reports with embedded Tamil and Devanagari fonts
   - Multi-tab Excel XML spreadsheets compatible with Microsoft Excel
================================================================================

