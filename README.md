# Life Management System

Desktop aplikacija za organizaciju svakodnevnog života (Java Swing + MongoDB), drugi projekat iz predmeta Programiranje u Javi.

## Setup
1. Instalirati JDK 17 ili noviji, IntelliJ IDEA i MongoDB Community Server.
2. Pokrenuti MongoDB na `mongodb://localhost:27017`.
3. U IntelliJ-u: **File > Open** i odabrati folder projekta (`pom.xml`). Maven preuzima `mongodb-driver-sync 4.11.0` i `forms_rt`.
4. Pokrenuti klasu `lifeapp.Main`.

Baza `lifeManagementDB` i kolekcije (`users`, `transactions`, `trackerEntries`) kreiraju se pri prvom unosu.

## Korištenje
1. **Registracija**: korisničko ime (najmanje 3 znaka), lozinka (najmanje 6), ime i prezime, email i tema.
2. **Prijava** otvara Main Menu.
3. **View Profile**: izmjena ličnih podataka, teme i lozinke ili brisanje računa sa svim podacima.
4. **Financeapp** (projekat 1): prihodi i rashodi, ažuriranje, brisanje uz potvrdu, saldo i export u TXT.
5. **My Trackers**: četiri modula.

| Modul | Unos | Analitika |
|---|---|---|
| Habit tracker | navika, urađeno | procenat ispunjenosti, ukupno i po navici |
| Sleep tracker | sati sna, kvalitet, bilješka | prosjek sati, broj dobrih noći |
| Yoga / fitness planner | aktivnost, minute, intenzitet | treninzi po sedmici, ukupno minuta |
| Meal planner | jelo, kalorije, obrok | kalorije po danu i prosjek |

U trackeru se spremljen unos zaključava. **Uredi** ga otključava, **Briši** uklanja uz potvrdu, **Analitika** prikazuje ASCII grafikon, a **Save as PDF** snima unose i analitiku.

Teme: Plava, Zelena, Roza, Narandžasta, Tamna, Cyberpunk.

## Struktura
| Dio | Klase |
|---|---|
| Prozori (.java + .form) | LoginForm, RegisterForm, MainMenuForm, ProfileForm, FinanceTrackerForm, TrackersMenuForm, TrackerForm |
| Navigacija i izgled | App, Ui, Theme |
| Korisnici | User, UserManager, PasswordHasher |
| Financeapp | Transaction, TransactionManager, ReportExporter |
| Trackeri | TrackerModule i podklase, Entry, EntryManager, Dates |
| Ostalo | MongoDBConnection, PdfExporter |

Lozinke se čuvaju kao PBKDF2 otisak sa solju. Svaki korisnik vidi samo svoje podatke.
