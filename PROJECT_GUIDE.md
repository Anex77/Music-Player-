# Music Player and Management System

## Academic Phase Checklist

### Phase 1: Linear Data Structures (CLO1)

- **Input data:** `Song` contains the ID, title, artist, album, and duration loaded from MySQL.
- **Array library:** `SongLibrary` stores songs in an array and supports adding, removing, displaying, and searching.
- **Doubly linked playlist:** `DoublyLinkedPlaylist` supports insertion, deletion, traversal, selection by Song ID, and previous/next navigation.
- **Linked stack:** `RecentlyPlayedStack` uses push/pop for recently played tracks.
- **Linked queue:** `PlayNextQueue` uses enqueue/dequeue in FIFO order.
- **Singly linked liked list:** `LikedSongsList` supports adding, duplicate detection, checking, and removal.
- **Expression handling:** `ExpressionValidator` uses a linked stack to validate matching `()`, `[]`, and `{}` delimiters.
- **Verification:** `LinearDataStructuresTest` and `ExpressionValidatorTest` cover navigation, removal, FIFO/LIFO behavior, duplicate likes, and balanced/unbalanced delimiters.

### Phase 2: Trees and Graphs (CLO2)

- **Binary Search Tree:** `SongBST` inserts and searches using Song ID. Average insertion/search is O(log n); the unbalanced worst case is O(n).
- **Traversals:** `inOrderTraversal`, `preOrderTraversal`, and `postOrderTraversal` return lists. Each traversal is O(n).
- **Adjacency-list graph:** `SongGraph` connects songs sharing an artist or album. It is undirected. Constructing relationships compares song pairs, O(V^2); the graph uses O(V + E) storage.
- **BFS and DFS:** Both return traversal order from a starting Song ID and take O(V + E). Unknown IDs return an empty list.
- **JavaFX demonstration:** Algorithm Lab offers all three BST traversals plus Graph BFS and Graph DFS.
- **Verification:** `SongBSTTest` and `SongGraphTest` verify traversal order, isolated vertices, and unknown start IDs.

### Phase 3: Searching and Sorting (CLO2)

- **Linear search:** `SongLibrary.linearSearchBySongName` scans the array for an exact, case-insensitive title. Worst-case time is O(n).
- **Binary search:** `SongLibrary.binarySearchBySongName` searches the array by title, not the BST. It first runs Merge Sort by title when the array is not currently sorted by that key. The sort is O(n log n); subsequent binary searches are O(log n).
- **Comparison metrics:** The `WithMetrics` methods return the song, comparison count, and whether a sorting pass was required. The JavaFX Algorithm Lab displays those counts and costs.
- **Merge Sort:** The library retains sorting by song name and artist. Both are O(n log n) time and O(n) auxiliary space.
- **Verification:** `SongLibraryTest` checks exact matches, misses, case handling, comparison counts, defensive array snapshots, and binary-search sorting preparation.

### Phase 4: Basic Algorithmic Problem Solving (CLO3)

- **Chosen problem:** `GreedyPlaylistBuilder` fills a time limit by choosing the shortest songs first.
- **Greedy rule:** Assume every song has equal value; choosing the shortest remaining track maximizes the number of tracks that fit. Sorting and selection take O(n log n) time and O(n) extra space.
- **Input:** Song durations must use `m:ss`; the time limit is entered in seconds.
- **Workflow:** Algorithm Lab displays the selected songs and total duration. “Use plan as playlist” replaces the selected saved playlist in MySQL transactionally.
- **Limitations:** This rule maximizes track count only when songs have equal value. It does not optimize preference, artist diversity, or a score per song. A 0/1 Knapsack model would be needed for varying song values.
- **Verification:** `GreedyPlaylistBuilderTest` covers a full-fit selection, no-fit case, negative limits, and invalid durations.

## Demonstration Cases and Expected Results

- **Balanced delimiters:** `(a + [b * {c}])` returns `true`; `([)]` returns `false`; an unmatched `(` returns `false`.
- **BST traversal:** Insert IDs `20, 10, 30`. Inorder returns `10, 20, 30`; preorder returns `20, 10, 30`; postorder returns `10, 30, 20`.
- **Song graph:** Song 1 shares an artist with Song 2; Song 2 shares an album with Song 3; Song 4 has no links. BFS from 1 returns `1, 2, 3`; BFS from 4 returns `4`; unknown ID returns an empty result.
- **Search comparison:** With titles inserted as `Charlie, Alpha, Bravo`, linear search for `Alpha` returns song 2 after 2 comparisons. Binary search for `Charlie` returns song 3 after sorting and 2 binary-search comparisons.
- **Greedy playlist:** For durations `5:00, 4:00, 2:00` and a `360` second limit, the plan selects the `2:00` and `4:00` songs, totaling `360` seconds.
- **Playlist/queue/stack/likes:** Tests assert playlist navigation/removal, queue order `first then second`, stack order `second then first`, and duplicate-like rejection/removal.

