package lifeapp;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;

/** Pomoćne metode za dijaloge i primjenu teme. */
public final class Ui {
    private Ui() { }

    public static void message(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text);
    }

    public static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Potvrda", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public static void report(Component parent, String title, String text) {
        JTextArea area = new JTextArea(text, 20, 65);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(parent, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }

    /** Dijalog za snimanje; vraća null ako korisnik odustane. */
    public static Path chooseFile(Component parent, String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(defaultName));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        Path file = chooser.getSelectedFile().toPath();
        if (Files.exists(file) && !confirm(parent, "Datoteka već postoji. Zamijeniti je?")) return null;
        return file;
    }

    /** Boji komponentu i sve unutar nje prema temi. */
    public static void apply(Component c, Theme theme) {
        if (c instanceof JButton button) {
            button.setBackground(theme.accent);
            button.setForeground(theme.accentText);
            button.setOpaque(true);
        } else if (c instanceof javax.swing.text.JTextComponent field) {
            field.setDisabledTextColor(Color.DARK_GRAY); // zaključan unos ostaje čitljiv
        } else if (c instanceof JLabel label) {
            label.setForeground(theme.text);
        } else if (c instanceof JTable table) {
            table.setBackground(theme.background);
            table.setForeground(theme.text);
            table.setSelectionBackground(theme.accent);
            table.setSelectionForeground(theme.accentText);
            table.setGridColor(Color.GRAY);
            table.getTableHeader().setBackground(theme.accent);
            table.getTableHeader().setForeground(theme.accentText);
        } else if (c instanceof JPanel || c instanceof JViewport || c instanceof JScrollPane) {
            c.setBackground(theme.background);
        }
        if (c instanceof Container container && !(c instanceof JComboBox)) {
            for (Component child : container.getComponents()) apply(child, theme);
        }
    }
}
