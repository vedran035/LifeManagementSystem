package lifeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import javax.swing.*;
import java.awt.Insets;

/** Izbor trackera. */
public class TrackersMenuForm {
    // Komponente i raspored opisani su u TrackersMenuForm.form
    private JPanel mainPanel;
    private JButton habitButton;
    private JButton sleepButton;
    private JButton fitnessButton;
    private JButton mealButton;
    private JButton backButton;

    {
        $$$setupUI$$$();
    }

    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(7, 2, new Insets(20, 24, 20, 24), 10, 10));
        JLabel label1 = new JLabel("My Trackers");
        mainPanel.add(label1, cell(0, 0, 2, 0, 0, 0, 0));
        habitButton = new JButton("Habit tracker");
        mainPanel.add(habitButton, cell(1, 0, 2, 0, 1, 6, 0));
        sleepButton = new JButton("Sleep tracker");
        mainPanel.add(sleepButton, cell(2, 0, 2, 0, 1, 6, 0));
        fitnessButton = new JButton("Yoga / fitness planner");
        mainPanel.add(fitnessButton, cell(3, 0, 2, 0, 1, 6, 0));
        mealButton = new JButton("Meal planner");
        mainPanel.add(mealButton, cell(4, 0, 2, 0, 1, 6, 0));
        backButton = new JButton("Nazad");
        mainPanel.add(backButton, cell(5, 0, 2, 0, 1, 6, 0));
        mainPanel.add(new Spacer(), cell(6, 0, 2, 0, 2, 1, 6));
    }

    private static GridConstraints cell(int row, int column, int span, int anchor, int fill, int h, int v) {
        return new GridConstraints(row, column, 1, span, anchor, fill, h, v, null, null, null);
    }

    public JPanel getMainPanel() { return mainPanel; }

    public TrackersMenuForm(App app) {
        habitButton.addActionListener(e -> open(app, new HabitModule()));
        sleepButton.addActionListener(e -> open(app, new SleepModule()));
        fitnessButton.addActionListener(e -> open(app, new FitnessModule()));
        mealButton.addActionListener(e -> open(app, new MealModule()));
        backButton.addActionListener(e -> app.back());
    }

    private void open(App app, TrackerModule module) {
        app.open(new TrackerForm(app, module).getMainPanel());
    }
}
