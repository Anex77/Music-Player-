# -*- coding: utf-8 -*-
"""Builds a viva / return-exam preparation booklet for the Music Player project."""
import os

from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor

BASE = r"D:\My Projects\2026 projects\Music Player and Mangement System (DS)\MusicPlayerDS"
OUT = os.path.join(BASE, "Viva_Preparation_26MCAD07.docx")

doc = Document()

section = doc.sections[0]
section.page_width = Inches(8.27)
section.page_height = Inches(11.69)
for margin in ("left_margin", "right_margin", "top_margin", "bottom_margin"):
    setattr(section, margin, Inches(1))

normal = doc.styles["Normal"]
normal.font.name = "Times New Roman"
normal.font.size = Pt(12)
normal.paragraph_format.space_after = Pt(6)
normal.paragraph_format.line_spacing = 1.15

ACCENT = RGBColor(0x4B, 0x2E, 0x83)


def _run_font(run, name, size, bold=False, italic=False, color=None):
    run.font.name = name
    run.font.size = Pt(size)
    run.bold = bold
    run.italic = italic
    if color:
        run.font.color.rgb = color
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.insert(0, rfonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rfonts.set(qn(attr), name)


def para(text="", size=12, bold=False, italic=False, align="justify", before=0, after=6,
         line=1.15, indent=0.0, font="Times New Roman", color=None):
    p = doc.add_paragraph()
    fmt = p.paragraph_format
    fmt.space_before = Pt(before)
    fmt.space_after = Pt(after)
    fmt.line_spacing = line
    if indent:
        fmt.first_line_indent = Inches(indent)
    fmt.alignment = {"justify": WD_ALIGN_PARAGRAPH.JUSTIFY,
                     "left": WD_ALIGN_PARAGRAPH.LEFT,
                     "center": WD_ALIGN_PARAGRAPH.CENTER}[align]
    if text:
        _run_font(p.add_run(text), font, size, bold, italic, color)
    return p


def h1(text, page_break=False):
    p = para(text, size=15, bold=True, align="left", before=10, after=4, color=ACCENT)
    if page_break:
        p.paragraph_format.page_break_before = True
    return p


def h2(text):
    p = para(text, size=13, bold=True, align="left", before=10, after=3, color=ACCENT)
    p.paragraph_format.keep_with_next = True
    return p


def h3(text):
    p = para(text, size=12, bold=True, align="left", before=8, after=2)
    p.paragraph_format.keep_with_next = True
    return p


def bullets(items, size=11.5):
    for item in items:
        p = doc.add_paragraph(style="List Bullet")
        p.paragraph_format.space_after = Pt(2)
        p.paragraph_format.line_spacing = 1.1
        p.paragraph_format.left_indent = Inches(0.45)
        p.paragraph_format.first_line_indent = Inches(-0.25)
        if isinstance(item, tuple):
            head, rest = item
            _run_font(p.add_run(head), "Times New Roman", size, bold=True)
            _run_font(p.add_run(rest), "Times New Roman", size)
        else:
            _run_font(p.add_run(item), "Times New Roman", size)


def code(lines, size=9.5):
    for index, line in enumerate(lines):
        p = para(line if line else " ", size=size, align="left", before=0, after=0,
                 line=1.0, font="Consolas")
        p.paragraph_format.left_indent = Inches(0.2)
        p.paragraph_format.space_after = Pt(0)
        if index < len(lines) - 1:
            p.paragraph_format.keep_with_next = True


def table(rows, widths=None, header=True, size=10.5):
    t = doc.add_table(rows=len(rows), cols=len(rows[0]))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for r_index, row in enumerate(rows):
        for c_index, value in enumerate(row):
            cell = t.cell(r_index, c_index)
            cell.text = ""
            p = cell.paragraphs[0]
            p.paragraph_format.space_before = Pt(1)
            p.paragraph_format.space_after = Pt(1)
            p.paragraph_format.line_spacing = 1.0
            _run_font(p.add_run(str(value)), "Times New Roman", size,
                      bold=header and r_index == 0)
            if widths:
                cell.width = Inches(widths[c_index])
    para("", after=2)
    return t


def note(text, label="Exam tip: "):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Inches(0.2)
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(8)
    p.paragraph_format.line_spacing = 1.1
    _run_font(p.add_run(label), "Times New Roman", 11, bold=True, color=ACCENT)
    _run_font(p.add_run(text), "Times New Roman", 11, italic=True)


# ------------------------------------------------------------------ cover
para("DATA STRUCTURES AND ALGORITHMS PRACTICAL (26MCC1L211)", size=12, bold=True,
     align="center", after=2)
para("Return Exam / Viva Preparation", size=22, bold=True, align="center", after=4,
     color=ACCENT)
para("Music Player and Management System", size=15, bold=True, align="center", after=2)
para("Java 20  •  JavaFX 20  •  MySQL 8  •  Maven", size=11, align="center", after=10)
para("Anex Varghese   |   26MCAD07   |   I MCA", size=11.5, bold=True, align="center", after=2)
para("Prepared 19 November 2026", size=10.5, italic=True, align="center", after=14)

h2("Quick facts to remember")
table([
    ("Item", "Value"),
    ("Project", "Music Player and Management System (desktop app)"),
    ("Language / UI", "Java 20 + JavaFX 20 (FXML not used, code-built UI)"),
    ("Database", "MySQL 8.0, database music_player_db, JDBC (Connector/J 9.7.0)"),
    ("Build / Test", "Maven 3.9, JUnit 5.11.4 (41 automated tests)"),
    ("Security", "BCrypt password hashing (jBCrypt 0.4), role based access"),
    ("Catalogue size", "50 songs, 3 users, 8 playlists, 14 likes"),
    ("Structures", "Doubly linked list, stack, queue, BST, graph, array"),
    ("Algorithms", "Linear search, binary search, merge sort, greedy, delimiter check"),
    ("Code size", "40 Java source files, 12 in the datastructures package"),
], widths=(1.6, 4.8), size=10.5)

# ------------------------------------------------------------------ Q1
h1("1. Title of the Project", page_break=True)
para("Music Player and Management System", size=13, bold=True, align="left", after=2)
para("A JavaFX desktop application with a MySQL backend that manages a music catalogue, playlists, "
     "liked songs, a play queue and listening history, and that demonstrates the data structures and "
     "algorithms covered in the course inside a real working product.")
para("Short answer for the examiner: “My project is a desktop music player and management system "
     "built with JavaFX and MySQL. Users can browse a catalogue of songs, create and share playlists, "
     "like songs, queue songs to play next and review their listening history, while an administrator "
     "can manage the catalogue and user accounts. Every core feature is backed by a data structure or "
     "algorithm written from scratch — a doubly linked list for playlists, a stack for recently played "
     "songs, a queue for play next, a binary search tree for indexed lookup, a graph for related songs, "
     "an array with linear search, binary search and merge sort, a greedy algorithm for time limited "
     "playlists and a stack based delimiter validator.”")

# ------------------------------------------------------------------ Q2
h1("2. Introduction to the Project")
para("The aim of the project is two-fold. First, to build a complete desktop application that lets a "
     "user manage a music collection: search the catalogue, organise songs into playlists, mark liked "
     "songs, queue songs, and keep a history of what was played. Second, to show how the data "
     "structures and algorithms in the syllabus solve real problems inside that application.")
para("Music collections are usually kept in spreadsheets or generic media players. A spreadsheet "
     "cannot search quickly, cannot link songs to playlists, cannot record history and cannot safely "
     "serve several users. Generic players work, but they hide their algorithms, so a student cannot "
     "see how a playlist is linked, how a search runs or how a sort reorders a catalogue. This project "
     "provides a single shared catalogue with per-user data and an Algorithm Lab that runs the real "
     "implementations and explains each one.")
h3("Objectives")
bullets([
    "Provide a clean, consistent interface for browsing and managing music.",
    "Register and authenticate users securely (BCrypt hashes, ADMIN and USER roles).",
    "Store playlists, liked songs and listening history per account in MySQL.",
    "Let an administrator manage the song catalogue and reset user passwords.",
    "Demonstrate linear structures: doubly linked list, stack and queue.",
    "Demonstrate non-linear structures: binary search tree and graph.",
    "Demonstrate searching and sorting: linear search, binary search and merge sort.",
    "Demonstrate a greedy algorithm and a stack based validation algorithm.",
    "Explain every algorithm in plain language inside the Algorithm Lab.",
])
h3("Scope and users")
bullets([
    ("Visitor — ", "can create an account (full name, username, Gmail address, password) and sign in."),
    ("Registered user — ", "browses the library, creates private playlists, views public playlists, "
     "likes songs, uses the Play Next queue, views Recently Played and the Algorithm Lab."),
    ("Administrator — ", "everything above plus the Admin Dashboard, Manage Songs and User Management."),
])
h3("Architecture in one line")
code([
    "JavaFX view  ->  MusicPlayerApplication (controller)  ->  data structures + DAO layer  ->  MySQL",
])
para("The model package holds Song, UserAccount, UserSession, PlaylistRecord and other records. The "
     "datastructures package holds the custom linked list, stack, queue, BST and graph. The services "
     "package holds SongLibrary, AuthenticationService and GreedyPlaylistBuilder. The database package "
     "holds DBConnection, DatabaseMigrator and the DAO classes. MusicPlayerApplication builds the "
     "screens and connects them to these layers.")

# ------------------------------------------------------------------ Q3
h1("3. Project Description — the Four Phases", page_break=True)
para("The project is presented in four phases. Phase 1 implements the linear structures, Phase 2 the "
     "hierarchical and graph structures, Phase 3 searching and sorting, and Phase 4 the remaining "
     "algorithms. Each phase ends with the same pattern: the structure is implemented from scratch, "
     "used by a screen, and exposed in the Algorithm Lab.")

# ---- Phase 1
h2("Phase 1 — Linear Data Structures")
para("Linear structures store elements one after another, so each element is reached by following a "
     "link or an index from the previous one. They map naturally onto music: a playlist is an ordered "
     "sequence of songs, a history is a sequence of recent events and a queue is a line of songs "
     "waiting to play.")

h3("1.1 Doubly Linked List — the playlist")
para("Each PlaylistNode stores a Song, a reference to the previous node and a reference to the next "
     "node. The list keeps three references: head, tail and current (the song selected for playback "
     "navigation).")
code([
    "HEAD <-> [Believer] <-> [Thunder] <-> [Demons] <-> [Radioactive] <-> NULL",
    "                          ^",
    "                        current",
    "",
    "class PlaylistNode { Song song; PlaylistNode previous; PlaylistNode next; }",
])
bullets([
    ("addSong(Song) — ", "append at the tail. Empty list: node becomes head, tail and current. "
     "Otherwise tail.next = new node; new node.previous = tail; tail = new node.  O(1)."),
    ("playNextSong() / playPreviousSong() — ", "move the current pointer one node forward or back.  O(1)."),
    ("remove(songId) — ", "find the node, then re-link previous and next; handle head and tail cases.  O(n)."),
    ("displayPlaylist() — ", "traverse head to tail printing position and song.  O(n)."),
])
para("Why doubly linked and not singly linked: the player has both “next” and “previous” controls, and "
     "a backwards move must not restart from the head. Why not an array: the playlist grows and shrinks "
     "at run time, so there is no shifting of elements when a song is added or removed.")

h3("1.2 Stack — Recently Played")
para("Every time a song is played, a StackNode is pushed on top. LIFO order therefore shows the newest "
     "song first, which is exactly the order of the Recently Played page. Each play is also written to "
     "the recently_played table with a timestamp, so history survives a restart.")
code([
    "push(song):  node = new StackNode(song); node.next = top; top = node;     // O(1)",
    "pop():       Song s = top.song; top = top.next; return s;                 // O(1)",
    "peek():      return top == null ? null : top.song;                        // O(1)",
])

h3("1.3 Queue — Play Next")
para("The queue keeps a front and a rear pointer. Songs enter at the rear and leave from the front, so "
     "the first song queued is the first song played (FIFO). Because both ends are known, enqueue and "
     "dequeue are constant time.")
code([
    "front -> [Thunder] -> [Starboy] -> [Counting Stars] <- rear",
    "",
    "enqueue(song):  if rear == null { front = rear = node } else { rear.next = node; rear = node }",
    "dequeue():      if front == null return null; song = front.song; front = front.next;",
    "                if front == null rear = null;",
])

h3("1.4 Liked Songs List")
para("LikedSongsList is a third linked structure with add, remove, contains and display operations. "
     "Liking a song adds it to the list and inserts a row in liked_songs; unliking removes it from both. "
     "The in-memory list keeps the interface consistent with the database without re-reading the table "
     "for every check.")

# ---- Phase 2
h2("Phase 2 — Hierarchical and Graph Data Structures")
para("Non-linear structures organise data by relationship instead of position. A tree groups values by "
     "order and level; a graph groups values by connections.")

h3("2.1 Binary Search Tree — SongBST")
para("A binary search tree is a binary tree where every song ID in the left subtree is smaller than the "
     "node and every ID in the right subtree is larger. Each TreeNode stores a Song plus left and right "
     "references. Duplicate IDs are ignored. The tree is built when the library loads.")
code([
    "              103",
    "            /     \\",
    "         101       105",
    "                  /",
    "               104",
    "",
    "insert(node, song): if node == null -> new TreeNode(song)",
    "                    if id < node.id -> left  = insert(node.left, song)",
    "                    if id > node.id -> right = insert(node.right, song)",
    "",
    "search(node, id):   if node == null -> null",
    "                    if id == node.id -> node.song",
    "                    else go left or right",
])
bullets([
    ("In-order (left, node, right) — ", "visits songs in ascending song ID; used as the default tree view."),
    ("Pre-order (node, left, right) — ", "parent before children; useful for copying or drawing the tree."),
    ("Post-order (left, right, node) — ", "children before parent; the safe order for deleting nodes."),
])
para("Insert and search take O(h) where h is the height: about O(log n) for a balanced tree and O(n) "
     "for a degenerate chain. Each traversal visits every node once, so it is O(n) time and O(h) stack "
     "space. The tree is not self-balancing — a known limitation, and a good answer to “what would you "
     "improve?”.")

h3("2.2 Graph — SongGraph")
para("A graph is a set of vertices connected by edges. Here a vertex is a song and an undirected edge "
     "links two songs that share the same artist or the same album. The graph is stored as an adjacency "
     "list: song ID -> set of neighbouring song IDs.")
code([
    "101 (Believer) --- 102 (Thunder)      both Imagine Dragons / Evolve",
    "  |                  |",
    "103 (Demons) ------ 104 (Radioactive) both Imagine Dragons",
    "",
    "adjacency: 101 -> {102, 103, 104}   103 -> {101, 102, 104}",
])
para("Building the graph compares every pair of songs once, so it is O(V²) in the worst case; the "
     "traversals afterwards are O(V + E).")
bullets([
    ("BFS — ", "queue based. Mark the start song visited, enqueue it, then repeatedly remove the front "
     "song, add it to the result and enqueue its unvisited neighbours. Visits level by level (direct "
     "neighbours, then their neighbours)."),
    ("DFS — ", "stack based. Push the start song; pop a song, mark it visited and push its unvisited "
     "neighbours in reverse order so adjacency order is preserved. Follows one path as far as possible "
     "before backing up."),
])

# ---- Phase 3
h2("Phase 3 — Searching and Sorting")
para("SongLibrary stores the catalogue in a fixed-size Song array with a count of used positions and two "
     "flags that record whether the array is currently sorted by title or by artist. Both search methods "
     "return a SearchResult object holding the song, the number of comparisons and whether a sort was "
     "performed — this is what makes the comparison visible in the Algorithm Lab.")

h3("3.1 Linear Search")
para("Compares the target with each title from the beginning until a match is found or the array ends. "
     "It works on unsorted data. Best case 1 comparison, average n/2, worst case n — O(n) time, O(1) space.")
code([
    "for (int i = 0; i < count; i++)",
    "    if (songs[i].getSongName().equalsIgnoreCase(target))",
    "        return new SearchResult(songs[i], i + 1, false);",
    "return new SearchResult(null, count, false);",
])

h3("3.2 Binary Search")
para("Compares the target with the middle title and discards half of the remaining range each step. It "
     "requires sorted data, so if the sortedBySongName flag is false the method first runs merge sort by "
     "title and reports that a sort was performed. O(log n) time, O(1) space.")
code([
    "while (left <= right) {",
    "    int mid = left + (right - left) / 2;",
    "    int cmp = songs[mid].getSongName().compareToIgnoreCase(target);",
    "    if (cmp == 0) return found;",
    "    if (cmp < 0) left = mid + 1; else right = mid - 1;",
    "}",
])
para("Example: in a sorted list of 1,000 songs, binary search needs about 10 comparisons; linear search "
     "could need 1,000. Binary search on unsorted data can return a false negative, which is why the "
     "precondition is enforced in code.")

h3("3.3 Merge Sort")
para("Merge sort is divide and conquer: split the array into two halves, sort each half recursively, then "
     "merge the two sorted halves. It is implemented for song title and for artist name. O(n log n) time "
     "in all cases and O(n) extra space; equal keys keep their original relative order, so it is stable.")
code([
    "mergeSort(low, high): if low >= high return;",
    "                      mid = (low + high) / 2;",
    "                      mergeSort(low, mid); mergeSort(mid + 1, high);",
    "                      merge(low, mid, high);",
])
para("Merge sort was chosen over quick sort because its worst case is guaranteed O(n log n) and because "
     "it is stable, which keeps equal artist names in their previous order.")

# ---- Phase 4
h2("Phase 4 — Basic Algorithms")
h3("4.1 Greedy Algorithm — time limited playlist")
para("Given a time limit in seconds, the builder sorts the songs by duration (shortest first) and adds a "
     "song only if it still fits in the remaining time. The result is a PlaylistPlan holding the selected "
     "songs, the total duration and the requested limit.")
code([
    "sort songs by duration ascending        // O(n log n)",
    "total = 0; selected = []",
    "for (song : sortedSongs) {",
    "    if (total + duration(song) > limit) break;",
    "    selected.add(song); total += duration(song);",
    "}",
])
para("The greedy choice is safe here because every song has equal value: if the goal is the largest "
     "number of songs inside the limit, choosing the shortest song first can never leave less room than "
     "choosing a longer one (exchange argument). The limitation is that it maximises the count, not the "
     "total listening time, and it ignores the user's taste.")

h3("4.2 Balanced Delimiter Validation — ExpressionValidator")
para("A linked stack checks round, square and curly brackets. An opening bracket is pushed; a closing "
     "bracket must match the bracket on top, which is then popped. At the end the stack must be empty. "
     "O(n) time, O(n) worst-case space. This is the classic case where the most recent opening bracket "
     "must close first.")
code([
    "for (each character c) {",
    "    if (isOpening(c)) top = new DelimiterNode(c, top);",
    "    else if (isClosing(c)) {",
    "        if (top == null || !matches(top.value, c)) return false;",
    "        top = top.next;",
    "    }",
    "}",
    "return top == null;",
])

# ------------------------------------------------------------------ Q4
h1("4. Software Configuration", page_break=True)
h2("4.1 Hardware and operating system")
table([
    ("Component", "Minimum", "Used for the demo"),
    ("Processor", "Dual core 2 GHz", "Intel / AMD 64-bit laptop"),
    ("RAM", "4 GB", "8 GB"),
    ("Disk", "500 MB free", "Maven repository plus project"),
    ("Display", "1280 x 720", "1920 x 1080"),
    ("Operating system", "Windows 10 / 11, Linux or macOS", "Windows 11"),
], widths=(1.5, 2.4, 2.5))
h2("4.2 Software stack")
table([
    ("Software", "Version", "Purpose"),
    ("JDK", "20 (compiled with --release 20)", "Language and runtime"),
    ("JavaFX", "20.0.2 (controls, graphics)", "Desktop user interface"),
    ("MySQL Server", "8.0", "Persistent storage"),
    ("MySQL Connector/J", "9.7.0", "JDBC driver"),
    ("jBCrypt", "0.4", "Password hashing"),
    ("JUnit Jupiter", "5.11.4", "Automated tests"),
    ("Apache Maven", "3.9.x", "Build and dependency management"),
    ("Editor", "Visual Studio Code", "Development"),
    ("Tool", "MySQL Workbench", "Inspecting tables and data"),
], widths=(1.9, 2.3, 2.2), size=10.5)
h2("4.3 Database configuration")
para("Database name music_player_db with a dedicated user (music_app). The connection string, user and "
     "password are read from a .env file through EnvironmentConfig — they are never hard-coded in the "
     "source.")
code([
    "MUSIC_DB_URL=jdbc:mysql://localhost:3306/music_player_db",
    "MUSIC_DB_USER=music_app",
    "MUSIC_DB_PASSWORD=********",
])
table([
    ("Table", "Key columns", "Purpose"),
    ("users", "user_id, username, email, full_name, password_hash, role, password_change_required",
     "Accounts and roles"),
    ("songs", "song_id, song_name, artist_name, album, duration", "Catalogue"),
    ("playlists", "playlist_id, user_id, playlist_name, visibility", "Private / public playlists"),
    ("playlist_songs", "playlist_id, song_id", "Many-to-many link"),
    ("liked_songs", "user_id, song_id", "Liked songs"),
    ("recently_played", "user_id, song_id, played_at", "Listening history"),
], widths=(1.35, 3.0, 2.05), size=9.5)
para("DatabaseMigrator runs on start-up, creates missing tables and columns and records applied "
     "migrations in app_schema_migrations, so the schema upgrades itself without manual SQL. Foreign "
     "keys use ON DELETE CASCADE: deleting a user or a song removes the related playlist rows, likes and "
     "history rows automatically.")
h2("4.4 Build and run commands")
code([
    "mvn clean compile        # compile",
    "mvn javafx:run           # start the application",
    "mvn test                 # run the 41 automated tests",
])
note("If asked “where is the main class?”, say com.musicplayer.MusicPlayerApplication (the JavaFX "
     "application class). Main.java is only a console harness used to demonstrate the structures.")

# ------------------------------------------------------------------ Q5
h1("5. Algorithm Design and Process Flow")
h2("5.1 Overall data flow")
code([
    "  User action (JavaFX control)",
    "            |",
    "            v",
    "  MusicPlayerApplication  -- validates input -->  status message / dialog",
    "       |                \\",
    "       v                 v",
    "  In-memory structure    DAO (prepared statement)",
    "  (list/stack/queue/      |",
    "   BST/graph/array)       v",
    "       |              MySQL table",
    "       v                 |",
    "  Table / counters <-----+ (next login rebuilds the structures)",
])
h2("5.2 Login and registration flow")
code([
    "START -> Login screen",
    "  |",
    "  +-- Create Account --> validate name, username, Gmail address, password",
    "  |                        | invalid -> show message, stay",
    "  |                        v",
    "  |                     BCrypt hash -> INSERT users -> back to Login",
    "  |",
    "  +-- Log in --> find user by username OR email",
    "                  | not found / wrong password -> error message",
    "                  v",
    "               password_change_required ? yes -> force new password",
    "                  |",
    "                  v",
    "               openPlayer(session) -> loadSongs() -> Home",
])
h2("5.3 Play a song (stack + history + queue)")
code([
    "select song (table row or player bar)",
    "   -> set currentSong, update artwork / title / duration",
    "   -> recentlyPlayedStack.push(song)",
    "   -> INSERT recently_played(user_id, song_id, played_at)",
    "   -> refresh Recently Played table and Up Next preview",
])
h2("5.4 Create playlist and add a song")
code([
    "New Playlist -> validate name -> INSERT playlists(user_id, name, PRIVATE)",
    "   -> savedPlaylists.add -> select it",
    "   -> DoublyLinkedPlaylist rebuilt from playlist_songs",
    "",
    "Add to playlist -> choose playlist -> INSERT playlist_songs(pid, sid)",
    "   -> duplicate? primary key (playlist_id, song_id) rejects it",
    "   -> report 'already added'",
])
h2("5.5 Linear search vs binary search (decision flow)")
code([
    "search request",
    "   |",
    "   +-- linear: scan index 0..count-1, compare titles, stop on match      O(n)",
    "   |",
    "   +-- binary: is the array sorted by title?",
    "          no  -> merge sort by title (O(n log n)), set flag",
    "          yes -> compare with middle, halve the range                   O(log n)",
])
h2("5.6 Structures drawn for the examiner")
code([
    "Doubly linked list      HEAD <-> [song] <-> [song] <-> [song] <-> NULL",
    "",
    "Stack (LIFO)            top -> [newest] -> [ ] -> [ ] -> null",
    "",
    "Queue (FIFO)            front -> [first] -> [ ] -> [last] <- rear",
    "",
    "BST by song id                  50",
    "                              /    \\",
    "                            30      70",
    "                           /  \\    /  \\",
    "                         20   40  60   80",
    "",
    "Graph (adjacency list)  101 -> {102, 103}      103 -> {101, 102}",
])
h2("5.7 Complexity summary")
table([
    ("Operation", "Structure / algorithm", "Time", "Space"),
    ("Add song to playlist", "Doubly linked list (tail)", "O(1)", "O(1)"),
    ("Next / previous song", "Doubly linked list (current)", "O(1)", "O(1)"),
    ("Remove song from playlist", "Doubly linked list (search + unlink)", "O(n)", "O(1)"),
    ("Push / pop played song", "Linked stack", "O(1)", "O(1)"),
    ("Enqueue / dequeue", "Linked queue", "O(1)", "O(1)"),
    ("BST insert / search", "Binary search tree", "O(h) ~ O(log n)", "O(1)"),
    ("BST in/pre/post-order", "Tree traversal", "O(n)", "O(h)"),
    ("Build song graph", "Pairwise artist / album compare", "O(V²)", "O(V + E)"),
    ("BFS / DFS", "Graph traversal", "O(V + E)", "O(V)"),
    ("Linear search", "Array scan", "O(n)", "O(1)"),
    ("Binary search", "Array halving (sorted)", "O(log n)", "O(1)"),
    ("Merge sort", "Divide and conquer", "O(n log n)", "O(n)"),
    ("Greedy playlist", "Sort by duration + scan", "O(n log n)", "O(n)"),
    ("Delimiter check", "Linked stack", "O(n)", "O(n)"),
], widths=(1.9, 2.3, 1.3, 0.9), size=9.5)

# ------------------------------------------------------------------ Q6
h1("6. Conclusion and Future Enhancements", page_break=True)
h2("6.1 Conclusion")
para("The project delivers a working desktop application that manages a music catalogue with accounts, "
     "playlists, likes, a play queue and history stored in MySQL, and it demonstrates every major data "
     "structure in the syllabus: a doubly linked list for playlists, a linked stack for recently played "
     "songs, a linked queue for play next, a binary search tree for indexed lookup and ordered traversal, "
     "a graph for related songs, and an array with linear search, binary search and merge sort. A greedy "
     "algorithm builds time limited playlists and a stack-based validator checks balanced delimiters.")
para("The main learning outcome is that the choice of structure drives the design: two-way movement "
     "required a doubly linked list, most-recent-first behaviour required a stack, first-in-first-out "
     "required a queue, ordered lookup required a BST, and relationships required a graph. Separating the "
     "structures, the services, the DAO layer and the interface also showed how a layered design keeps "
     "each part testable and easy to change.")
h2("6.2 Limitations to admit honestly")
bullets([
    "Audio playback is not implemented — the player bar, play button and progress bar demonstrate "
    "selection and the data structures only; the login screen states this.",
    "The binary search tree is not self-balancing, so a catalogue inserted in sorted order would become "
    "a chain and slow searches down to O(n).",
    "The graph connects songs only by exact artist or album matches; there is no fuzzy matching or "
    "weighted similarity.",
    "Artwork is loaded from the resources folder; users cannot upload images or audio files.",
    "The database is local to one machine; there is no server, synchronisation or multi-device support.",
])
h2("6.3 Future enhancements")
bullets([
    ("Audio playback — ", "add JavaFX MediaPlayer with a real progress slider and volume binding."),
    ("Balanced tree — ", "replace the BST with an AVL or red-black tree, or index with a B-tree."),
    ("Smarter matching — ", "fuzzy artist matching and weighted graph edges for recommendations."),
    ("Recommendations — ", "combine the graph with listening history to suggest related songs."),
    ("Uploads — ", "allow users to upload artwork and audio files with validation."),
    ("Sharing and social — ", "follow other users, share playlists and add collaborative playlists."),
    ("Reports and export — ", "export playlists and history to CSV or PDF."),
    ("Security — ", "multi-factor authentication, session timeouts and audit logging."),
    ("Cloud deployment — ", "move MySQL to a managed server and add a REST API for a web client."),
])

# ------------------------------------------------------------------ viva
h1("7. Likely Viva Questions with Answers", page_break=True)
qa = [
    ("Why did you choose this project?",
     "It touches every structure in the syllabus naturally — a playlist is a list, history is a stack, "
     "play next is a queue, the catalogue needs ordered lookup (BST) and relationships (graph) — so the "
     "theory is visible in a real product."),
    ("Difference between a singly and a doubly linked list?",
     "A singly linked node has only a next reference, so traversal is one-way and removing a node needs "
     "its predecessor. A doubly linked node also has previous, so next and previous navigation are both "
     "O(1) once the node is known; the cost is one extra reference per node."),
    ("Why not use an ArrayList for the playlist?",
     "Insertion or removal in the middle of an array shifts elements (O(n)) and capacity must be "
     "managed. A linked list adds and removes by re-linking nodes, with no shifting."),
    ("Stack vs queue — where did you use each?",
     "Stack for Recently Played (LIFO: newest first). Queue for Play Next (FIFO: first queued plays "
     "first)."),
    ("Why a BST instead of a HashMap?",
     "A hash map gives O(1) lookup but no ordering. The BST gives ordered traversal by song ID "
     "(in-order) and range-style logic, which the Algorithm Lab demonstrates. A balanced tree would "
     "give O(log n) lookup as well."),
    ("What is the worst case of your BST and why?",
     "O(n). If IDs are inserted in sorted order every node has only a right child, so the tree becomes "
     "a chain. A balanced tree keeps height O(log n)."),
    ("Which traversal gives sorted output and why?",
     "In-order (left, node, right) — in a BST the left subtree is smaller and the right subtree is "
     "larger, so visiting left first produces ascending order."),
    ("Why merge sort and not bubble or quick sort?",
     "Bubble sort is O(n²). Quick sort is O(n log n) on average but O(n²) in the worst case and is not "
     "stable. Merge sort guarantees O(n log n) and is stable, at the cost of O(n) extra space."),
    ("Why does binary search need sorted data?",
     "It decides which half to discard by comparing with the middle element. If the data is not "
     "ordered, the target may be in the discarded half, so the search can return a false negative."),
    ("Difference between BFS and DFS?",
     "BFS uses a queue and explores level by level — good for the closest related songs. DFS uses a "
     "stack and follows one path to the end before backtracking — good for exploring a whole connected "
     "group. Both are O(V + E)."),
    ("Why an adjacency list and not a matrix?",
     "The song graph is sparse: most pairs of songs do not share an artist. A matrix always costs O(V²) "
     "memory; the adjacency list stores only existing edges, O(V + E)."),
    ("How is the greedy algorithm proved correct?",
     "Exchange argument: all songs have the same value, so replacing any chosen longer song with an "
     "unchosen shorter one cannot reduce how many songs fit in the limit."),
    ("Where is a stack used in delimiter validation?",
     "The most recent opening bracket must be the first one closed, which is LIFO. Push opening "
     "brackets, pop on a matching closing bracket, and require an empty stack at the end."),
    ("How are passwords stored?",
     "Never in plain text. BCrypt (jBCrypt) produces a salted hash with a work factor; the hash is "
     "stored in users.password_hash and verified with BCrypt.checkpw at sign-in."),
    ("How do you prevent SQL injection?",
     "Every query uses PreparedStatement with bound parameters, so input is treated as data and never "
     "concatenated into SQL."),
    ("What is JDBC and what does your DAO layer do?",
     "JDBC is the Java API for relational databases. DBConnection supplies connections and each DAO "
     "(SongDAO, PlaylistDAO, LikedSongsDAO, RecentlyPlayedDAO, AdminDAO) maps rows to model objects with "
     "prepared statements."),
    ("What happens when a song is deleted?",
     "The song row is deleted; foreign keys with ON DELETE CASCADE remove its playlist_songs, "
     "liked_songs and recently_played rows. The in-memory library, BST and graph are rebuilt so nothing "
     "stale is displayed."),
    ("How is the queue different from the playlist?",
     "The playlist is a persistent, ordered collection stored in playlist_songs; the queue is a "
     "temporary session list of songs to play next, rebuilt from the session and not stored as a "
     "playlist."),
    ("What is the Algorithm Lab and why did you build it?",
     "A screen that runs the real implementations (12 operations from BST traversals to delimiter "
     "validation), shows the result in the song table and explains the algorithm in plain English. It "
     "makes the theory visible during the demo."),
    ("Which structures hold data in memory and which in the database?",
     "MySQL holds the source of truth (users, songs, playlists, likes, history). The in-memory "
     "structures are built from those rows on login and around every change, and provide the operations "
     "the interface needs."),
    ("How did you test the project?",
     "JUnit 5 tests for the data structures and services (41 tests) plus manual scenario testing of "
     "registration, login, playlists, likes, queue, admin actions and the Algorithm Lab."),
    ("What would you improve if you had more time?",
     "Audio playback with MediaPlayer, a balanced tree, fuzzy graph matching, recommendations from "
     "history, file uploads and a client-server architecture."),
]
for index, (question, answer) in enumerate(qa, start=1):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(5)
    p.paragraph_format.space_after = Pt(1)
    _run_font(p.add_run("Q%d. %s" % (index, question)), "Times New Roman", 11.5, bold=True)
    para(answer, size=11.5, after=3, indent=0.0)

# ------------------------------------------------------------------ demo
h1("8. Five Minute Demo Script", page_break=True)
bullets([
    ("0:00 — ", "Open the project in VS Code and show the package layout: model, datastructures, "
     "services, database. “The structures are independent of JavaFX and MySQL.”"),
    ("0:30 — ", "Run mvn javafx:run. On the login screen mention the @gmail.com rule, BCrypt hashing and "
     "the note that audio playback is not implemented."),
    ("1:00 — ", "Log in as the user. Show the Home page, then Music Library: search the catalogue live."),
    ("1:30 — ", "Create a playlist, add two songs, open it and use next / previous to show the doubly "
     "linked list moving its current pointer."),
    ("2:00 — ", "Like a song (Liked Songs), add two songs to Play Next (queue), then play a song so it "
     "appears at the top of Recently Played (stack)."),
    ("2:30 — ", "Open the Algorithm Lab. Run BST Inorder (sorted by ID), BST Search, Graph BFS, Linear "
     "and Binary search side by side to compare comparison counts, Merge Sort by Artist, the Greedy plan "
     "and the delimiter checker."),
    ("4:00 — ", "Log out, sign in as admin. Show the dashboard counts, add a song in Manage Songs, and "
     "show User Management (passwords are never displayed)."),
    ("4:30 — ", "Close with the design decisions: which structure was chosen for which feature and why, "
     "then the limitations and future work."),
])
note("Practise this once with a stopwatch. Examiners usually interrupt with “why?” after each step, so "
     "know the reason behind each structure.")

h2("Last minute checklist")
bullets([
    "Complexities: add to DLL O(1), search in list O(n), BST O(h), BFS/DFS O(V+E), linear O(n), "
    "binary O(log n), merge O(n log n), greedy O(n log n), delimiter O(n).",
    "Know one diagram by heart for each structure (list, stack, queue, BST, graph).",
    "Be able to write insert and search for the BST on paper, plus push/pop and enqueue/dequeue.",
    "Be ready to explain why a structure was chosen, not only what it does.",
    "Mention the database tables and that DAOs use prepared statements.",
    "Admit the limitations confidently — audio playback, unbalanced BST, exact-match graph.",
])

# ------------------------------------------------------------------ footer
footer_para = section.footer.paragraphs[0]
footer_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
footer_para.paragraph_format.space_before = Pt(0)
footer_para.paragraph_format.space_after = Pt(0)
footer_para.paragraph_format.line_spacing = 1.0
_run_font(footer_para.add_run("Viva Preparation  |  Anex Varghese (26MCAD07)  |  Page "),
          "Times New Roman", 9.5, italic=True)

_field_begin = OxmlElement("w:r")
_begin_char = OxmlElement("w:fldChar")
_begin_char.set(qn("w:fldCharType"), "begin")
_field_begin.append(_begin_char)
footer_para._p.append(_field_begin)

_instr_run = OxmlElement("w:r")
_instr_text = OxmlElement("w:instrText")
_instr_text.set(qn("xml:space"), "preserve")
_instr_text.text = " PAGE "
_instr_run.append(_instr_text)
footer_para._p.append(_instr_run)

_field_end = OxmlElement("w:r")
_end_char = OxmlElement("w:fldChar")
_end_char.set(qn("w:fldCharType"), "end")
_field_end.append(_end_char)
footer_para._p.append(_field_end)

doc.core_properties.title = "Viva Preparation - Music Player and Management System"
doc.core_properties.author = "Anex Varghese (26MCAD07)"

doc.save(OUT)
print("saved", OUT)
