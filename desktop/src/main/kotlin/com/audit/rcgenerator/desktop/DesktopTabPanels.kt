package com.audit.rcgenerator.desktop

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import java.awt.*
import java.awt.event.ActionListener
import javax.swing.*
import javax.swing.border.CompoundBorder
import javax.swing.border.EmptyBorder
import javax.swing.border.LineBorder
import javax.swing.border.TitledBorder
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.DefaultTableModel

object DesktopTabPanels {

    private val primaryGreen = Color(0x1B, 0x5E, 0x20)
    private val lightGreenBg = Color(0xF1, 0xF8, 0xE9)
    private val passGreen = Color(0x2E, 0x7D, 0x32)
    private val failRed = Color(0xC6, 0x28, 0x28)
    private val warnOrange = Color(0xE6, 0x51, 0x00)

    fun createSectionHeader(title: String, subtitle: String): JPanel {
        val p = JPanel(BorderLayout(0, 4))
        p.isOpaque = false
        p.border = EmptyBorder(6, 6, 12, 6)
        val lblTitle = JLabel(title).apply {
            font = font.deriveFont(Font.BOLD, 15f)
            foreground = primaryGreen
        }
        val lblSub = JLabel(subtitle).apply {
            font = font.deriveFont(Font.PLAIN, 11f)
            foreground = Color.DARK_GRAY
        }
        p.add(lblTitle, BorderLayout.NORTH)
        p.add(lblSub, BorderLayout.SOUTH)
        return p
    }

    fun createSaveButton(title: String, action: ActionListener): JButton {
        return JButton(title).apply {
            font = font.deriveFont(Font.BOLD, 12.5f)
            background = primaryGreen
            foreground = Color.WHITE
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            preferredSize = Dimension(preferredSize.width, 36)
            addActionListener(action)
        }
    }

    /**
     * Dialog showing already saved Sundry Debtors and Creditors in a dropdown (JComboBox).
     * Automatically fills in English & Tamil head names, and allows custom naming.
     * Interlinks payables against receivables and vice-versa.
     */
    private fun showHeadSelectionDialog(
        parent: Component,
        title: String,
        heads: List<SavedHeadOption>,
        filterDebtor: Boolean? = null
    ): Pair<String, String>? {
        val filtered = heads.filter { filterDebtor == null || it.isDebtor == filterDebtor }
        val comboItems = mutableListOf<String>()
        comboItems.add("-- Select from Saved Sundry Heads (Optional) --")
        filtered.forEach { opt ->
            comboItems.add("${opt.fullLabel()} (${opt.nameTa})")
        }

        val cbHeads = JComboBox(comboItems.toTypedArray())
        val tfEn = JTextField(20)
        val tfTa = JTextField(20)

        cbHeads.addActionListener {
            val idx = cbHeads.selectedIndex
            if (idx > 0 && idx - 1 < filtered.size) {
                val chosen = filtered[idx - 1]
                tfEn.text = chosen.nameEn
                tfTa.text = chosen.nameTa
            }
        }

        val formPanel = JPanel(GridLayout(3, 2, 8, 8)).apply {
            border = EmptyBorder(10, 10, 10, 10)
            add(JLabel("Saved Sundry Heads:"))
            add(cbHeads)
            add(JLabel("Head Name (English):"))
            add(tfEn)
            add(JLabel("Head Name (Tamil):"))
            add(tfTa)
        }

        val res = JOptionPane.showConfirmDialog(
            parent,
            formPanel,
            title,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        )

        return if (res == JOptionPane.OK_OPTION) {
            val nameEn = tfEn.text.trim()
            val nameTa = tfTa.text.trim()
            if (nameEn.isNotBlank() || nameTa.isNotBlank()) {
                Pair(nameEn.ifBlank { nameTa }, nameTa.ifBlank { nameEn })
            } else null
        } else null
    }

    // ================= 1. DASHBOARD PANEL =================
    fun createDashboardPanel(
        repository: DesktopAuditRepository,
        onNavigate: (Int) -> Unit
    ): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val lang = repository.getLanguage()
        val strings = AuditStrings.get(lang)
        val calcResult = repository.calculate(project)
        val validation = repository.validate(project, calcResult)
        val stmt = calcResult.statement

        val scrollPanel = JPanel()
        scrollPanel.layout = BoxLayout(scrollPanel, BoxLayout.Y_AXIS)

        // Society Info Card
        val socCard = JPanel(GridLayout(2, 2, 8, 8)).apply {
            border = CompoundBorder(
                TitledBorder(LineBorder(primaryGreen, 1, true), " ${project.profile.societyName(lang)} (${project.profile.societyCode}) "),
                EmptyBorder(8, 10, 8, 10)
            )
            background = Color.WHITE
            add(JLabel("<html><b>${strings.financialYear}:</b> ${project.profile.financialYear} (Comparative: ${project.profile.previousFinancialYear})</html>"))
            add(JLabel("<html><b>${strings.village}:</b> ${project.profile.village(lang)} | <b>${strings.union}:</b> ${project.profile.union(lang)}</html>"))
            add(JLabel("<html><b>${strings.auditorName}:</b> ${project.profile.auditorName.ifBlank { "Unassigned" }}</html>"))
            add(JLabel("<html><b>${strings.auditorDesignation}:</b> ${project.profile.auditorDesignation(lang)} | <b>Date:</b> ${project.profile.auditDate}</html>"))
        }
        scrollPanel.add(socCard)
        scrollPanel.add(Box.createVerticalStrut(12))

        // Balance Banner
        val balBanner = JPanel(BorderLayout()).apply {
            border = CompoundBorder(
                LineBorder(if (stmt.isBalanced) passGreen else failRed, 2, true),
                EmptyBorder(10, 14, 10, 14)
            )
            background = if (stmt.isBalanced) Color(0xE8, 0xF5, 0xE9) else Color(0xFF, 0xEB, 0xEE)
            val title = if (stmt.isBalanced) {
                "✓ R&C STATEMENT BALANCED: Total Receipts + Opening = Total Payments + Closing (₹ ${stmt.grandTotalReceiptsCurrent})"
            } else {
                "✗ R&C STATEMENT UNBALANCED! Balance Difference: ₹ ${stmt.balanceDifference}"
            }
            val lbl = JLabel(title).apply {
                font = font.deriveFont(Font.BOLD, 13f)
                foreground = if (stmt.isBalanced) passGreen else failRed
            }
            add(lbl, BorderLayout.CENTER)
        }
        scrollPanel.add(balBanner)
        scrollPanel.add(Box.createVerticalStrut(12))

