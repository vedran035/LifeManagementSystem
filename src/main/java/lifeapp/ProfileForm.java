package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import javax.swing.*;
import java.awt.Insets;

/** Pregled i izmjena ličnih podataka, tema i brisanje računa. */
public class ProfileForm {
    // Komponente i raspored opisani su u ProfileForm.form
    private JPanel mainPanel;
    private JLabel usernameLabel;
    private JTextField nameField;
    private JTextField emailField;
    private JComboBox<Theme> themeCombo;
    private JPasswordField passwordField;
    private JButton saveButton;
    private JButton deleteButton;
    private JButton backButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(8, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("View Profile");
        mainPanel.add(label1, cell(0, 0, 2, 0, 0, 0, 0));
        usernameLabel = new JLabel("");
        mainPanel.add(usernameLabel, cell(1, 0, 2, 0, 0, 0, 0));
        JLabel label3 = new JLabel("Ime i prezime:");
        mainPanel.add(label3, cell(2, 0, 1, 8, 0, 0, 0));
        nameField = new JTextField();
        mainPanel.add(nameField, cell(2, 1, 1, 8, 1, 6, 0));
        JLabel label5 = new JLabel("Email:");
        mainPanel.add(label5, cell(3, 0, 1, 8, 0, 0, 0));
        emailField = new JTextField();
        mainPanel.add(emailField, cell(3, 1, 1, 8, 1, 6, 0));
        JLabel label7 = new JLabel("Tema:");
        mainPanel.add(label7, cell(4, 0, 1, 8, 0, 0, 0));
        themeCombo = new JComboBox<>();
        mainPanel.add(themeCombo, cell(4, 1, 1, 8, 1, 6, 0));
        JLabel label9 = new JLabel("Nova lozinka (nije obavezno):");
        mainPanel.add(label9, cell(5, 0, 1, 8, 0, 0, 0));
        passwordField = new JPasswordField();
        mainPanel.add(passwordField, cell(5, 1, 1, 8, 1, 6, 0));
        JPanel row6 = new JPanel(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row6, cell(6, 0, 2, 0, 1, 3, 3));
        saveButton = new JButton("Sačuvaj");
        row6.add(saveButton, cell(0, 0, 1, 0, 1, 3, 0));
        deleteButton = new JButton("Obriši račun");
        row6.add(deleteButton, cell(0, 1, 1, 0, 1, 3, 0));
        backButton = new JButton("Nazad");
        row6.add(backButton, cell(0, 2, 1, 0, 1, 3, 0));
        mainPanel.add(new Spacer(), cell(7, 0, 2, 0, 2, 1, 6));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    public ProfileForm(App app) {
        User user = app.getUser();
        usernameLabel.setText("Korisničko ime: " + user.getUsername());
        nameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
        themeCombo.setModel(new DefaultComboBoxModel<>(Theme.values()));
        themeCombo.setSelectedItem(user.getTheme());

        saveButton.addActionListener(e -> save(app));
        deleteButton.addActionListener(e -> delete(app));
        backButton.addActionListener(e -> app.back());
    }

    private void save(App app) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();
        String error = UserManager.validate(name, email);
        if (error == null && password.length > 0 && password.length < 6) {
            error = "Lozinka mora imati najmanje 6 znakova.";
        }
        if (error != null) {
            Ui.message(mainPanel, error);
            return;
        }
        User user = app.getUser();
        user.setFullName(name);
        user.setEmail(email);
        user.setTheme((Theme) themeCombo.getSelectedItem());
        new UserManager().update(user, password);
        passwordField.setText("");
        app.applyTheme();
        Ui.message(mainPanel, "Podaci su sačuvani.");
    }

    private void delete(App app) {
        if (!Ui.confirm(mainPanel, "Jeste li sigurni da želite obrisati račun i sve podatke?")) return;
        new UserManager().delete(app.getUser().getId());
        app.logout();
    }
}
