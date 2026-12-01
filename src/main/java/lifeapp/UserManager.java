package lifeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;

/** Registracija, prijava i CRUD nad ličnim podacima. */
public class UserManager {
    private final MongoCollection<Document> users = MongoDBConnection.getDatabase().getCollection("users");

    /** Vraća poruku o grešci ili null ako je registracija uspjela. */
    public String register(String username, char[] password, String fullName, String email, Theme theme) {
        if (username.length() < 3) return "Korisničko ime mora imati najmanje 3 znaka.";
        if (password.length < 6) return "Lozinka mora imati najmanje 6 znakova.";
        String error = validate(fullName, email);
        if (error != null) return error;
        if (users.find(Filters.eq("username", username)).first() != null) return "Korisničko ime je zauzeto.";
        String salt = PasswordHasher.newSalt();
        users.insertOne(new Document("username", username)
                .append("salt", salt)
                .append("passwordHash", PasswordHasher.hash(password, salt))
                .append("fullName", fullName)
                .append("email", email)
                .append("theme", theme.name()));
        return null;
    }

    /** Vraća korisnika ili null ako podaci nisu tačni. */
    public User login(String username, char[] password) {
        Document d = users.find(Filters.eq("username", username)).first();
        if (d == null || !PasswordHasher.matches(password, d.getString("salt"), d.getString("passwordHash"))) {
            return null;
        }
        return new User(d.getObjectId("_id"), username, d.getString("fullName"),
                d.getString("email"), Theme.fromName(d.getString("theme")));
    }

    public static String validate(String fullName, String email) {
        if (fullName.isEmpty()) return "Ime i prezime su obavezni.";
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "Email adresa nije ispravna.";
        return null;
    }

    /** Snima izmijenjene lične podatke i temu; lozinka se mijenja samo ako je unesena nova. */
    public void update(User user, char[] newPassword) {
        Document d = users.find(Filters.eq("_id", user.getId())).first();
        if (d == null) return;
        d.put("fullName", user.getFullName());
        d.put("email", user.getEmail());
        d.put("theme", user.getTheme().name());
        if (newPassword.length > 0) {
            String salt = PasswordHasher.newSalt();
            d.put("salt", salt);
            d.put("passwordHash", PasswordHasher.hash(newPassword, salt));
        }
        users.replaceOne(Filters.eq("_id", user.getId()), d);
    }

    /** Briše korisnika zajedno sa svim njegovim zapisima. */
    public void delete(ObjectId userId) {
        for (String name : new String[]{"transactions", "trackerEntries"}) {
            MongoDBConnection.getDatabase().getCollection(name).deleteMany(Filters.eq("userId", userId));
        }
        users.deleteOne(Filters.eq("_id", userId));
    }
}