        // Totals Grid
        val totalsPanel = JPanel(GridLayout(1, 2, 12, 0)).apply {
            isOpaque = false
            val recPanel = JPanel(BorderLayout(6, 6)).apply {
                border = CompoundBorder(LineBorder(primaryGreen, 1, true), EmptyBorder(10, 12, 10, 12))
                background = Color.WHITE
                add(JLabel("RECEIPTS (வரவுகள்)").apply { font = font.deriveFont(Font.BOLD, 12f); foreground = primaryGreen }, BorderLayout.NORTH)
                val body = JLabel("<html><font size='+1'><b>₹ ${stmt.totalReceiptsCurrent}</b></font><br>" +
                        "Opening Balance: ₹ ${stmt.openingBalanceCurrent}<br>" +
                        "<b>Grand Total: ₹ ${stmt.grandTotalReceiptsCurrent}</b></html>")
                add(body, BorderLayout.CENTER)
            }
            val payPanel = JPanel(BorderLayout(6, 6)).apply {
                border = CompoundBorder(LineBorder(Color(0x0D, 0x47, 0xA1), 1, true), EmptyBorder(10, 12, 10, 12))
                background = Color.WHITE
                add(JLabel("PAYMENTS / CHARGES (செலவுகள் / வழங்கல்கள்)").apply { font = font.deriveFont(Font.BOLD, 12f); foreground = Color(0x0D, 0x47, 0xA1) }, BorderLayout.NORTH)
                val body = JLabel("<html><font size='+1'><b>₹ ${stmt.totalPaymentsCurrent}</b></font><br>" +
                        "Closing Balance: ₹ ${stmt.closingBalanceCurrent}<br>" +
                        "<b>Grand Total: ₹ ${stmt.grandTotalPaymentsCurrent}</b></html>")
                add(body, BorderLayout.CENTER)
            }
            add(recPanel)
            add(payPanel)
        }
        scrollPanel.add(totalsPanel)
        scrollPanel.add(Box.createVerticalStrut(12))

        // Cash & Bank Tie-out & Audit Summary
        val tieOut = calcResult.cashAndBankTieOut
        val checks = validation.results
        val passCount = checks.count { it.status == AuditStatus.PASS }
        val warnCount = checks.count { it.status == AuditStatus.WARNING }
        val failCount = checks.count { it.status == AuditStatus.FAIL }

        val secPanel = JPanel(GridLayout(1, 2, 12, 0)).apply {
            isOpaque = false
            val tbCard = JPanel(BorderLayout(6, 6)).apply {
                border = CompoundBorder(LineBorder(Color.LIGHT_GRAY, 1, true), EmptyBorder(10, 12, 10, 12))
                background = Color.WHITE
                val statusText = if (tieOut.unreconciledDifference.compareTo(java.math.BigDecimal.ZERO) == 0) "<font color='#2e7d32'>✓ Reconciled (Diff: ₹ 0.00)</font>" else "<font color='#c62828'>✗ Diff: ₹ ${MoneyUtils.format(tieOut.unreconciledDifference)}</font>"
                add(JLabel("<html><b>Cash & Bank Tie-out:</b> $statusText</html>").apply { font = font.deriveFont(Font.BOLD, 12f) }, BorderLayout.NORTH)
                val tbBody = JLabel("<html>Cash: ₹ ${MoneyUtils.format(tieOut.cashInHandClosing)} | Passbook: ₹ ${MoneyUtils.format(tieOut.bankPassBookClosing)}<br>" +
                        "Physical Closing: ₹ ${MoneyUtils.format(tieOut.physicalTotalClosing)} | R&C Closing: ₹ ${MoneyUtils.format(tieOut.rcClosingBalance)}</html>")
                add(tbBody, BorderLayout.CENTER)
            }
            val auditCard = JPanel(BorderLayout(6, 6)).apply {
                border = CompoundBorder(LineBorder(Color.LIGHT_GRAY, 1, true), EmptyBorder(10, 12, 10, 12))
                background = Color.WHITE
                add(JLabel("Automated Audit Checks (Rules 1-10)").apply { font = font.deriveFont(Font.BOLD, 12f); foreground = primaryGreen }, BorderLayout.NORTH)
                val acBody = JLabel("<html><font color='#2e7d32'><b>$passCount Passed</b></font> | " +
                        "<font color='#e65100'><b>$warnCount Warnings</b></font> | " +
                        "<font color='#c62828'><b>$failCount Failed</b></font><br>" +
                        "Click 'Audit Verification Checks' tab to view rule details and YoY variance.</html>")
                add(acBody, BorderLayout.CENTER)
            }
            add(tbCard)
            add(auditCard)
        }
        scrollPanel.add(secPanel)
        scrollPanel.add(Box.createVerticalStrut(14))

        // Navigation Shortcuts
        val navPanel = JPanel(GridLayout(2, 5, 8, 8)).apply {
            isOpaque = false
            border = CompoundBorder(TitledBorder(LineBorder(Color.LIGHT_GRAY, 1, true), " Quick Module Access "), EmptyBorder(8, 8, 8, 8))
            val btnNames = listOf(
                "🏛 Society Setup" to 1,
                "🥛 Milk Data" to 2,
                "📈 Day Book Credit" to 3,
                "📉 Day Book Debit" to 4,
                "🏭 Union Account" to 5,
                "🏦 Bank & Cash" to 6,
                "📋 R&C Statement" to 7,
                "📊 Schedules 1-9" to 8,
                "🛡 Audit Checks" to 9,
                "⚙ Posting Rules" to 10
            )
            for ((name, tabIdx) in btnNames) {
                val btn = JButton(name).apply {
                    isFocusPainted = false
                    cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    addActionListener { onNavigate(tabIdx) }
                }
                add(btn)
            }
        }
        scrollPanel.add(navPanel)

