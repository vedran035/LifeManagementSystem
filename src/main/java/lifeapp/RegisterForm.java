package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import javax.swing.*;
import java.awt.Insets;
import java.util.Arrays;

/** Registracija novog korisnika. */
public class RegisterForm {
    // Komponente i raspored opisani su u RegisterForm.form
    private JPanel mainPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField nameField;
    private JTextField emailField;
    private JComboBox<Theme> themeCombo;
    private JButton registerButton;
    private JButton backButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(9, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("Registracija");
        mainPanel.add(label1, cell(0, 0, 2, 0, 0, 0, 0));
        JLabel label2 = new JLabel("Korisničko ime:");
        mainPanel.add(label2, cell(1, 0, 1, 8, 0, 0, 0));
        usernameField = new JTextField();
        mainPanel.add(usernameField, cell(1, 1, 1, 8, 1, 6, 0));
        JLabel label4 = new JLabel("Lozinka:");
        mainPanel.add(label4, cell(2, 0, 1, 8, 0, 0, 0));
        passwordField = new JPasswordField();
        mainPanel.add(passwordField, cell(2, 1, 1, 8, 1, 6, 0));
        JLabel label6 = new JLabel("Ponovite lozinku:");
        mainPanel.add(label6, cell(3, 0, 1, 8, 0, 0, 0));
        confirmField = new JPasswordField();
        mainPanel.add(confirmField, cell(3, 1, 1, 8, 1, 6, 0));
        JLabel label8 = new JLabel("Ime i prezime:");
        mainPanel.add(label8, cell(4, 0, 1, 8, 0, 0, 0));
        nameField = new JTextField();
        mainPanel.add(nameField, cell(4, 1, 1, 8, 1, 6, 0));
        JLabel label10 = new JLabel("Email:");
        mainPanel.add(label10, cell(5, 0, 1, 8, 0, 0, 0));
        emailField = new JTextField();
        mainPanel.add(emailField, cell(5, 1, 1, 8, 1, 6, 0));
        JLabel label12 = new JLabel("Tema:");
        mainPanel.add(label12, cell(6, 0, 1, 8, 0, 0, 0));
        themeCombo = new JComboBox<>();
        mainPanel.add(themeCombo, cell(6, 1, 1, 8, 1, 6, 0));
        JPanel row7 = new JPanel(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row7, cell(7, 0, 2, 0, 1, 3, 3));
        registerButton = new JButton("Registruj se");
        row7.add(registerButton, cell(0, 0, 1, 0, 1, 3, 0));
        backButton = new JButton("Nazad");
        row7.add(backButton, cell(0, 1, 1, 0, 1, 3, 0));
        mainPanel.add(new Spacer(), cell(8, 0, 2, 0, 2, 1, 6));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    public RegisterForm(App app) {
        themeCombo.setModel(new DefaultComboBoxModel<>(Theme.values()));
        registerButton.addActionListener(e -> register(app));
        backButton.addActionListener(e -> app.back());
    }

    private void register(App app) {
        char[] password = passwordField.getPassword();
        if (!Arrays.equals(password, confirmField.getPassword())) {
            Ui.message(mainPanel, "Lozinke se ne podudaraju.");
            return;
        }
        String error = new UserManager().register(usernameField.getText().trim(), password,
                nameField.getText().trim(), emailField.getText().trim(), (Theme) themeCombo.getSelectedItem());
        if (error != null) {
            Ui.message(mainPanel, error);
            return;
        }
        Ui.message(mainPanel, "Registracija je uspjela. Sada se prijavite.");
        app.back();
    }
}
