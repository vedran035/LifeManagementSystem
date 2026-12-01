package lifeapp;

import org.bson.types.ObjectId;

/** Registrovani korisnik i njegovi lični podaci. */
public class User {
    private final ObjectId id;
    private final String username;
    private String fullName;
    private String email;
    private Theme theme;

    public User(ObjectId id, String username, String fullName, String email, Theme theme) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.theme = theme;
    }

    public ObjectId getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Theme getTheme() { return theme; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setTheme(Theme theme) { this.theme = theme; }
}