## Database and Session State

- `DBConnection` reads `MUSIC_DB_URL`, `MUSIC_DB_USER`, and `MUSIC_DB_PASSWORD` from the process environment. There are no database credentials in Java source.
- `DatabaseMigrator` applies the additive migration once, tracked in `app_schema_migrations`. It adds user profile/authentication fields, the USER/ADMIN role constraint, an auto-increment song ID, and the per-user `recently_played` table.
- The follow-up `002_public_playlists` migration adds `playlist_type` and a unique nullable `system_key`, makes playlist ownership nullable for system-owned public lists, and checks that PUBLIC and PRIVATE records have the correct ownership shape. It does not drop or rewrite existing private playlist or membership rows.
- The song ID alteration temporarily disables foreign-key checks on the migration connection because existing playlist and like relationships reference `songs.song_id`. The ID column remains an `INT`, checks are restored immediately afterward, and existing song and relationship rows are preserved.
- The SQL migration files are in `database/001_auth_and_history.sql` and `database/002_seed_songs.sql`. They preserve existing users, songs, playlists, likes, and junction rows.
- `SongSeeder` idempotently adds the 35 curated catalogue entries to the existing 15-song database. It checks titles with a prepared query, inserts only missing records, and leaves song IDs to MySQL. The expected starting state therefore becomes 50 songs; any other pre-existing valid catalogue entries are preserved rather than removed.
- Five shared collections (Daily Mix, Focus Mode, Chill Hits, Workout Boost, Late Night Vibes) are seeded as `PUBLIC` records with 10 existing catalogue songs each. New custom playlists remain `PRIVATE` and owned by the signed-in user. Public rows have no `user_id`; DAO writes to playlists require private ownership, and bulk additions to a user's custom playlist run in a transaction and skip duplicates.
- Existing users receive the normal `USER` role. Because the old schema did not have password data, their password hashes remain empty. An administrator can issue a temporary password from **Admin Dashboard → View users**; that account must change it at its next login. Existing playlists and likes remain associated with the same user IDs.
- The first administrator is provisioned only when `MUSIC_BOOTSTRAP_ADMIN_PASSWORD` is set and there is no current ADMIN. The requested username can be `admin`; the supplied initial password is BCrypt-hashed, marked for mandatory first-login change, and is never embedded in Java. Remove the bootstrap environment variables after initialization.
- New registrations are always assigned `USER`. Passwords use BCrypt. Login uses username or email.
- Playlist and liked-song operations are scoped to the logged-in `UserSession`; playlist DAO methods verify ownership in SQL. Admin song operations check both the in-memory role and the persisted database role.
- Song add/edit writes to MySQL before refreshing the array library, BST, and graph. Song delete removes playlist, like, and history rows and the song within one transaction.
- Playlist membership, likes, and recently played entries are saved immediately. Recently Played history loads for the signed-in user and displays each MySQL `played_at` timestamp. Play Next remains session-only.
- The admin dashboard obtains song, user, playlist, and like counts from MySQL. Admin song IDs are generated by MySQL after migration.
- This is a desktop JDBC design, not a tamper-proof security boundary: anyone who can alter the client or obtain its database account can bypass client-side role checks. Use a dedicated least-privilege MySQL account and run on a trusted machine.
- The interface describes track selection and queue advancement; **audio playback is not implemented**.
- Login and registration share the supplied `Images/Login and signup.png` background and one Stage/Scene; switching authentication modes only replaces the scrollable form panel. The authentication and player windows start maximized while retaining normal window controls.
- The Home screen rotates through the database-backed public playlists every 2.5 seconds using the supplied, aspect-preserving banner images. Transparent, accessible JavaFX hit targets overlay the embedded Explore, Previous, Next, and indicator controls; rotation pauses while the pointer is over the banner.
- The bottom volume slider and mute control persist a separate preference per user. They are explicitly UI preferences only because audio playback is not implemented.
- Song artwork uses exact normalized title-and-artist matches from the iTunes Search API. The service tries 1000x1000 and 600x600 artwork URL variants, rejects images smaller than 300x300, saves the largest successful image under `~/.musicplayer/artwork`, and loads it asynchronously. Failed lookups keep the in-app gradient/music-note fallback. Public playlist and banner images are local resources and remain aspect-preserving.

## Run and Test

Use **VS Code** and open the `MusicPlayerDS` directory (the directory containing `pom.xml`). In the integrated PowerShell terminal:

```powershell
Set-Location 'D:\My Projects\2026 projects\Music Player and Mangement System (DS)\MusicPlayerDS'
java -version
mvn -version
mvn test
mvn javafx:run
```