        panel.add(JScrollPane(scrollPanel).apply { border = null }, BorderLayout.CENTER)
        return panel
    }

    // ================= 2. SOCIETY SETUP PANEL =================
    fun createSocietySetupPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val prof = project.profile
        val lang = repository.getLanguage()
        val strings = AuditStrings.get(lang)

        val formPanel = JPanel(GridBagLayout())
        formPanel.isOpaque = false
        val gbc = GridBagConstraints().apply {
            insets = Insets(5, 5, 5, 5)
            anchor = GridBagConstraints.WEST
            fill = GridBagConstraints.HORIZONTAL
        }

        fun addRow(row: Int, label: String, comp: JComponent) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25
            formPanel.add(JLabel(label).apply { font = font.deriveFont(Font.BOLD, 11.5f) }, gbc)
            gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.75
            formPanel.add(comp, gbc)
        }

        val tfCode = JTextField(prof.societyCode, 20)
        val tfNameTa = JTextField(prof.societyNameTa, 20)
        val tfNameEn = JTextField(prof.societyNameEn, 20)
        val tfVillageTa = JTextField(prof.villageTa, 20)
        val tfVillageEn = JTextField(prof.villageEn, 20)
        val tfUnionTa = JTextField(prof.unionTa, 20)
        val tfUnionEn = JTextField(prof.unionEn, 20)
        val tfFY = JTextField(prof.financialYear, 15)
        val tfPrevFY = JTextField(prof.previousFinancialYear, 15)
        val tfAuditorName = JTextField(prof.auditorName, 20)
        val tfDesigTa = JTextField(prof.auditorDesignationTa, 20)
        val tfDesigEn = JTextField(prof.auditorDesignationEn, 20)
        val tfDate = JTextField(prof.auditDate, 15)

        addRow(0, "Society Code (சங்க குறியீடு):", tfCode)
        addRow(1, "Society Name (Tamil):", tfNameTa)
        addRow(2, "Society Name (English):", tfNameEn)
        addRow(3, "Village (Tamil):", tfVillageTa)
        addRow(4, "Village (English):", tfVillageEn)
        addRow(5, "Milk Union (Tamil):", tfUnionTa)
        addRow(6, "Milk Union (English):", tfUnionEn)
        addRow(7, "Current Financial Year:", tfFY)
        addRow(8, "Previous Financial Year:", tfPrevFY)
        addRow(9, "Auditor Name:", tfAuditorName)
        addRow(10, "Auditor Designation (Tamil):", tfDesigTa)
        addRow(11, "Auditor Designation (English):", tfDesigEn)
        addRow(12, "Audit Date:", tfDate)

        val btnSave = createSaveButton("✓ Save Society Setup") {
            val updated = prof.copy(
                societyCode = tfCode.text.trim(),
                societyNameTa = tfNameTa.text.trim(),
                societyNameEn = tfNameEn.text.trim(),
                villageTa = tfVillageTa.text.trim(),
                villageEn = tfVillageEn.text.trim(),
                unionTa = tfUnionTa.text.trim(),
                unionEn = tfUnionEn.text.trim(),
                financialYear = tfFY.text.trim(),
                previousFinancialYear = tfPrevFY.text.trim(),
                auditorName = tfAuditorName.text.trim(),
                auditorDesignationTa = tfDesigTa.text.trim(),
                auditorDesignationEn = tfDesigEn.text.trim(),
                auditDate = tfDate.text.trim()
            )
            repository.updateActiveProject(project.copy(profile = updated))
            JOptionPane.showMessageDialog(panel, "Society setup saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        val scroll = JScrollPane(formPanel).apply { border = null }
        panel.add(createSectionHeader("🏛 Society Setup (சங்க விவரங்கள்)", "Manage cooperative society profile details, geographical tags, and audit credentials"), BorderLayout.NORTH)
        panel.add(scroll, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 3. MILK DATA PANEL =================
    fun createMilkDataPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val m = project.milkData

        val form = JPanel(GridLayout(8, 2, 8, 8)).apply {
            border = CompoundBorder(LineBorder(Color.LIGHT_GRAY, 1, true), EmptyBorder(12, 12, 12, 12))
            background = Color.WHITE
        }

        val tfPurchLitres = JTextField(m.purchaseLitres, 12)
        val tfPurchAmt = JTextField(m.purchaseAmount, 12)
        val tfLocalLitres = JTextField(m.localSaleLitres, 12)
        val tfLocalAmt = JTextField(m.localSaleAmount, 12)
        val tfUnionLitres = JTextField(m.unionSaleLitres, 12)
        val tfUnionAmt = JTextField(m.unionSaleGrossAmount, 12)
        val tfFreeLitres = JTextField(m.freeMilkLitres, 12)
        val tfFreeAmt = JTextField(m.freeMilkAmount, 12)

        form.add(JLabel("Milk Purchase Litres (கொள்முதல் லிட்டர்):"))
        form.add(tfPurchLitres)
        form.add(JLabel("Milk Purchase Amount ₹ (கொள்முதல் தொகை):"))
        form.add(tfPurchAmt)
        form.add(JLabel("Local Milk Sale Litres (உள்ளூர் விற்பனை லிட்டர்):"))
        form.add(tfLocalLitres)
        form.add(JLabel("Local Milk Sale Amount ₹ (உள்ளூர் விற்பனை தொகை):"))
        form.add(tfLocalAmt)
        form.add(JLabel("Union Milk Sale Litres (ஒன்றிய விற்பனை லிட்டர்):"))
        form.add(tfUnionLitres)
        form.add(JLabel("Union Milk Gross Amount ₹ (ஒன்றிய மொத்த விற்பனை):"))
        form.add(tfUnionAmt)
        form.add(JLabel("Free Milk to Employees Litres (இலவச பால் லிட்டர்):"))
        form.add(tfFreeLitres)
        form.add(JLabel("Free Milk to Employees Amount ₹ (இலவச பால் மதிப்பு):"))
        form.add(tfFreeAmt)

        val btnSave = createSaveButton("✓ Save & Recompute Milk Stock") {
            val updated = m.copy(
                purchaseLitres = tfPurchLitres.text.trim(),
                purchaseAmount = tfPurchAmt.text.trim(),
                localSaleLitres = tfLocalLitres.text.trim(),
                localSaleAmount = tfLocalAmt.text.trim(),
                unionSaleLitres = tfUnionLitres.text.trim(),
                unionSaleGrossAmount = tfUnionAmt.text.trim(),
                freeMilkLitres = tfFreeLitres.text.trim(),
                freeMilkAmount = tfFreeAmt.text.trim()
            )
            repository.updateActiveProject(project.copy(milkData = updated))
            JOptionPane.showMessageDialog(panel, "Milk data saved & stock balance recomputed!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        panel.add(createSectionHeader("🥛 Milk Quantity & Value Data (பால் கொள்முதல் மற்றும் விற்பனை)", "Yearly accumulated purchases, union dispatch, local sale, free milk, and derived shortage / excess"), BorderLayout.NORTH)
        panel.add(JScrollPane(form).apply { border = null }, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 4. DAY BOOK CREDIT PANEL =================
    fun createDayBookCreditPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val c = project.dayBookCredit
        val lang = repository.getLanguage()

        val mainBox = JPanel().apply { layout = BoxLayout(this, BoxLayout.Y_AXIS) }

        // Category A: Direct Incomes
        val pDirect = JPanel(GridLayout(1, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category A: Direct Incomes "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfPaisa = JTextField(c.paisaVaravu, 12)
        pDirect.add(JLabel("Paisa Varavu (பைசா வரவு -> Receipts 1):"))
        pDirect.add(tfPaisa)
        mainBox.add(pDirect)
        mainBox.add(Box.createVerticalStrut(10))

        // Category B: Received Items of Sundry Debtors
        val debtorModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        c.debtorReceipts.forEach { debtorModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val debtorTable = JTable(debtorModel)
        val pDebtor = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category B: Sundry Debtors Collections (Receipts 4a - Reduces Debtor) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(debtorTable).apply { preferredSize = Dimension(preferredSize.width, 160) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add Debtor Head (Others)").apply {
                addActionListener {
                    val pair = showHeadSelectionDialog(panel, "Add Debtor Head (Sundry Debtors)", project.getSavedDebtorAndCreditorHeads(), filterDebtor = true)
                    if (pair != null) {
                        debtorModel.addRow(arrayOf("C_NEW_${System.currentTimeMillis() % 1000}", pair.first, "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pDebtor)
        mainBox.add(Box.createVerticalStrut(10))

        // Category C: Received Items of Sundry Creditors
        val creditorModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        c.creditorReceipts.forEach { creditorModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val creditorTable = JTable(creditorModel)
        val pCreditor = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category C: Sundry Creditors Receipts (Receipts 4b - Increases Creditor) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(creditorTable).apply { preferredSize = Dimension(preferredSize.width, 140) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add Creditor Head (Others)").apply {
                addActionListener {
                    val pair = showHeadSelectionDialog(panel, "Add Creditor Head (Sundry Creditors)", project.getSavedDebtorAndCreditorHeads(), filterDebtor = false)
                    if (pair != null) {
                        creditorModel.addRow(arrayOf("C_NEW_${System.currentTimeMillis() % 1000}", pair.first, "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pCreditor)
        mainBox.add(Box.createVerticalStrut(10))

        // Contra
        val pContra = JPanel(GridLayout(1, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(Color.GRAY, 1, true), " Contra: Bank Withdrawals "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfContra = JTextField(c.bankWithdrawalsContra, 12)
        pContra.add(JLabel("Bank-1 Debit Withdrawals (Contra - Not an R&C line):"))
        pContra.add(tfContra)
        mainBox.add(pContra)

        val btnSave = createSaveButton("✓ Save Day Book Credit Entries") {
            val debtors = (0 until debtorModel.rowCount).map { i ->
                HeadEntry(
                    code = debtorModel.getValueAt(i, 0).toString(),
                    nameEn = debtorModel.getValueAt(i, 1).toString(),
                    nameTa = debtorModel.getValueAt(i, 1).toString(),
                    amount = debtorModel.getValueAt(i, 2).toString()
                )
            }
            val creditors = (0 until creditorModel.rowCount).map { i ->
                HeadEntry(
                    code = creditorModel.getValueAt(i, 0).toString(),
                    nameEn = creditorModel.getValueAt(i, 1).toString(),
                    nameTa = creditorModel.getValueAt(i, 1).toString(),
                    amount = creditorModel.getValueAt(i, 2).toString()
                )
            }
            val updated = c.copy(
                paisaVaravu = tfPaisa.text.trim(),
                bankWithdrawalsContra = tfContra.text.trim(),
                debtorReceipts = debtors,
                creditorReceipts = creditors
            )
            repository.updateActiveProject(project.copy(dayBookCredit = updated))
            JOptionPane.showMessageDialog(panel, "Day Book Credit saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        panel.add(createSectionHeader("📈 Day Book Part 1 – Credit Side (வரவுகள்)", "Direct Incomes, Debtor Collections, Creditor Receipts, and Contra entries"), BorderLayout.NORTH)
        panel.add(JScrollPane(mainBox).apply { border = null }, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 5. DAY BOOK DEBIT PANEL =================
    fun createDayBookDebitPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val d = project.dayBookDebit
        val lang = repository.getLanguage()

        val mainBox = JPanel().apply { layout = BoxLayout(this, BoxLayout.Y_AXIS) }

        // Category A: Trade Expenses
        val tradeModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        d.tradeExpenses.forEach { tradeModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val tradeTable = JTable(tradeModel)
        val pTrade = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category A: Trade Expenses (Payments 1 / Schedule 8) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(tradeTable).apply { preferredSize = Dimension(preferredSize.width, 100) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add Trade Expense Head").apply {
                addActionListener {
                    val name = JOptionPane.showInputDialog(panel, "Enter new trade expense head name:")
                    if (!name.isNullOrBlank()) {
                        tradeModel.addRow(arrayOf("D_TRADE_${System.currentTimeMillis() % 1000}", name.trim(), "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pTrade)
        mainBox.add(Box.createVerticalStrut(10))

        // Category A: Establishment & Contingencies Expenses
        val ecModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        d.ecExpenses.forEach { ecModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val ecTable = JTable(ecModel)
        val pEc = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category A: Establishment & Contingencies Expenses (Payments 2 / Schedule 9) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(ecTable).apply { preferredSize = Dimension(preferredSize.width, 160) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add E&C Expense Head").apply {
                addActionListener {
                    val name = JOptionPane.showInputDialog(panel, "Enter new E&C expense head name:")
                    if (!name.isNullOrBlank()) {
                        ecModel.addRow(arrayOf("D_EC_${System.currentTimeMillis() % 1000}", name.trim(), "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pEc)
        mainBox.add(Box.createVerticalStrut(10))

        // Audit Fees
        val pAuditFee = JPanel(GridLayout(1, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Audit Fees (Payments Separate Line) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfAuditFee = JTextField(d.auditFees, 12)
        pAuditFee.add(JLabel("Audit Fees Amount ₹:"))
        pAuditFee.add(tfAuditFee)
        mainBox.add(pAuditFee)
        mainBox.add(Box.createVerticalStrut(10))

        // Category B: Debtor Payments
        val dpModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        d.debtorPayments.forEach { dpModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val dpTable = JTable(dpModel)
        val pDp = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category B: Sundry Debtors Paid Items (Payments 5a - Increases Debtor) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(dpTable).apply { preferredSize = Dimension(preferredSize.width, 120) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add Debtor Payment Head").apply {
                addActionListener {
                    val pair = showHeadSelectionDialog(panel, "Add Debtor Payment Head", project.getSavedDebtorAndCreditorHeads(), filterDebtor = true)
                    if (pair != null) {
                        dpModel.addRow(arrayOf("D_DP_${System.currentTimeMillis() % 1000}", pair.first, "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pDp)
        mainBox.add(Box.createVerticalStrut(10))

        // Category C: Creditor Payments
        val cpModel = DefaultTableModel(arrayOf("Code", "Head Name", "Amount (₹)"), 0)
        d.creditorPayments.forEach { cpModel.addRow(arrayOf(it.code, it.displayName(lang), it.amount)) }
        val cpTable = JTable(cpModel)
        val pCp = JPanel(BorderLayout()).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Category C: Sundry Creditors Paid Items (Payments 5b - Reduces Creditor) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
            add(JScrollPane(cpTable).apply { preferredSize = Dimension(preferredSize.width, 100) }, BorderLayout.CENTER)
            val btnAdd = JButton("+ Add Creditor Payment Head").apply {
                addActionListener {
                    val pair = showHeadSelectionDialog(panel, "Add Creditor Payment Head", project.getSavedDebtorAndCreditorHeads(), filterDebtor = false)
                    if (pair != null) {
                        cpModel.addRow(arrayOf("D_CP_${System.currentTimeMillis() % 1000}", pair.first, "0.00"))
                    }
                }
            }
            add(btnAdd, BorderLayout.SOUTH)
        }
        mainBox.add(pCp)

        val btnSave = createSaveButton("✓ Save Day Book Debit Entries") {
            val trades = (0 until tradeModel.rowCount).map { i ->
                HeadEntry(tradeModel.getValueAt(i, 0).toString(), tradeModel.getValueAt(i, 1).toString(), tradeModel.getValueAt(i, 1).toString(), tradeModel.getValueAt(i, 2).toString())
            }
            val ecs = (0 until ecModel.rowCount).map { i ->
                HeadEntry(ecModel.getValueAt(i, 0).toString(), ecModel.getValueAt(i, 1).toString(), ecModel.getValueAt(i, 1).toString(), ecModel.getValueAt(i, 2).toString())
            }
            val dps = (0 until dpModel.rowCount).map { i ->
                HeadEntry(dpModel.getValueAt(i, 0).toString(), dpModel.getValueAt(i, 1).toString(), dpModel.getValueAt(i, 1).toString(), dpModel.getValueAt(i, 2).toString())
            }
            val cps = (0 until cpModel.rowCount).map { i ->
                HeadEntry(cpModel.getValueAt(i, 0).toString(), cpModel.getValueAt(i, 1).toString(), cpModel.getValueAt(i, 1).toString(), cpModel.getValueAt(i, 2).toString())
            }
            val updated = d.copy(
                tradeExpenses = trades,
                ecExpenses = ecs,
                auditFees = tfAuditFee.text.trim(),
                debtorPayments = dps,
                creditorPayments = cps
            )
            repository.updateActiveProject(project.copy(dayBookDebit = updated))
            JOptionPane.showMessageDialog(panel, "Day Book Debit saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        panel.add(createSectionHeader("📉 Day Book Part 2 – Debit Side (வழங்கல்கள் / செலவுகள்)", "Trade Expenses, E&C Expenses, Audit Fees, Debtor Disbursals, Creditor Reductions"), BorderLayout.NORTH)
        panel.add(JScrollPane(mainBox).apply { border = null }, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 6. UNION ACCOUNT PANEL =================
    fun createUnionAccountPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val u = project.unionData

        val scrollBox = JPanel().apply { layout = BoxLayout(this, BoxLayout.Y_AXIS) }

        // Section B: Previous Year
        val pSecB = JPanel(GridLayout(2, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Section B: Previous Year Receivables & Deductions (Net = Gross - Deds + Add_Amount) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfPrevGross = JTextField(u.prevGross, 12)
        val tfPrevAddAmount = JTextField(u.prevAddAmount, 12)
        pSecB.add(JLabel("Prev_Gross (Gross receivable c/f from prev year):"))
        pSecB.add(tfPrevGross)
        pSecB.add(JLabel("Prev_Add_Amount (Added amount to net):"))
        pSecB.add(tfPrevAddAmount)
        scrollBox.add(pSecB)
        scrollBox.add(Box.createVerticalStrut(10))

        // Section C: Current Year
        val pSecC = JPanel(BorderLayout(6, 6)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Section C: Current Year Union Milk Sales & Deductions (Net = Gross - Deds + Add_Amount) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfCurrGross = JTextField(u.currGross, 12)
        val tfCurrAddAmount = JTextField(u.currAddAmount, 12)
        val pTopC = JPanel(GridLayout(2, 2, 8, 8)).apply {
            isOpaque = false
            add(JLabel("Curr_Gross (Current year gross union sales):"))
            add(tfCurrGross)
            add(JLabel("Curr_Add_Amount (Added amount to net):"))
            add(tfCurrAddAmount)
        }
        pSecC.add(pTopC, BorderLayout.NORTH)

        // Itemized deductions
        val dedModel = DefaultTableModel(arrayOf("ID", "Deduction Class", "Name", "Amount (₹)"), 0)
        u.currDeductions.forEach { dedModel.addRow(arrayOf(it.id, it.deductionClass.name, it.nameEn, it.amount)) }
        val dedTable = JTable(dedModel)
        pSecC.add(JScrollPane(dedTable).apply { preferredSize = Dimension(preferredSize.width, 160) }, BorderLayout.CENTER)

        val btnAddDed = JButton("+ Add Custom Item (Saved Heads / New)").apply {
            addActionListener {
                val pair = showHeadSelectionDialog(panel, "Add Union Item (Deduction / Addition)", project.getSavedDebtorAndCreditorHeads())
                if (pair != null) {
                    dedModel.addRow(arrayOf("DED_${System.currentTimeMillis() % 1000}", "A_GOODS", pair.first, "0.00"))
                }
            }
        }
        pSecC.add(btnAddDed, BorderLayout.SOUTH)
        scrollBox.add(pSecC)
        scrollBox.add(Box.createVerticalStrut(10))

        // Section D: Closing Pending Dues
        val pSecD = JPanel(GridLayout(3, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Section D: Closing Pending Dues (Net = Gross_Due - Deds + Add_Amount) "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfClosingGrossDue = JTextField(u.closingGrossDue, 12)
        val tfClosingAddAmount = JTextField(u.closingAddAmount, 12)
        val tfActualBankRec = JTextField(u.actualBankReceived, 12)
        pSecD.add(JLabel("Closing_Gross_Due (Unpaid gross receivable at year end):"))
        pSecD.add(tfClosingGrossDue)
        pSecD.add(JLabel("Closing_Add_Amount (Added amount to net):"))
        pSecD.add(tfClosingAddAmount)
        pSecD.add(JLabel("Actual Bank Received (for variance tie-out):"))
        pSecD.add(tfActualBankRec)
        scrollBox.add(pSecD)

        val btnSave = createSaveButton("✓ Save Union Account & Recompute Bank Realization") {
            val deductions = (0 until dedModel.rowCount).map { i ->
                val cls = try {
                    DeductionClass.valueOf(dedModel.getValueAt(i, 1).toString())
                } catch (_: Exception) {
                    DeductionClass.E_UNCLASSIFIED
                }
                UnionDeductionItem(
                    id = dedModel.getValueAt(i, 0).toString(),
                    nameEn = dedModel.getValueAt(i, 2).toString(),
                    nameTa = dedModel.getValueAt(i, 2).toString(),
                    amount = dedModel.getValueAt(i, 3).toString(),
                    deductionClass = cls
                )
            }
            val updated = u.copy(
                prevGross = tfPrevGross.text.trim(),
                prevAddAmount = tfPrevAddAmount.text.trim(),
                currGross = tfCurrGross.text.trim(),
                currAddAmount = tfCurrAddAmount.text.trim(),
                currDeductions = deductions,
                closingGrossDue = tfClosingGrossDue.text.trim(),
                closingAddAmount = tfClosingAddAmount.text.trim(),
                actualBankReceived = tfActualBankRec.text.trim()
            )
            repository.updateActiveProject(project.copy(unionData = updated))
            JOptionPane.showMessageDialog(panel, "Union Account saved & Expected Bank Receipt recomputed!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        panel.add(createSectionHeader("🏭 Union Account & Bank Realization (ஒன்றியக் கணக்கு)", "4-Section Formula: Expected_Bank_Receipt = Prev_Net + Curr_Net − Closing_Net"), BorderLayout.NORTH)
        panel.add(JScrollPane(scrollBox).apply { border = null }, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 7. BANK & CASH TIE-OUT PANEL =================
    fun createBankCashPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val b = project.bankData

        val scrollBox = JPanel().apply { layout = BoxLayout(this, BoxLayout.Y_AXIS) }

        // Bank Pass Book Account
        val pBank = JPanel(GridLayout(7, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Bank Account: Pass Book Opening + Credits − Debits = Calculated Closing "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfBankOB = JTextField(b.bankOpeningBalance, 12)
        val tfMiscIncome = JTextField(b.bankInterestMiscIncome, 12)
        val tfPayReturn = JTextField(b.paymentReturn, 12)
        val tfCashDeposit = JTextField(b.cashDepositedIntoBank, 12)
        val tfCommission = JTextField(b.bankCommissionExpenses, 12)
        val tfActualCB = JTextField(b.bankClosingBalancePassBook, 12)

        pBank.add(JLabel("Bank Opening Balance (வங்கி தொடக்க இருப்பு):"))
        pBank.add(tfBankOB)
        pBank.add(JLabel("Bank Misc Income (வங்கி இதர வரவு):"))
        pBank.add(tfMiscIncome)
        pBank.add(JLabel("Payment Return (வங்கி பண வரவு/திரும்பியது - Creditor):"))
        pBank.add(tfPayReturn)
        pBank.add(JLabel("Cash Deposit In Bank (நேரடி ரொக்க டெபாசிட்):"))
        pBank.add(tfCashDeposit)
        pBank.add(JLabel("Bank Commission Charges (வங்கி சேவைக் கட்டணம்):"))
        pBank.add(tfCommission)
        pBank.add(JLabel("Actual Bank Pass Book Closing Balance (உண்மை இறுதி இருப்பு):"))
        pBank.add(tfActualCB)

        scrollBox.add(pBank)
        scrollBox.add(Box.createVerticalStrut(10))

        // Cash Book
        val pCash = JPanel(GridLayout(4, 2, 8, 8)).apply {
            border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Cash Book: Opening Cash + Inflows − Outflows = Closing Cash in Hand "), EmptyBorder(8, 8, 8, 8))
            background = Color.WHITE
        }
        val tfCashOB = JTextField(b.cashInHandOpening, 12)
        val tfActualCashCB = JTextField(b.cashInHandClosing, 12)

        pCash.add(JLabel("Opening Cash in Hand (தொடக்க கைரொக்கம்):"))
        pCash.add(tfCashOB)
        pCash.add(JLabel("Actual Physical Cash in Hand Closing (உண்மை இறுதி கைரொக்கம்):"))
        pCash.add(tfActualCashCB)

        scrollBox.add(pCash)

        val btnSave = createSaveButton("✓ Save Bank & Cash Tie-out Data") {
            val updated = b.copy(
                bankOpeningBalance = tfBankOB.text.trim(),
                bankInterestMiscIncome = tfMiscIncome.text.trim(),
                paymentReturn = tfPayReturn.text.trim(),
                cashDepositedIntoBank = tfCashDeposit.text.trim(),
                bankCommissionExpenses = tfCommission.text.trim(),
                bankClosingBalancePassBook = tfActualCB.text.trim(),
                cashInHandOpening = tfCashOB.text.trim(),
                cashInHandClosing = tfActualCashCB.text.trim()
            )
            repository.updateActiveProject(project.copy(bankData = updated))
            JOptionPane.showMessageDialog(panel, "Bank and Cash data saved & tie-out verified!", "Saved", JOptionPane.INFORMATION_MESSAGE)
            onSaved()
        }

        panel.add(createSectionHeader("🏦 Bank Reconciliation & Cash Tie-out (வங்கி & ரொக்கம்)", "Reconcile Bank Pass Book and Cash Book with R&C Statement Closing Balance"), BorderLayout.NORTH)
        panel.add(JScrollPane(scrollBox).apply { border = null }, BorderLayout.CENTER)
        panel.add(btnSave, BorderLayout.SOUTH)
        return panel
    }

    // ================= 8. R&C STATEMENT PANEL =================
    fun createRCStatementPanel(repository: DesktopAuditRepository): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val lang = repository.getLanguage()
        val calcResult = repository.calculate(project)
        val stmt = calcResult.statement

        // Top Status
        val statusBanner = JPanel(BorderLayout()).apply {
            border = CompoundBorder(
                LineBorder(if (stmt.isBalanced) passGreen else failRed, 2, true),
                EmptyBorder(8, 12, 8, 12)
            )
            background = if (stmt.isBalanced) Color(0xE8, 0xF5, 0xE9) else Color(0xFF, 0xEB, 0xEE)
            val msg = if (stmt.isBalanced) {
                "✓ EQUILIBRIUM BALANCED: Receipts Grand Total (₹ ${stmt.grandTotalReceiptsCurrent}) = Payments Grand Total (₹ ${stmt.grandTotalPaymentsCurrent})"
            } else {
                "✗ UNBALANCED: Receipts (${stmt.grandTotalReceiptsCurrent}) != Payments (${stmt.grandTotalPaymentsCurrent}) | Difference: ₹ ${stmt.balanceDifference}"
            }
            add(JLabel(msg).apply {
                font = font.deriveFont(Font.BOLD, 12.5f)
                foreground = if (stmt.isBalanced) passGreen else failRed
            }, BorderLayout.CENTER)
        }

        // Split Tables
        val split = JSplitPane(JSplitPane.HORIZONTAL_SPLIT).apply {
            resizeWeight = 0.5
            border = null
        }

        fun makeTable(title: String, lines: List<RCStatementLine>, totCur: String, totPrev: String, balCur: String, balPrev: String, gtCur: String, gtPrev: String, isReceipts: Boolean): JPanel {
            val p = JPanel(BorderLayout())
            p.border = CompoundBorder(LineBorder(primaryGreen, 1, true), EmptyBorder(6, 6, 6, 6))
            p.background = Color.WHITE

            val header = JLabel(title).apply {
                font = font.deriveFont(Font.BOLD, 13f)
                foreground = primaryGreen
                border = EmptyBorder(4, 4, 8, 4)
            }
            p.add(header, BorderLayout.NORTH)

            val cols = arrayOf("No", "LF", "Particulars", "Sch", "Current (₹)", "Previous (₹)")
            val model = DefaultTableModel(cols, 0)

            for (l in lines) {
                if (l.isHeader) {
                    model.addRow(arrayOf(l.sNo, "", "${l.sNo}. ${l.particulars(lang)}", "", "", ""))
                } else {
                    model.addRow(arrayOf(l.sNo, l.ledgerFolio, l.particulars(lang), l.scheduleNo, l.currentYearAmount, l.previousYearAmount))
                }
            }

            // Summary Totals
            model.addRow(arrayOf("", "", "Total " + if (isReceipts) "Receipts" else "Payments", "", totCur, totPrev))
            model.addRow(arrayOf("", "", if (isReceipts) "Opening Balance" else "Closing Balance", "", balCur, balPrev))
            model.addRow(arrayOf("", "", "GRAND TOTAL " + if (isReceipts) "RECEIPTS" else "PAYMENTS", "", gtCur, gtPrev))

            val table = JTable(model)
            table.columnModel.getColumn(0).preferredWidth = 35
            table.columnModel.getColumn(1).preferredWidth = 30
            table.columnModel.getColumn(2).preferredWidth = 240
            table.columnModel.getColumn(3).preferredWidth = 35
            table.columnModel.getColumn(4).preferredWidth = 90
            table.columnModel.getColumn(5).preferredWidth = 85

            val rightRenderer = DefaultTableCellRenderer().apply { horizontalAlignment = JLabel.RIGHT }
            table.columnModel.getColumn(4).cellRenderer = rightRenderer
            table.columnModel.getColumn(5).cellRenderer = rightRenderer

            p.add(JScrollPane(table), BorderLayout.CENTER)
            return p
        }

        val pRec = makeTable(
            "RECEIPTS (வரவுகள்)",
            stmt.receiptsLines,
            stmt.totalReceiptsCurrent, stmt.totalReceiptsPrevious,
            stmt.openingBalanceCurrent, stmt.openingBalancePrevious,
            stmt.grandTotalReceiptsCurrent, stmt.grandTotalReceiptsPrevious,
            true
        )

        val pPay = makeTable(
            "PAYMENTS / CHARGES (செலவுகள் / வழங்கல்கள்)",
            stmt.paymentsLines,
            stmt.totalPaymentsCurrent, stmt.totalPaymentsPrevious,
            stmt.closingBalanceCurrent, stmt.closingBalancePrevious,
            stmt.grandTotalPaymentsCurrent, stmt.grandTotalPaymentsPrevious,
            false
        )

        split.leftComponent = pRec
        split.rightComponent = pPay

        panel.add(createSectionHeader("📋 Final Audit Receipts & Charges Statement (வரவு செலவு கணக்கு அறிக்கை)", "Audited double-entry statement in cooperative accounting format with comparative prior year"), BorderLayout.NORTH)
        val centerBox = JPanel(BorderLayout(0, 8)).apply {
            isOpaque = false
            add(statusBanner, BorderLayout.NORTH)
            add(split, BorderLayout.CENTER)
        }
        panel.add(centerBox, BorderLayout.CENTER)
        return panel
    }

    // ================= 9. SUPPORTING SCHEDULES PANEL =================
    fun createSchedulesPanel(repository: DesktopAuditRepository): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val lang = repository.getLanguage()
        val calc = repository.calculate(project)

        val tabbed = JTabbedPane()

        fun makeRollForwardTable(title: String, sched: ScheduleReport): JComponent {
            val cols = arrayOf("Head Name (கணக்கு தலைப்பு)", "Opening (₹)", "Received/Additions (₹)", "Total (₹)", "Paid/Collections (₹)", "Due for Next Year (₹)")
            val model = DefaultTableModel(cols, 0)
            for (r in sched.rows) {
                model.addRow(arrayOf(r.name(lang), r.openingBalance, r.additions, r.total(), r.deductions, r.closingBalance))
            }
            model.addRow(arrayOf("TOTAL " + sched.title(lang), sched.totalOpening, sched.totalAdditions, sched.totalSum(), sched.totalDeductions, sched.totalClosing))
            val t = JTable(model)
            val rightRenderer = DefaultTableCellRenderer().apply { horizontalAlignment = JLabel.RIGHT }
            for (i in 1..5) t.columnModel.getColumn(i).cellRenderer = rightRenderer
            return JScrollPane(t)
        }

        fun makeItemizedTable(title: String, sched: ItemizedScheduleReport): JComponent {
            val cols = arrayOf("S.No", "Account Head (கணக்கு தலைப்பு)", "Amount (₹)")
            val model = DefaultTableModel(cols, 0)
            for (r in sched.rows) {
                model.addRow(arrayOf(r.sNo, r.name(lang), r.amount))
            }
            model.addRow(arrayOf("", "TOTAL " + sched.title(lang), sched.totalAmount))
            val t = JTable(model)
            t.columnModel.getColumn(0).preferredWidth = 40
            t.columnModel.getColumn(1).preferredWidth = 350
            t.columnModel.getColumn(2).cellRenderer = DefaultTableCellRenderer().apply { horizontalAlignment = JLabel.RIGHT }
            return JScrollPane(t)
        }

        tabbed.addTab("Sch 5: Sundry Debtors", makeRollForwardTable("Schedule 5: Sundry Debtors", calc.debtorsSchedule))
        tabbed.addTab("Sch 6: Sundry Creditors", makeRollForwardTable("Schedule 6: Sundry Creditors", calc.creditorsSchedule))
        tabbed.addTab("Sch 1: Misc Income", makeItemizedTable("Schedule 1: Misc Income", calc.miscIncomeSchedule))
        tabbed.addTab("Sch 8: Trade Expenses", makeItemizedTable("Schedule 8: Trade Expenses", calc.tradeExpensesSchedule))
        tabbed.addTab("Sch 9: E&C Expenses", makeItemizedTable("Schedule 9: Establishment & Contingencies", calc.ecExpensesSchedule))

        panel.add(createSectionHeader("📊 Supporting Schedules 1 to 9 (துணை அட்டவணைகள்)", "Itemized and roll-forward schedules supporting R&C Statement Line Items"), BorderLayout.NORTH)
        panel.add(tabbed, BorderLayout.CENTER)
        return panel
    }

    // ================= 10. AUDIT CHECKS PANEL =================
    fun createAuditChecksPanel(repository: DesktopAuditRepository): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val lang = repository.getLanguage()
        val calc = repository.calculate(project)
        val validation = repository.validate(project, calc)

        val split = JSplitPane(JSplitPane.VERTICAL_SPLIT).apply {
            resizeWeight = 0.65
            border = null
        }

        // Rules 1 to 10
        val cols = arrayOf("Rule #", "Status", "Rule Name", "Verification Details")
        val model = DefaultTableModel(cols, 0)
        for (c in validation.results) {
            model.addRow(arrayOf("Rule ${c.ruleNumber}", c.status.name, c.ruleName(lang), c.details(lang)))
        }
        val table = JTable(model)
        table.columnModel.getColumn(0).preferredWidth = 65
        table.columnModel.getColumn(1).preferredWidth = 80
        table.columnModel.getColumn(2).preferredWidth = 240
        table.columnModel.getColumn(3).preferredWidth = 500

        table.columnModel.getColumn(1).cellRenderer = object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(t: JTable?, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int): Component {
                val c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column)
                when (value?.toString()) {
                    "PASS" -> { foreground = passGreen; font = font.deriveFont(Font.BOLD) }
                    "WARNING" -> { foreground = warnOrange; font = font.deriveFont(Font.BOLD) }
                    "FAIL" -> { foreground = failRed; font = font.deriveFont(Font.BOLD) }
                }
                return c
            }
        }

        val pRules = JPanel(BorderLayout())
        pRules.border = CompoundBorder(TitledBorder(LineBorder(primaryGreen, 1, true), " Automated Audit Rules 1 to 10 "), EmptyBorder(6, 6, 6, 6))
        pRules.add(JScrollPane(table), BorderLayout.CENTER)

        // YoY Variance Table
        val yoyCols = arrayOf("Line Item", "Current (₹)", "Previous (₹)", "Variance %", "Flag Reason")
        val yoyModel = DefaultTableModel(yoyCols, 0)
        for (y in validation.yoyVariances.filter { it.isFlagged }) {
            yoyModel.addRow(arrayOf(y.lineName(lang), y.currentYearAmount, y.previousYearAmount, y.percentageChange, y.flagReason(lang)))
        }
        val yoyTable = JTable(yoyModel)
        yoyTable.columnModel.getColumn(3).cellRenderer = object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(t: JTable?, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int): Component {
                val c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column)
                foreground = warnOrange
                font = font.deriveFont(Font.BOLD)
                return c
            }
        }
        val pYoy = JPanel(BorderLayout())
        pYoy.border = CompoundBorder(TitledBorder(LineBorder(warnOrange, 1, true), " Year-over-Year Variance Analysis (>25% Flagged) "), EmptyBorder(6, 6, 6, 6))
        pYoy.add(JScrollPane(yoyTable), BorderLayout.CENTER)

        split.topComponent = pRules
        split.bottomComponent = pYoy

        panel.add(createSectionHeader("🛡 Audit Verification Checks & Variance Rules (தானியங்கி தணிக்கை சோதனைகள்)", "Continuous validation of 10 automated audit rules and YoY materiality thresholds"), BorderLayout.NORTH)
        panel.add(split, BorderLayout.CENTER)
        return panel
    }

    // ================= 11. POSTING RULES PANEL =================
    fun createPostingRulesPanel(repository: DesktopAuditRepository, onSaved: () -> Unit): JComponent {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(14, 14, 14, 14)

        val project = repository.getActiveProject()
        val lang = repository.getLanguage()
        val rules = project.postingRules

        val cols = arrayOf("Head Code", "Account Head Name", "Target Places / R&C Lines (இணைக்கப்படும் இடங்கள்)", "Balance Effects (இருப்பின் மீதான தாக்கங்கள்)")
        val model = object : DefaultTableModel(cols, 0) {
            override fun isCellEditable(row: Int, column: Int): Boolean = false
        }
        for (r in rules) {
            model.addRow(arrayOf(r.headCode, r.headName(lang), r.displayTargetLines(lang), r.displayEffects(lang)))
        }
        val table = JTable(model)
        table.rowHeight = 24
        table.columnModel.getColumn(0).preferredWidth = 65
        table.columnModel.getColumn(1).preferredWidth = 220
        table.columnModel.getColumn(2).preferredWidth = 320
        table.columnModel.getColumn(3).preferredWidth = 300

        fun showEditDialog(selectedRow: Int) {
            if (selectedRow < 0 || selectedRow >= rules.size) return
            val rule = rules[selectedRow]

            val dialog = JDialog(SwingUtilities.getWindowAncestor(panel) as? java.awt.Frame, "Edit Posting Rule: ${rule.headName(lang)}", true)
            dialog.layout = BorderLayout(10, 10)
            dialog.setSize(580, 480)
            dialog.setLocationRelativeTo(panel)

            val form = JPanel(GridLayout(0, 1, 6, 6))
            form.border = EmptyBorder(14, 14, 14, 14)

            val tfPrimary = JTextField(rule.defaultRcLine)
            val tfSecondary = JTextField(rule.secondaryRcLine)

            form.add(JLabel("<html><b>Head Code:</b> ${rule.headCode} | <b>Name:</b> ${rule.headName(lang)}</html>"))
            form.add(JLabel("Primary Target R&C Line (முதன்மை R&C வரி):"))
            form.add(tfPrimary)
            form.add(JLabel("Secondary Target Place (கூடுதல் இடம் / இரண்டாம் R&C வரி):"))
            form.add(tfSecondary)

            form.add(JLabel("<html><b>Balance Effects (Select all that apply / இருப்பின் மீதான தாக்கங்கள்):</b></html>"))
            val activeEffects = rule.allEffects().toMutableSet()
            val cbRedDebtor = JCheckBox("Reduces Debtor Balance / வேண்டியவை குறைகிறது (Sch 5)", activeEffects.contains(BalanceEffect.REDUCES_DEBTOR))
            val cbIncDebtor = JCheckBox("Increases Debtor Balance / வேண்டியவை கூடுகிறது (Sch 5)", activeEffects.contains(BalanceEffect.INCREASES_DEBTOR))
            val cbIncCreditor = JCheckBox("Increases Creditor Balance / கொடுபட வேண்டியவை கூடுகிறது (Sch 6)", activeEffects.contains(BalanceEffect.INCREASES_CREDITOR))
            val cbRedCreditor = JCheckBox("Reduces Creditor Balance / கொடுபட வேண்டியவை குறைகிறது (Sch 6)", activeEffects.contains(BalanceEffect.REDUCES_CREDITOR))
            val cbNone = JCheckBox("None / இல்லை (எந்த மாற்றமும் இல்லை)", activeEffects.contains(BalanceEffect.NONE))

            form.add(cbRedDebtor)
            form.add(cbIncDebtor)
            form.add(cbIncCreditor)
            form.add(cbRedCreditor)
            form.add(cbNone)

            val cbSch5 = JCheckBox("Direct Schedule 5: Sundry Debtors Link (அட்டவணை 5)", rule.affectsSchedule5Debtors)
            val cbSch6 = JCheckBox("Direct Schedule 6: Sundry Creditors Link (அட்டவணை 6)", rule.affectsSchedule6Creditors)
            form.add(JLabel("<html><b>Schedule Links (அட்டவணை இணைப்புகள்):</b></html>"))
            form.add(cbSch5)
            form.add(cbSch6)

            val btnSaveDialog = JButton("✓ Save Changes (சேமி)").apply {
                background = primaryGreen
                foreground = Color.WHITE
                font = font.deriveFont(Font.BOLD, 12f)
                addActionListener {
                    val effects = mutableListOf<BalanceEffect>()
                    if (cbRedDebtor.isSelected) effects.add(BalanceEffect.REDUCES_DEBTOR)
                    if (cbIncDebtor.isSelected) effects.add(BalanceEffect.INCREASES_DEBTOR)
                    if (cbIncCreditor.isSelected) effects.add(BalanceEffect.INCREASES_CREDITOR)
                    if (cbRedCreditor.isSelected) effects.add(BalanceEffect.REDUCES_CREDITOR)
                    if (effects.isEmpty() || cbNone.isSelected) effects.add(BalanceEffect.NONE)

                    val targets = mutableListOf<String>()
                    if (tfPrimary.text.isNotBlank()) targets.add(tfPrimary.text.trim())
                    if (tfSecondary.text.isNotBlank()) targets.add(tfSecondary.text.trim())
                    if (cbSch5.isSelected) targets.add("Schedule 5 (Sundry Debtors)")
                    if (cbSch6.isSelected) targets.add("Schedule 6 (Sundry Creditors)")

                    val updatedRule = rule.copy(
                        defaultRcLine = tfPrimary.text.trim(),
                        secondaryRcLine = tfSecondary.text.trim(),
                        targetRcLines = targets.distinct(),
                        balanceEffects = effects.distinct(),
                        balanceEffect = effects.firstOrNull() ?: BalanceEffect.NONE,
                        affectsSchedule5Debtors = cbSch5.isSelected,
                        affectsSchedule6Creditors = cbSch6.isSelected
                    )

                    val updatedRules = project.postingRules.map {
                        if (it.headCode == rule.headCode) updatedRule else it
                    }
                    repository.updateActiveProject(project.copy(postingRules = updatedRules))
                    dialog.dispose()
                    onSaved()
                }
            }

            dialog.add(JScrollPane(form), BorderLayout.CENTER)
            dialog.add(btnSaveDialog, BorderLayout.SOUTH)
            dialog.isVisible = true
        }

        table.addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mouseClicked(e: java.awt.event.MouseEvent) {
                if (e.clickCount == 2) {
                    showEditDialog(table.selectedRow)
                }
            }
        })

        val btnEdit = JButton("✏ Edit Selected Rule (விதி திருத்தம்)").apply {
            font = font.deriveFont(Font.BOLD, 12f)
            addActionListener {
                if (table.selectedRow >= 0) {
                    showEditDialog(table.selectedRow)
                } else {
                    JOptionPane.showMessageDialog(panel, "Please select a rule from the table to edit.", "Select Rule", JOptionPane.WARNING_MESSAGE)
                }
            }
        }

        val btnReset = JButton("↺ Reset to Standard Departmental Rules").apply {
            addActionListener {
                val opt = JOptionPane.showConfirmDialog(panel, "Reset all posting rules to Tamil Nadu Cooperative Department defaults?", "Confirm Reset", JOptionPane.YES_NO_OPTION)
                if (opt == JOptionPane.YES_OPTION) {
                    repository.updateActiveProject(project.copy(postingRules = com.audit.rcgenerator.domain.engine.DefaultPostingRules.getDefaultRules()))
                    JOptionPane.showMessageDialog(panel, "Posting rules reset to defaults!", "Reset", JOptionPane.INFORMATION_MESSAGE)
                    onSaved()
                }
            }
        }

        val btnPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 10, 0)).apply {
            add(btnEdit)
            add(btnReset)
        }

        panel.add(createSectionHeader("⚙ Posting Rules Configuration (கணக்கு தலைப்புகள் மற்றும் விதிகள்)", "Multi-place rules mapping transaction heads to multiple R&C Lines and Debtor/Creditor balance effects"), BorderLayout.NORTH)
        panel.add(JScrollPane(table), BorderLayout.CENTER)
        panel.add(btnPanel, BorderLayout.SOUTH)
        return panel
    }
}
