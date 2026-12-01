package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import javax.swing.*;
import java.awt.Insets;

/** Početni prozor: prijava ili prelazak na registraciju. */
public class LoginForm {
    // Komponente i raspored opisani su u LoginForm.form
    private JPanel mainPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(5, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("Life Management System");
        mainPanel.add(label1, cell(0, 0, 2, 0, 0, 0, 0));
        JLabel label2 = new JLabel("Korisničko ime:");
        mainPanel.add(label2, cell(1, 0, 1, 8, 0, 0, 0));
        usernameField = new JTextField();
        mainPanel.add(usernameField, cell(1, 1, 1, 8, 1, 6, 0));
        JLabel label4 = new JLabel("Lozinka:");
        mainPanel.add(label4, cell(2, 0, 1, 8, 0, 0, 0));
        passwordField = new JPasswordField();
        mainPanel.add(passwordField, cell(2, 1, 1, 8, 1, 6, 0));
        JPanel row3 = new JPanel(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), 10, 10));
        mainPanel.add(row3, cell(3, 0, 2, 0, 1, 3, 3));
        loginButton = new JButton("Prijava");
        row3.add(loginButton, cell(0, 0, 1, 0, 1, 3, 0));
        registerButton = new JButton("Registracija");
        row3.add(registerButton, cell(0, 1, 1, 0, 1, 3, 0));
        mainPanel.add(new Spacer(), cell(4, 0, 2, 0, 2, 1, 6));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    public LoginForm(App app) {
        loginButton.addActionListener(e -> login(app));
        passwordField.addActionListener(e -> login(app));
        registerButton.addActionListener(e -> app.open(new RegisterForm(app).getMainPanel()));
    }

    private void login(App app) {
        User user = new UserManager().login(usernameField.getText().trim(), passwordField.getPassword());
        if (user == null) {
            Ui.message(mainPanel, "Pogrešno korisničko ime ili lozinka.");
            return;
        }
        passwordField.setText("");
        app.login(user);
    }
}