The application requires MySQL Server 8 and the `music_player_db` database. `mvn test` does not require MySQL. For a fresh install, create the database and run `database/000_initial_schema.sql` first; the application account then needs SELECT/INSERT/UPDATE/DELETE and schema-migration privileges (CREATE/ALTER/INDEX/REFERENCES) for startup migrations and seed data. Step-by-step source download and setup instructions are in `README.md`.

### Database Setup

1. Rotate the database password previously embedded in the project. Create a dedicated MySQL account; do not use `root` for normal runs. For migration/bootstrap, the account needs the migration privileges (CREATE/ALTER/INDEX/REFERENCES) plus SELECT/INSERT/UPDATE/DELETE. After the schema is migrated, use a runtime account with only the required DML privileges.
2. Set `MUSIC_DB_URL` to `jdbc:mysql://localhost:3306/music_player_db`, and set `MUSIC_DB_USER` and `MUSIC_DB_PASSWORD`. The application reads process environment variables first, then falls back to a `.env` file in the project working directory. Copy `.env.example` to `.env` and set your local values there; `.env` is ignored by Git. The same lookup applies to the optional `MUSIC_BOOTSTRAP_ADMIN_*` settings. Remove those bootstrap entries after the initial administrator has been created.
3. For a new empty database, select `music_player_db` and execute `database/000_initial_schema.sql` to create the required base tables. On app startup, the Java migrator applies authentication/history and public-playlist schema changes, seeds missing catalogue songs, and idempotently creates the five shared playlists. If applying SQL manually, run `database/001_auth_and_history.sql` after the initial schema, then `database/002_seed_songs.sql`; neither script drops or recreates tables. The Java startup migrator still applies the separate public-playlist schema migration.
4. To provision the initial admin, set `MUSIC_BOOTSTRAP_ADMIN_USERNAME=admin`, `MUSIC_BOOTSTRAP_ADMIN_EMAIL` to an email you control, and `MUSIC_BOOTSTRAP_ADMIN_PASSWORD` to a unique, strong initial password for the first app launch. Do not use shared or example passwords. After initialization, remove the bootstrap variables. On first login, the app requires a new password.
5. Registration creates normal USER accounts. Do not grant roles by changing the signup form; only a database administrator should provision or change ADMIN roles.

Example for a hidden, process-only password prompt in PowerShell:

```powershell
$secure = Read-Host 'Database password' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:MUSIC_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
```

Use the same pattern for `MUSIC_BOOTSTRAP_ADMIN_PASSWORD`. Remove credentials from the environment after use with `Remove-Item Env:\MUSIC_DB_PASSWORD` and `Remove-Item Env:\MUSIC_BOOTSTRAP_ADMIN_PASSWORD`.

The current automated suite verifies the existing algorithms plus local input-validation and non-admin access guards. Full signup/login/song CRUD persistence tests require a separately configured disposable MySQL test database; they are not run against the user's live data.

## New Feature Paths

- Authentication, password changes, validation: `src/main/java/com/musicplayer/services/AuthenticationService.java`
- Roles and session data: `src/main/java/com/musicplayer/model/UserRole.java`, `UserSession.java`, and `UserAccount.java`
- Database bootstrap/migration and song seeding: `src/main/java/com/musicplayer/database/DatabaseMigrator.java` and `SongSeeder.java`
- Public playlist setup: `src/main/java/com/musicplayer/database/PublicPlaylistSeeder.java` and `PlaylistDAO.java`
- Artwork lookup and disk cache: `src/main/java/com/musicplayer/services/ArtworkService.java`
- Admin song CRUD/statistics: `src/main/java/com/musicplayer/database/AdminDAO.java`
- Admin user information and temporary password reset: `src/main/java/com/musicplayer/model/UserSummary.java` and `AdminDAO.java`
- Per-user history persistence: `src/main/java/com/musicplayer/database/RecentlyPlayedDAO.java`
- Admin/login/signup/player UI: `src/main/java/com/musicplayer/MusicPlayerApplication.java`
- SQL scripts: `database/001_auth_and_history.sql` and `database/002_seed_songs.sql`
- New focused tests: `src/test/java/com/musicplayer/services/AuthenticationServiceTest.java` and `src/test/java/com/musicplayer/database/AdminDAOTest.java`

## Faculty Demonstration

1. Start MySQL, configure the environment variables, migrate the schema, and run `mvn test`.
2. Start `mvn javafx:run`, sign in as the initialized admin, and change the temporary password when asked.
3. Open Admin Dashboard and show the database-backed counts; open Manage Songs to add, edit, search, and delete tracks.
4. Log out, register/sign in as a normal user, and demonstrate that admin navigation is not available.
5. Create or rename a playlist, add/remove tracks, like/unlike a song, mark tracks played, then sign out and back in to show persistent personal data.
6. In Algorithm Lab demonstrate BST traversals, BFS/DFS, linear and binary search, both merge sorts, greedy playlist planning, and balanced delimiters.
7. Explain that Play Next is intentionally session-only and that the interface updates track selection/history but does not emit audio.
