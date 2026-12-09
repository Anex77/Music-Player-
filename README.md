# Music Player & Management System

A JavaFX desktop application for exploring a MySQL-backed music library and demonstrating data structures and algorithms. Audio playback is not implemented; selecting a song updates the library and player information only.

## Requirements

Install these before setting up the project:

1. **Git** (to clone the source), or download the repository ZIP from GitHub.
2. **JDK 20** and configure `JAVA_HOME` and `PATH` so `java -version` works.
3. **Apache Maven 3.8+** and configure `PATH` so `mvn -version` works.
4. **MySQL Server 8**. MySQL Workbench is optional but makes the database setup easier.

The first Maven build downloads the Java libraries declared in `pom.xml` (JavaFX, MySQL Connector/J, jBCrypt, and test-only JUnit) from Maven Central. You do not need to download these libraries separately. A network connection is required the first time.

## Prepare the Windows environment

1. Install **JDK 20**. In Windows Environment Variables, set `JAVA_HOME` to the JDK installation folder (the folder containing `bin`), then add `%JAVA_HOME%\bin` to `Path`.
2. Install **Apache Maven 3.8+** and add its `bin` folder to `Path`.
3. Install **MySQL Server 8** and start its service. MySQL Workbench is optional.
4. Open a new PowerShell window and verify the tools are available:

   ```powershell
   java -version
   mvn -version
   ```

   Confirm Java reports version 20 and Maven reports a Java 20 runtime. If either command is not recognized, check `JAVA_HOME` and `Path`, then open a new terminal.

## Download the source

Choose one method:

### Option A: Git

```powershell
git clone https://github.com/Anex77/Music-Player-.git
cd Music-Player-
```

### Option B: Download ZIP

1. Open <https://github.com/Anex77/Music-Player->.
2. Select **Code → Download ZIP** and extract the archive.
3. Open PowerShell in the extracted `Music-Player-` project folder (the folder containing `pom.xml`).

## Install and configure

### 1. Create the database and application account

Start MySQL Server. Using MySQL Workbench or a MySQL administrator account, create a database and a dedicated account for the app. Replace the example password with a unique, strong password:

```sql
CREATE DATABASE music_player_db;
CREATE USER 'music_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
    ON music_player_db.* TO 'music_app'@'localhost';
```

Do not use the example password, expose database credentials, or use the MySQL `root` account for normal app runs.

### 2. Create the initial tables

The repository includes an initial schema script; it creates the tables needed for a fresh database and does not drop existing data.

- **MySQL Workbench:** open `database/000_initial_schema.sql`, select `music_player_db` as the default schema, then execute the script.
- **MySQL command line (PowerShell):** from the project folder run `Get-Content .\database\000_initial_schema.sql | mysql -u root -p music_player_db`.

On its first launch, the application applies the remaining schema migrations and seeds the sample song catalogue and public playlists. The SQL files `database/001_auth_and_history.sql` and `database/002_seed_songs.sql` are available for manual migration/catalogue setup; they are not required when the application account has the migration permissions shown above.

### 3. Set the database connection

In PowerShell, from the project folder, copy the example configuration:

```powershell
Copy-Item .env.example .env
notepad .env
```

In `.env`, replace the example values with the local MySQL account you created: set `MUSIC_DB_USER` and `MUSIC_DB_PASSWORD`, and set `MUSIC_DB_URL` if your server uses a different host, port, or database. The sample values in `.env.example` are placeholders, not working credentials. Keep `.env` private; it is excluded from Git. Do not paste real credentials into source files, screenshots, or documentation. Environment variables already set in Windows take precedence over values in `.env`.

To create an initial administrator on the first application launch, also set `MUSIC_BOOTSTRAP_ADMIN_USERNAME`, `MUSIC_BOOTSTRAP_ADMIN_EMAIL`, and `MUSIC_BOOTSTRAP_ADMIN_PASSWORD` in `.env`. Use a unique password of at least 8 characters. The administrator must change this temporary password at first login. Remove the three bootstrap settings after the administrator has been created. Admin setup is optional; users can register through the app without it.

### 4. Build and test

Run these commands from the project folder:

```powershell
mvn clean test
```

Maven downloads the dependencies and runs the automated test suite. Tests do not require a live MySQL database.

### 5. Launch the application

```powershell
mvn javafx:run
```

The first launch initializes the database schema and sample catalogue. Sign in with the administrator credentials if you configured bootstrap, or use the sign-up screen to create a regular user. Keep MySQL running while using the app.

## Troubleshooting

- **`MUSIC_DB_USER` or `MUSIC_DB_PASSWORD` is missing:** check that `.env` is in the project folder and contains the corresponding settings. Environment variables take precedence over `.env`.
- **Connection refused / communications link failure:** start MySQL Server and verify the host and port in `MUSIC_DB_URL`.
- **Access denied / migration permission error:** check the MySQL username/password and the grants for `music_player_db`; the first application launch needs the schema migration permissions above.
- **`mvn` or `java` is not recognized:** install Maven/JDK and reopen the terminal after adding them to `PATH`.
- **JavaFX launch issue:** confirm JDK 20 is active (`java -version`) and run `mvn javafx:run` from the directory containing `pom.xml`.

For schema details, data preservation, and project features, see [PROJECT_GUIDE.md](PROJECT_GUIDE.md).

## Educational use

This repository is public for access and study. Copyright is retained by the project author. Use, modification, and redistribution are permitted only for non-commercial educational purposes under the terms in [LICENSE](LICENSE). Public access does not permit direct pushes to this repository; improvements can be shared through a fork and pull request.
