package com.audit.rcgenerator.desktop

import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditStrings
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.formdev.flatlaf.FlatLightLaf
import java.awt.*
import java.io.File
import javax.swing.*
import javax.swing.border.CompoundBorder
import javax.swing.border.EmptyBorder
import javax.swing.border.LineBorder
import javax.swing.filechooser.FileNameExtensionFilter

class RCGeneratorMainWindow : JFrame() {

    private val repository = DesktopAuditRepository()
    private val tabbedPane = JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT)

    private val societyComboBox = JComboBox<String>()
    private val languageComboBox = JComboBox<String>()
    private val balanceBadge = JLabel("", SwingConstants.CENTER)

    private var updatingSocietyCombo = false
    private var updatingLangCombo = false

    init {
        title = "R&C Generator – Dairy Cooperative Audit System"
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(1024, 720)
        preferredSize = Dimension(1280, 860)

        initUI()
        pack()
        setLocationRelativeTo(null)
    }

    private fun initUI() {
        val rootPanel = JPanel(BorderLayout())
        rootPanel.background = Color(0xF8, 0xF9, 0xFA)

        // Top Header
        val headerPanel = createHeaderPanel()
        rootPanel.add(headerPanel, BorderLayout.NORTH)

        // Center Tabs
        setupTabs()
        rootPanel.add(tabbedPane, BorderLayout.CENTER)

        // Status bar at bottom
        val statusBar = JPanel(BorderLayout()).apply {
            border = EmptyBorder(6, 12, 6, 12)
            background = Color(0xEE, 0xF2, 0xF5)
            val lblVersion = JLabel("R&C Generator v1.0.0 · Department of Cooperative Audit · Trilingual: தமிழ் | English | हिन्दी").apply {
                font = font.deriveFont(Font.PLAIN, 11f)
                foreground = Color.DARK_GRAY
            }
            val lblPrecision = JLabel("100% BigDecimal Arithmetic · Scale 2 HALF_UP").apply {
                font = font.deriveFont(Font.BOLD, 11f)
                foreground = Color(0x1B, 0x5E, 0x20)
            }
            add(lblVersion, BorderLayout.WEST)
            add(lblPrecision, BorderLayout.EAST)
        }
        rootPanel.add(statusBar, BorderLayout.SOUTH)

        contentPane = rootPanel
        updateBalanceBadge()
    }

    private fun createHeaderPanel(): JPanel {
        val header = JPanel(BorderLayout(12, 8)).apply {
            border = CompoundBorder(
                BorderLayoutLine(Color(0xDF, 0xE2, 0xE6), 0, 0, 1, 0),
                EmptyBorder(10, 14, 10, 14)
            )
            background = Color.WHITE
        }

        // Left Branding
        val brandBox = JPanel(GridLayout(2, 1, 0, 2)).apply {
            isOpaque = false
            val lblTitle = JLabel("🥛 R&C GENERATOR").apply {
                font = font.deriveFont(Font.BOLD, 17f)
                foreground = Color(0x1B, 0x5E, 0x20)
            }
            val lblSubtitle = JLabel("Primary Milk Producers Cooperative Society Audit").apply {
                font = font.deriveFont(Font.PLAIN, 11f)
                foreground = Color.GRAY
            }
            add(lblTitle)
            add(lblSubtitle)
        }
        header.add(brandBox, BorderLayout.WEST)

        // Center Controls: Society & Language
        val controlsBox = JPanel(FlowLayout(FlowLayout.CENTER, 8, 2)).apply {
            isOpaque = false
        }

        // Society Switcher
        val lblSoc = JLabel("Society:").apply { font = font.deriveFont(Font.BOLD, 12f) }
        controlsBox.add(lblSoc)
        refreshSocietyCombo()
        societyComboBox.preferredSize = Dimension(260, 32)
        societyComboBox.addActionListener {
            if (!updatingSocietyCombo) {
                val selectedIdx = societyComboBox.selectedIndex
                val all = repository.getAllSocieties()
                if (selectedIdx in all.indices) {
                    repository.switchSociety(all[selectedIdx].profile.id)
                    rebuildTabs()
                    updateBalanceBadge()
                }
            }
        }
        controlsBox.add(societyComboBox)

        // New Society Button
        val btnNewSoc = JButton("+ New").apply {
            font = font.deriveFont(Font.BOLD, 12f)
            background = Color(0xE8, 0xF5, 0xE9)
            foreground = Color(0x1B, 0x5E, 0x20)
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            preferredSize = Dimension(72, 32)
            addActionListener { showNewSocietyDialog() }
        }
        controlsBox.add(btnNewSoc)

        // Language Switcher
        val lblLang = JLabel("Language:").apply { font = font.deriveFont(Font.BOLD, 12f) }
        controlsBox.add(Box.createHorizontalStrut(6))
        controlsBox.add(lblLang)

        refreshLanguageCombo()
        languageComboBox.preferredSize = Dimension(140, 32)
        languageComboBox.addActionListener {
            if (!updatingLangCombo) {
                val lang = when (languageComboBox.selectedIndex) {
                    0 -> AppLanguage.TAMIL
                    1 -> AppLanguage.ENGLISH
                    else -> AppLanguage.HINDI
                }
                repository.setLanguage(lang)
                rebuildTabs()
                updateBalanceBadge()
            }
        }
        controlsBox.add(languageComboBox)

        header.add(controlsBox, BorderLayout.CENTER)

        // Right Actions: Balance Badge, PDF, Excel, Demo Reset
        val rightBox = JPanel(FlowLayout(FlowLayout.RIGHT, 6, 2)).apply {
            isOpaque = false
        }

        balanceBadge.apply {
            font = font.deriveFont(Font.BOLD, 11.5f)
            isOpaque = true
            border = EmptyBorder(6, 10, 6, 10)
            preferredSize = Dimension(150, 32)
        }
        rightBox.add(balanceBadge)

        val btnPdf = JButton("📄 PDF").apply {
            font = font.deriveFont(Font.BOLD, 12f)
            background = Color(0x1B, 0x5E, 0x20)
            foreground = Color.WHITE
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            preferredSize = Dimension(82, 32)
            addActionListener { exportPdf() }
        }
        rightBox.add(btnPdf)

        val btnExcel = JButton("📊 Excel").apply {
            font = font.deriveFont(Font.BOLD, 12f)
            background = Color(0x0D, 0x47, 0xA1)
            foreground = Color.WHITE
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            preferredSize = Dimension(88, 32)
            addActionListener { exportExcel() }
        }
        rightBox.add(btnExcel)

        val btnReset = JButton("↺ Demo").apply {
            font = font.deriveFont(Font.PLAIN, 11f)
            toolTipText = "Reset to verified demo data"
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            preferredSize = Dimension(72, 32)
            addActionListener { resetDemo() }
        }
        rightBox.add(btnReset)

        header.add(rightBox, BorderLayout.EAST)
        return header
    }

    private fun refreshSocietyCombo() {
        updatingSocietyCombo = true
        societyComboBox.removeAllItems()
        val all = repository.getAllSocieties()
        val active = repository.getActiveProject()
        val lang = repository.getLanguage()
        var selectedIdx = 0
        all.forEachIndexed { idx, p ->
            societyComboBox.addItem("${p.profile.societyCode} - ${p.profile.societyName(lang)}")
            if (p.profile.id == active.profile.id) selectedIdx = idx
        }
        societyComboBox.selectedIndex = selectedIdx
        updatingSocietyCombo = false
    }

    private fun refreshLanguageCombo() {
        updatingLangCombo = true
        languageComboBox.removeAllItems()
        languageComboBox.addItem("தமிழ் (Tamil)")
        languageComboBox.addItem("English")
        languageComboBox.addItem("हिन्दी (Hindi)")
        languageComboBox.selectedIndex = when (repository.getLanguage()) {
            AppLanguage.TAMIL -> 0
            AppLanguage.ENGLISH -> 1
            AppLanguage.HINDI -> 2
        }
        updatingLangCombo = false
    }

    private fun setupTabs() {
        val lang = repository.getLanguage()
        val strings = AuditStrings.get(lang)

        tabbedPane.removeAll()
        tabbedPane.font = tabbedPane.font.deriveFont(Font.BOLD, 12f)

        tabbedPane.addTab("🏠 ${strings.dashboard}", createTabContent(0))
        tabbedPane.addTab("🏛 ${strings.societySetup}", createTabContent(1))
        tabbedPane.addTab("🥛 ${strings.milkData}", createTabContent(2))
        tabbedPane.addTab("📈 ${strings.dayBookPart1}", createTabContent(3))
        tabbedPane.addTab("📉 ${strings.dayBookPart2}", createTabContent(4))
        tabbedPane.addTab("🏭 ${strings.unionAccount}", createTabContent(5))
        tabbedPane.addTab("🏦 ${strings.bankAndCash}", createTabContent(6))
        tabbedPane.addTab("📋 ${strings.rcStatement}", createTabContent(7))
        tabbedPane.addTab("📊 ${strings.schedules}", createTabContent(8))
        tabbedPane.addTab("🛡 ${strings.auditChecks}", createTabContent(9))
        tabbedPane.addTab("⚙ ${strings.postingRules}", createTabContent(10))

        tabbedPane.addChangeListener {
            val idx = tabbedPane.selectedIndex
            // Recompute / refresh analytical tabs on selection
            if (idx in listOf(0, 7, 8, 9)) {
                tabbedPane.setComponentAt(idx, createTabContent(idx))
            }
            updateBalanceBadge()
        }
    }

    private fun createTabContent(index: Int): JComponent {
        val onSaveAndRefresh: () -> Unit = {
            updateBalanceBadge()
            refreshSocietyCombo()
        }

        return when (index) {
            0 -> DesktopTabPanels.createDashboardPanel(repository) { targetIdx ->
                if (targetIdx in 0 until tabbedPane.tabCount) {
                    tabbedPane.selectedIndex = targetIdx
                }
            }
            1 -> DesktopTabPanels.createSocietySetupPanel(repository, onSaveAndRefresh)
            2 -> DesktopTabPanels.createMilkDataPanel(repository, onSaveAndRefresh)
            3 -> DesktopTabPanels.createDayBookCreditPanel(repository, onSaveAndRefresh)
            4 -> DesktopTabPanels.createDayBookDebitPanel(repository, onSaveAndRefresh)
            5 -> DesktopTabPanels.createUnionAccountPanel(repository, onSaveAndRefresh)
            6 -> DesktopTabPanels.createBankCashPanel(repository, onSaveAndRefresh)
            7 -> DesktopTabPanels.createRCStatementPanel(repository)
            8 -> DesktopTabPanels.createSchedulesPanel(repository)
            9 -> DesktopTabPanels.createAuditChecksPanel(repository)
            10 -> DesktopTabPanels.createPostingRulesPanel(repository, onSaveAndRefresh)
            else -> JPanel()
        }
    }

    private fun rebuildTabs() {
        val currentIdx = tabbedPane.selectedIndex
        setupTabs()
        refreshSocietyCombo()
        refreshLanguageCombo()
        if (currentIdx in 0 until tabbedPane.tabCount) {
            tabbedPane.selectedIndex = currentIdx
        }
        updateBalanceBadge()
    }

    private fun updateBalanceBadge() {
        val calc = repository.calculate()
        val isBalanced = calc.statement.isBalanced
        if (isBalanced) {
            balanceBadge.text = "✓ BALANCED"
            balanceBadge.background = Color(0x2E, 0x7D, 0x32)
            balanceBadge.foreground = Color.WHITE
            balanceBadge.toolTipText = "Receipts ₹ ${calc.statement.grandTotalReceiptsCurrent} = Payments ₹ ${calc.statement.grandTotalPaymentsCurrent}"
        } else {
            balanceBadge.text = "⚠ DIFF: ₹ ${calc.statement.balanceDifference}"
            balanceBadge.background = Color(0xC6, 0x28, 0x28)
            balanceBadge.foreground = Color.WHITE
            balanceBadge.toolTipText = "R&C Statement has an unreconciled difference of ₹ ${calc.statement.balanceDifference}"
        }
    }

    private fun showNewSocietyDialog() {
        val dialog = JDialog(this, "Create New Milk Cooperative Society", true)
        dialog.layout = BorderLayout(10, 10)
        dialog.preferredSize = Dimension(480, 360)

        val form = JPanel(GridLayout(6, 2, 8, 8)).apply {
            border = EmptyBorder(14, 16, 14, 16)
        }
        val tfCode = JTextField("TPD 729", 12)
        val tfNameEn = JTextField("Vellore Milk Producers Cooperative Society", 12)
        val tfNameTa = JTextField("வேலூர் பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்", 12)
        val tfNameHi = JTextField("वेल्लूर दुग्ध उत्पादक सहकारी समिति", 12)
        val tfFY = JTextField("2024-2025", 12)

        form.add(JLabel("Society Code (e.g. TPD 729):"))
        form.add(tfCode)
        form.add(JLabel("Society Name (English):"))
        form.add(tfNameEn)
        form.add(JLabel("Society Name (Tamil):"))
        form.add(tfNameTa)
        form.add(JLabel("Society Name (Hindi):"))
        form.add(tfNameHi)
        form.add(JLabel("Financial Year:"))
        form.add(tfFY)

        val btnBox = JPanel(FlowLayout(FlowLayout.RIGHT, 8, 8))
        val btnCancel = JButton("Cancel").apply { addActionListener { dialog.dispose() } }
        val btnCreate = JButton("Create Society").apply {
            background = Color(0x1B, 0x5E, 0x20)
            foreground = Color.WHITE
            addActionListener {
                if (tfCode.text.isBlank() || tfNameEn.text.isBlank()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter Society Code and Name", "Required", JOptionPane.WARNING_MESSAGE)
                    return@addActionListener
                }
                repository.addSociety(
                    nameTa = tfNameTa.text.trim(),
                    nameEn = tfNameEn.text.trim(),
                    nameHi = tfNameHi.text.trim(),
                    code = tfCode.text.trim(),
                    fy = tfFY.text.trim()
                )
                dialog.dispose()
                rebuildTabs()
                JOptionPane.showMessageDialog(this@RCGeneratorMainWindow, "Society '${tfCode.text.trim()}' created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE)
            }
        }
        btnBox.add(btnCancel)
        btnBox.add(btnCreate)

        dialog.add(form, BorderLayout.CENTER)
        dialog.add(btnBox, BorderLayout.SOUTH)
        dialog.pack()
        dialog.setLocationRelativeTo(this)
        dialog.isVisible = true
    }

    private fun exportPdf() {
        val project = repository.getActiveProject()
        val calc = repository.calculate(project)
        val validation = repository.validate(project, calc)
        val lang = repository.getLanguage()

        val safeCode = project.profile.societyCode.replace("\\s+".toRegex(), "_")
        val safeFy = project.profile.financialYear.replace("/", "-")
        val defaultName = "RC_Statement_${safeCode}_${safeFy}.pdf"

        val chooser = JFileChooser().apply {
            dialogTitle = "Export R&C Statement PDF"
            fileFilter = FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf")
            selectedFile = File(System.getProperty("user.home"), defaultName)
        }

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            var file = chooser.selectedFile
            if (!file.name.lowercase().endsWith(".pdf")) {
                file = File(file.parentFile, "${file.name}.pdf")
            }
            try {
                DesktopPdfGenerator.generatePdf(
                    outputFile = file,
                    calcResult = calc,
                    validation = validation,
                    observations = project.observations,
                    language = lang
                )
                val opt = JOptionPane.showConfirmDialog(
                    this,
                    "PDF successfully exported to:\n${file.absolutePath}\n\nWould you like to open it now?",
                    "Export Successful",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
                )
                if (opt == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file)
                }
            } catch (e: Exception) {
                JOptionPane.showMessageDialog(this, "Failed to export PDF: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
            }
        }
    }

    private fun exportExcel() {
        val project = repository.getActiveProject()
        val calc = repository.calculate(project)
        val validation = repository.validate(project, calc)
        val lang = repository.getLanguage()

        val safeCode = project.profile.societyCode.replace("\\s+".toRegex(), "_")
        val safeFy = project.profile.financialYear.replace("/", "-")
        val defaultName = "RC_Statement_${safeCode}_${safeFy}.xml"

        val chooser = JFileChooser().apply {
            dialogTitle = "Export R&C Statement Excel Spreadsheet"
            fileFilter = FileNameExtensionFilter("Excel XML Spreadsheet (*.xml, *.xls)", "xml", "xls")
            selectedFile = File(System.getProperty("user.home"), defaultName)
        }

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            var file = chooser.selectedFile
            if (!file.name.lowercase().endsWith(".xml") && !file.name.lowercase().endsWith(".xls")) {
                file = File(file.parentFile, "${file.name}.xml")
            }
            try {
                DesktopExcelGenerator.writeExcelToFile(
                    file = file,
                    calcResult = calc,
                    validation = validation,
                    observations = project.observations,
                    language = lang
                )
                val opt = JOptionPane.showConfirmDialog(
                    this,
                    "Excel spreadsheet successfully exported to:\n${file.absolutePath}\n\nWould you like to open it now?",
                    "Export Successful",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
                )
                if (opt == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file)
                }
            } catch (e: Exception) {
                JOptionPane.showMessageDialog(this, "Failed to export Excel: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
            }
        }
    }

    private fun resetDemo() {
        val opt = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to reset current society data to verified acceptance demo data?",
            "Reset Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        )
        if (opt == JOptionPane.YES_OPTION) {
            repository.resetActiveToDemo()
            rebuildTabs()
            JOptionPane.showMessageDialog(this, "Current society reset to demo dataset!", "Reset Done", JOptionPane.INFORMATION_MESSAGE)
        }
    }

    private class BorderLayoutLine(
        private val color: Color,
        private val top: Int,
        private val left: Int,
        private val bottom: Int,
        private val right: Int
    ) : javax.swing.border.AbstractBorder() {
        override fun paintBorder(c: Component, g: Graphics, x: Int, y: Int, width: Int, height: Int) {
            val g2 = g.create() as Graphics2D
            g2.color = color
            if (top > 0) g2.fillRect(x, y, width, top)
            if (bottom > 0) g2.fillRect(x, y + height - bottom, width, bottom)
            if (left > 0) g2.fillRect(x, y, left, height)
            if (right > 0) g2.fillRect(x + width - right, y, right, height)
            g2.dispose()
        }
        override fun getBorderInsets(c: Component): Insets = Insets(top, left, bottom, right)
    }
}

fun main() {
    // Setup FlatLaf modern UI
    try {
        FlatLightLaf.setup()
        UIManager.put("Button.arc", 8)
        UIManager.put("Component.arc", 8)
        UIManager.put("ProgressBar.arc", 8)
        UIManager.put("TextComponent.arc", 6)
    } catch (e: Exception) {
        System.err.println("FlatLaf setup notice: ${e.message}")
    }

    // Register bundled fonts for high-fidelity Tamil and Devanagari conjunct rendering
    try {
        val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
        listOf("/fonts/NotoSansTamil.ttf", "/fonts/NotoSansDevanagari.ttf").forEach { fontRes ->
            RCGeneratorMainWindow::class.java.getResourceAsStream(fontRes)?.use { stream ->
                val font = Font.createFont(Font.TRUETYPE_FONT, stream)
                ge.registerFont(font)
            }
        }
    } catch (e: Exception) {
        System.err.println("Font registration notice: ${e.message}")
    }

    SwingUtilities.invokeLater {
        val window = RCGeneratorMainWindow()
        window.isVisible = true
    }
}

