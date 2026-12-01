package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import javax.swing.*;
import java.awt.Insets;

/** Glavni meni nakon prijave. */
public class MainMenuForm {
    // Komponente i raspored opisani su u MainMenuForm.form
    private JPanel mainPanel;
    private JLabel welcomeLabel;
    private JButton profileButton;
    private JButton financeButton;
    private JButton trackersButton;
    private JButton logoutButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(7, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("Life Management System - Main Menu");
        mainPanel.add(label1, cell(0, 0, 2, 0, 0, 0, 0));
        welcomeLabel = new JLabel("");
        mainPanel.add(welcomeLabel, cell(1, 0, 2, 0, 0, 0, 0));
        profileButton = new JButton("View Profile");
        mainPanel.add(profileButton, cell(2, 0, 2, 0, 1, 6, 0));
        financeButton = new JButton("Financeapp");
        mainPanel.add(financeButton, cell(3, 0, 2, 0, 1, 6, 0));
        trackersButton = new JButton("My Trackers");
        mainPanel.add(trackersButton, cell(4, 0, 2, 0, 1, 6, 0));
        logoutButton = new JButton("Odjava");
        mainPanel.add(logoutButton, cell(5, 0, 2, 0, 1, 6, 0));
        mainPanel.add(new Spacer(), cell(6, 0, 2, 0, 2, 1, 6));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    public MainMenuForm(App app) {
        welcomeLabel.setText("Dobro došli, " + app.getUser().getUsername() + "!");
        profileButton.addActionListener(e -> app.open(new ProfileForm(app).getMainPanel()));
        financeButton.addActionListener(e -> app.open(new FinanceTrackerForm(app).getMainPanel()));
        trackersButton.addActionListener(e -> app.open(new TrackersMenuForm(app).getMainPanel()));
        logoutButton.addActionListener(e -> app.logout());
    }
}
