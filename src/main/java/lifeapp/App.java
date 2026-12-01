package lifeapp;

import java.awt.Dimension;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Glavni prozor: prikazuje ekrane, pamti prijavljenog korisnika i primjenjuje temu. */
public class App {
    private final JFrame frame = new JFrame("Life Management System");
    private final Deque<JPanel> history = new ArrayDeque<>();
    private User user;

    public App() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(760, 580));
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        logout();
        frame.setVisible(true);
    }

    public void open(JPanel panel) {
        history.push(panel);
        showTop();
    }

    public void back() {
        if (history.size() > 1) history.pop();
        showTop();
    }

    public void login(User loggedIn) {
        user = loggedIn;
        history.clear();
        open(new MainMenuForm(this).getMainPanel());
    }

    public void logout() {
        user = null;
        history.clear();
        open(new LoginForm(this).getMainPanel());
    }

    public void applyTheme() {
        Ui.apply(history.peek(), user == null ? Theme.PLAVA : user.getTheme());
        frame.repaint();
    }

    private void showTop() {
        frame.setContentPane(history.peek());
        applyTheme();
        frame.revalidate();
    }

    public User getUser() { return user; }
}
