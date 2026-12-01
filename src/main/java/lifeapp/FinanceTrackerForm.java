package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import javax.swing.*;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

/** Financeapp iz prvog projekta, povezan s prijavljenim korisnikom. */
public class FinanceTrackerForm {
    // Komponente i raspored opisani su u FinanceTrackerForm.form
    private JPanel mainPanel;
    private JComboBox<String> typeCombo;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JTextField descriptionField;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton exportButton;
    private JButton backButton;
    private JTable transactionTable;
    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(9, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("Vrsta:");
        mainPanel.add(label1, cell(0, 0, 1, 8, 0, 0, 0));
        typeCombo = new JComboBox<>();
        mainPanel.add(typeCombo, cell(0, 1, 1, 8, 1, 6, 0));
        JLabel label3 = new JLabel("Kategorija:");
        mainPanel.add(label3, cell(1, 0, 1, 8, 0, 0, 0));
        categoryCombo = new JComboBox<>();
        mainPanel.add(categoryCombo, cell(1, 1, 1, 8, 1, 6, 0));
        JLabel label5 = new JLabel("Iznos (KM):");
        mainPanel.add(label5, cell(2, 0, 1, 8, 0, 0, 0));
        amountField = new JTextField();
        mainPanel.add(amountField, cell(2, 1, 1, 8, 1, 6, 0));
        JLabel label7 = new JLabel("Opis:");
        mainPanel.add(label7, cell(3, 0, 1, 8, 0, 0, 0));
        descriptionField = new JTextField();
        mainPanel.add(descriptionField, cell(3, 1, 1, 8, 1, 6, 0));
        JPanel row4 = new JPanel(new GridLayoutManager(1, 5, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row4, cell(4, 0, 2, 0, 1, 3, 3));
        addButton = new JButton("Dodaj");
        row4.add(addButton, cell(0, 0, 1, 0, 1, 3, 0));
        updateButton = new JButton("Ažuriraj");
        row4.add(updateButton, cell(0, 1, 1, 0, 1, 3, 0));
        deleteButton = new JButton("Briši");
        row4.add(deleteButton, cell(0, 2, 1, 0, 1, 3, 0));
        exportButton = new JButton("Export");
        row4.add(exportButton, cell(0, 3, 1, 0, 1, 3, 0));
        backButton = new JButton("Nazad");
        row4.add(backButton, cell(0, 4, 1, 0, 1, 3, 0));
        transactionTable = new JTable();
        mainPanel.add(new JScrollPane(transactionTable), cell(5, 0, 2, 0, 3, 7, 7));
        incomeLabel = new JLabel("");
        mainPanel.add(incomeLabel, cell(6, 0, 2, 0, 0, 0, 0));
        expenseLabel = new JLabel("");
        mainPanel.add(expenseLabel, cell(7, 0, 2, 0, 0, 0, 0));
        balanceLabel = new JLabel("");
        mainPanel.add(balanceLabel, cell(8, 0, 2, 0, 0, 0, 0));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Vrsta", "Kategorija", "Iznos", "Opis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final TransactionManager manager;
    private List<Transaction> transactions = new ArrayList<>();

    public FinanceTrackerForm(App app) {
        manager = new TransactionManager(app.getUser().getId());
        backButton.addActionListener(e -> app.back());
        typeCombo.setModel(new DefaultComboBoxModel<>(new String[]{Transaction.INCOME, Transaction.EXPENSE}));
        categoryCombo.setModel(new DefaultComboBoxModel<>(Transaction.CATEGORIES));
        transactionTable.setModel(model);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.setRowHeight(24);

        addButton.addActionListener(e -> add());
        updateButton.addActionListener(e -> update());
        deleteButton.addActionListener(e -> delete());
        exportButton.addActionListener(e -> export());
        transactionTable.getSelectionModel().addListSelectionListener(e -> loadSelected());
        refresh();
    }

    /** Učitava odabrani red u polja za unos. */
    private void loadSelected() {
        Transaction t = selected();
        if (t == null) return;
        typeCombo.setSelectedItem(t.getType());
        categoryCombo.setSelectedItem(t.getCategory());
        amountField.setText(money(t.getAmount()));
        descriptionField.setText(t.getDescription());
    }

    private Transaction selected() {
        int row = transactionTable.getSelectedRow();
        return row < 0 ? null : transactions.get(row);
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("izvjestaj.txt"));
        if (chooser.showSaveDialog(mainPanel) != JFileChooser.APPROVE_OPTION) return;
        try {
            ReportExporter.export(transactions, chooser.getSelectedFile().toPath());
            message("Izvještaj je snimljen.");
        } catch (java.io.IOException ex) {
            message("Greška pri snimanju: " + ex.getMessage());
        }
    }

    private void delete() {
        Transaction t = selected();
        if (t == null) {
            message("Prvo odaberite transakciju u tabeli.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(mainPanel,
                "Jeste li sigurni da želite izbrisati ovu transakciju?",
                "Potvrda brisanja", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        manager.deleteTransaction(t);
        clearForm();
        refresh();
    }

    private void update() {
        Transaction old = selected();
        if (old == null) {
            message("Prvo odaberite transakciju u tabeli.");
            return;
        }
        Transaction t = readForm(old.getId());
        if (t == null) return;
        manager.updateTransaction(t);
        clearForm();
        refresh();
    }

    private void add() {
        Transaction t = readForm(null);
        if (t == null) return;
        manager.addTransaction(t);
        clearForm();
        refresh();
    }

    /** Čita i provjerava unos; vraća null ako unos nije ispravan. */
    private Transaction readForm(org.bson.types.ObjectId id) {
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            message("Iznos mora biti broj!");
            return null;
        }
        if (!(amount > 0) || Double.isInfinite(amount)) {
            message("Iznos mora biti veći od nule!");
            return null;
        }
        String description = descriptionField.getText().trim();
        if (description.isEmpty()) {
            message("Opis ne može biti prazan!");
            return null;
        }
        return new Transaction(id, (String) typeCombo.getSelectedItem(),
                (String) categoryCombo.getSelectedItem(), amount, description);
    }

    private void clearForm() {
        amountField.setText("");
        descriptionField.setText("");
        transactionTable.clearSelection();
    }

    private void refresh() {
        transactions = manager.getAllTransactions();
        model.setRowCount(0);
        for (Transaction t : transactions) {
            model.addRow(new Object[]{t.getType(), t.getCategory(), money(t.getAmount()), t.getDescription()});
        }
        double income = TransactionManager.total(transactions, Transaction.INCOME);
        double expense = TransactionManager.total(transactions, Transaction.EXPENSE);
        incomeLabel.setText("Prihod: " + money(income) + " KM");
        expenseLabel.setText("Rashod: " + money(expense) + " KM");
        balanceLabel.setText("Saldo: " + money(income - expense) + " KM");
    }

    private static String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(mainPanel, text);
    }

}
