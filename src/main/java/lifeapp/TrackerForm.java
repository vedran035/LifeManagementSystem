package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import javax.swing.*;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import org.bson.types.ObjectId;

/** Zajednički prozor za sve trackere. Spremljen unos je zaključan dok se ne klikne Uredi. */
public class TrackerForm {
    // Komponente i raspored opisani su u TrackerForm.form
    private JPanel mainPanel;
    private JLabel titleLabel;
    private JTextField dateField;
    private JLabel textLabel;
    private JTextField textField;
    private JLabel valueLabel;
    private JTextField valueField;
    private JLabel choiceLabel;
    private JComboBox<String> choiceCombo;
    private JButton newButton;
    private JButton saveButton;
    private JButton editButton;
    private JButton deleteButton;
    private JTable entryTable;
    private JButton analyticsButton;
    private JButton exportButton;
    private JButton backButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(8, 2, new Insets(20, 24, 20, 24), 10, 10));
        titleLabel = new JLabel("");
        mainPanel.add(titleLabel, cell(0, 0, 2, 0, 0, 0, 0));
        JLabel label2 = new JLabel("Datum (dd.mm.gggg):");
        mainPanel.add(label2, cell(1, 0, 1, 8, 0, 0, 0));
        dateField = new JTextField();
        mainPanel.add(dateField, cell(1, 1, 1, 8, 1, 6, 0));
        textLabel = new JLabel("Tekst:");
        mainPanel.add(textLabel, cell(2, 0, 1, 8, 0, 0, 0));
        textField = new JTextField();
        mainPanel.add(textField, cell(2, 1, 1, 8, 1, 6, 0));
        valueLabel = new JLabel("Vrijednost:");
        mainPanel.add(valueLabel, cell(3, 0, 1, 8, 0, 0, 0));
        valueField = new JTextField();
        mainPanel.add(valueField, cell(3, 1, 1, 8, 1, 6, 0));
        choiceLabel = new JLabel("Izbor:");
        mainPanel.add(choiceLabel, cell(4, 0, 1, 8, 0, 0, 0));
        choiceCombo = new JComboBox<>();
        mainPanel.add(choiceCombo, cell(4, 1, 1, 8, 1, 6, 0));
        JPanel row5 = new JPanel(new GridLayoutManager(1, 4, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row5, cell(5, 0, 2, 0, 1, 3, 3));
        newButton = new JButton("Novi unos");
        row5.add(newButton, cell(0, 0, 1, 0, 1, 3, 0));
        saveButton = new JButton("Sačuvaj");
        row5.add(saveButton, cell(0, 1, 1, 0, 1, 3, 0));
        editButton = new JButton("Uredi");
        row5.add(editButton, cell(0, 2, 1, 0, 1, 3, 0));
        deleteButton = new JButton("Briši");
        row5.add(deleteButton, cell(0, 3, 1, 0, 1, 3, 0));
        entryTable = new JTable();
        mainPanel.add(new JScrollPane(entryTable), cell(6, 0, 2, 0, 3, 7, 7));
        JPanel row7 = new JPanel(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row7, cell(7, 0, 2, 0, 1, 3, 3));
        analyticsButton = new JButton("Analitika");
        row7.add(analyticsButton, cell(0, 0, 1, 0, 1, 3, 0));
        exportButton = new JButton("Save as PDF");
        row7.add(exportButton, cell(0, 1, 1, 0, 1, 3, 0));
        backButton = new JButton("Nazad");
        row7.add(backButton, cell(0, 2, 1, 0, 1, 3, 0));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    private final TrackerModule module;
    private final EntryManager manager;
    private DefaultTableModel model;
    private List<Entry> entries = new ArrayList<>();
    private Entry current; // null za novi unos

    public TrackerForm(App app, TrackerModule module) {
        this.module = module;
        this.manager = new EntryManager(app.getUser().getId(), module.getKey());
        titleLabel.setText(module.getTitle());
        textLabel.setText(module.getTextLabel() + ":");
        choiceLabel.setText(module.getChoiceLabel() + ":");
        boolean hasValue = module.getValueLabel() != null;
        valueLabel.setVisible(hasValue);
        valueField.setVisible(hasValue);
        if (hasValue) valueLabel.setText(module.getValueLabel() + ":");
        choiceCombo.setModel(new DefaultComboBoxModel<>(module.getChoices()));

        List<String> columns = new ArrayList<>(List.of("Datum", module.getTextLabel()));
        if (hasValue) columns.add(module.getValueLabel());
        columns.add(module.getChoiceLabel());
        model = new DefaultTableModel(columns.toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        entryTable.setModel(model);
        entryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        entryTable.setRowHeight(24);

        newButton.addActionListener(e -> newEntry());
        saveButton.addActionListener(e -> save());
        editButton.addActionListener(e -> setLocked(false));
        deleteButton.addActionListener(e -> delete());
        analyticsButton.addActionListener(e -> Ui.report(mainPanel, "Analitika: " + module.getTitle(),
                module.analytics(entries)));
        exportButton.addActionListener(e -> export(app));
        backButton.addActionListener(e -> app.back());
        entryTable.getSelectionModel().addListSelectionListener(e -> {
            int row = entryTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) show(entries.get(row));
        });
        refresh();
        newEntry();
    }

    private void newEntry() {
        current = null;
        entryTable.clearSelection();
        dateField.setText(Dates.format(LocalDate.now()));
        textField.setText("");
        valueField.setText("");
        choiceCombo.setSelectedIndex(0);
        setLocked(false);
    }

    private void show(Entry entry) {
        current = entry;
        dateField.setText(Dates.format(entry.getDate()));
        textField.setText(entry.getText());
        valueField.setText(TrackerModule.number(entry.getValue()));
        choiceCombo.setSelectedItem(entry.getChoice());
        setLocked(true);
    }

    private void setLocked(boolean locked) {
        dateField.setEnabled(!locked);
        textField.setEnabled(!locked);
        valueField.setEnabled(!locked);
        choiceCombo.setEnabled(!locked);
        saveButton.setEnabled(!locked);
        editButton.setEnabled(locked);
        deleteButton.setEnabled(current != null);
    }

    private void save() {
        LocalDate date = Dates.parse(dateField.getText());
        if (date == null) {
            Ui.message(mainPanel, "Datum mora biti u obliku dd.mm.gggg.");
            return;
        }
        String text = textField.getText().trim();
        if (text.isEmpty()) {
            Ui.message(mainPanel, "Polje \"" + module.getTextLabel() + "\" ne može biti prazno.");
            return;
        }
        double value = 0;
        if (module.getValueLabel() != null) {
            try {
                value = Double.parseDouble(valueField.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                value = -1;
            }
            if (!(value >= 0 && value <= module.getMaxValue())) {
                Ui.message(mainPanel, module.getValueLabel() + ": unesite broj od 0 do "
                        + TrackerModule.number(module.getMaxValue()) + ".");
                return;
            }
        }
        ObjectId id = manager.save(new Entry(current == null ? null : current.getId(), date, text, value,
                (String) choiceCombo.getSelectedItem()));
        refresh();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getId().equals(id)) {
                entryTable.setRowSelectionInterval(i, i);
                show(entries.get(i));
            }
        }
    }

    private void delete() {
        if (current == null || !Ui.confirm(mainPanel, "Jeste li sigurni da želite izbrisati ovaj unos?")) return;
        manager.delete(current);
        refresh();
        newEntry();
    }

    private void refresh() {
        entries = manager.getAll();
        model.setRowCount(0);
        for (Entry e : entries) {
            List<Object> row = new ArrayList<>(List.of(Dates.format(e.getDate()), e.getText()));
            if (module.getValueLabel() != null) row.add(TrackerModule.number(e.getValue()));
            row.add(e.getChoice());
            model.addRow(row.toArray());
        }
    }

    private void export(App app) {
        Path file = Ui.chooseFile(mainPanel, module.getKey() + "_tracker.pdf");
        if (file == null) return;
        StringBuilder text = new StringBuilder("Korisnik: " + app.getUser().getFullName() + "\n\nUnosi:\n");
        for (Entry e : entries) {
            text.append(Dates.format(e.getDate())).append("  ").append(e.getText());
            if (module.getValueLabel() != null) {
                text.append("  ").append(module.getValueLabel()).append(": ").append(TrackerModule.number(e.getValue()));
            }
            text.append("  (").append(e.getChoice()).append(")\n");
        }
        text.append("\nAnalitika:\n").append(module.analytics(entries));
        try {
            PdfExporter.export(module.getTitle(), text.toString(), file);
            Ui.message(mainPanel, "PDF je snimljen.");
        } catch (IOException ex) {
            Ui.message(mainPanel, "Greška pri snimanju: " + ex.getMessage());
        }
    }
}
