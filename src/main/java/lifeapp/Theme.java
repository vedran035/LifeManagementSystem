package lifeapp;

import java.awt.Color;

/** Teme koje korisnik može odabrati: pozadina, tekst i boja dugmadi. */
public enum Theme {
    PLAVA("Plava", 0xE8F1FC, 0x10243E, 0x2F6FD0, 0xFFFFFF),
    ZELENA("Zelena", 0xEAF6EC, 0x12301A, 0x2E8B57, 0xFFFFFF),
    ROZA("Roza", 0xFDEBF3, 0x45142C, 0xD6478A, 0xFFFFFF),
    NARANDZASTA("Narandžasta", 0xFFF1E3, 0x40240A, 0xE8801F, 0xFFFFFF),
    TAMNA("Tamna", 0x23262B, 0xE8E8E8, 0x4A5160, 0xFFFFFF),
    CYBERPUNK("Cyberpunk", 0x120A24, 0x39F6FF, 0xFF2A9D, 0xFFFFFF);

    public final String label;
    public final Color background;
    public final Color text;
    public final Color accent;
    public final Color accentText;

    Theme(String label, int background, int text, int accent, int accentText) {
        this.label = label;
        this.background = new Color(background);
        this.text = new Color(text);
        this.accent = new Color(accent);
        this.accentText = new Color(accentText);
    }

    public static Theme fromName(String name) {
        for (Theme t : values()) {
            if (t.name().equals(name)) return t;
        }
        return PLAVA;
    }

    @Override
    public String toString() { return label; }
}
