import os
import shutil
from docx import Document
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

TEMPLATE = r"C:\Users\anex varghese\AppData\Local\Temp\dsdocx_rebuilt.docx"
BASE = r"D:\My Projects\2026 projects\Music Player and Mangement System (DS)\MusicPlayerDS\report"
OUT = os.path.join(BASE, "Music_Player_Management_System_Report.docx")
SHOTS = os.path.join(BASE, "screenshots")
LOGO = os.path.join(BASE, "assets", "kj_logo.png")
FONT = "Times New Roman"

doc = Document(TEMPLATE)

# Keep the original page setup (A4, 1 inch margins, page border) from the first section.
first_sect = doc.paragraphs[46]._p.find(qn("w:pPr")).find(qn("w:sectPr"))
body = doc.element.body
for child in list(body):
    if child.tag != qn("w:sectPr"):
        body.remove(child)

last_sect = body.find(qn("w:sectPr"))
if last_sect is not None:
    body.remove(last_sect)

new_sect = OxmlElement("w:sectPr")
import copy
for child in first_sect:
    new_sect.append(copy.deepcopy(child))
body.append(new_sect)


def style_run(run, size=12, bold=False, italic=False, font=FONT, color=None):
    run.font.name = font
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    if color:
        run.font.color.rgb = RGBColor.from_string(color)
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.insert(0, rfonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rfonts.set(qn(attr), font)


def para(text="", indent=0.3, align="justify", size=12, bold=False, italic=False,
         before=0, after=0, line=1.5, page_break=False, style=None, font=FONT):
    p = doc.add_paragraph()
    if style:
        p.style = doc.styles[style]
    pf = p.paragraph_format
    if page_break:
        pf.page_break_before = True
    if align == "center":
        pf.alignment = WD_ALIGN_PARAGRAPH.CENTER
    elif align == "left":
        pf.alignment = WD_ALIGN_PARAGRAPH.LEFT
    else:
        pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    pf.first_line_indent = Pt(indent * 72) if indent else None
    pf.space_before = Pt(before)
    pf.space_after = Pt(after)
    pf.line_spacing = line
    if text:
        run = p.add_run(text)
        style_run(run, size=size, bold=bold, italic=italic, font=font)
    return p


def plain(text, size=12, before=6, after=6, align="left"):
    return para(text, indent=0, align=align, size=size, before=before, after=after)


def chapter(number, title):
    para("CHAPTER %d" % number, indent=0, align="center", size=14, bold=True,
         page_break=True)
    p = para(title, indent=0, align="center", size=14, bold=True, after=6)


def h2(text):
    para(text, indent=0, align="left", size=14, bold=True, before=10, after=2)


def h3(text):
    para(text, indent=0, align="left", size=12, bold=True, before=8, after=2)


def bullets(items):
    for item in items:
        p = doc.add_paragraph()
        p.style = doc.styles["List Paragraph"]
        pf = p.paragraph_format
        pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pf.left_indent = Inches(0.5)
        pf.first_line_indent = Inches(-0.25)
        pf.space_before = Pt(0)
        pf.space_after = Pt(0)
        pf.line_spacing = 1.5
        ppr = p._p.get_or_add_pPr()
        numpr = OxmlElement("w:numPr")
        ilvl = OxmlElement("w:ilvl")
        ilvl.set(qn("w:val"), "0")
        numid = OxmlElement("w:numId")
        numid.set(qn("w:val"), "7")
        numpr.append(ilvl)
        numpr.append(numid)
        ppr.append(numpr)
        run = p.add_run(item)
        style_run(run)


def code(lines, size=12):
    for line in lines:
        para(line if line else " ", indent=0, align="left", size=size,
             line=1.5, before=0, after=0, font=FONT)


def screenshot(filename, caption):
    path = os.path.join(SHOTS, filename)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run()
    run.add_picture(path, width=Inches(6.27))
    if caption:
        para(caption, indent=0.5, align="justify", size=12, bold=True, after=6)


def page_break():
    doc.add_page_break()


def toc_entry(text):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.alignment = WD_ALIGN_PARAGRAPH.LEFT
    pf.space_before = Pt(2)
    pf.space_after = Pt(0)
    pf.line_spacing = 1.5
    pf.left_indent = Inches(0.25)
    run = p.add_run(text)
    style_run(run, size=12)


# ------------------------------------------------------------------ TITLE PAGE
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_after = Pt(0)
p.add_run().add_picture(LOGO, width=Inches(4.9))

centered = lambda text, size=14, bold=True: para(
    text, indent=0, align="center", size=size, bold=bold, line=1.0, after=0)

centered("KRISTU JAYANTI INSTITUTE of TECHNOLOGY", 16)
centered("(KJIT)", 16)
centered("MASTER of COMPUTER APPLICATIONS", 16)
centered("PROJECT-BASED PRACTICAL REPORT", 16)
centered("ON", 16)
centered("MUSIC PLAYER AND MANAGEMENT SYSTEM", 16)
para("", indent=0, align="center", line=1.0)
para("Submitted in partial fulfilment of the requirements", indent=0, align="center", size=14, line=1.0)
para("Data Structure and Algorithms Practical (26MCC1L211)", indent=0, align="center",
     size=14, bold=True, line=1.0)
para("for I Semester during the academic year 2026-27", indent=0, align="center", size=14, line=1.0)
para("", indent=0, align="center", line=1.0)
para("Submitted by", indent=0, align="center", size=13, line=1.0)
para("Name: ______________________________          Roll No: ______________", indent=0,
     align="center", size=13, bold=True, line=1.4)
para("", indent=0, align="center", line=1.0)
para("Under the guidance of", indent=0, align="center", size=13, line=1.0)
para("Dr. Angeline Prasanna G", indent=0, align="center", size=13, bold=True, line=1.0)
para("", indent=0, align="center", line=1.0)
para("", indent=0, align="center", line=1.0)
centered("Kristu Jayanti (Deemed to be University)")
centered("Airport Road Campus, Chagalatti, Bengaluru - 562149.")
centered("November 2026")

# ------------------------------------------------------------------ CERTIFICATE
p = doc.add_paragraph()
p.paragraph_format.page_break_before = True
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_after = Pt(8)
p.add_run().add_picture(LOGO, width=Inches(5.0))

centered("KRISTU JAYANTI INSTITUTE OF TECHNOLOGY", 14)
centered("Master of Computer Applications", 16)
para("", indent=0, line=1.0)
para("This is to certify that ______________________________ bearing roll number "
     "______________ has satisfactorily completed the practical programs for the course "
     "Data Structures And Algorithms Practical, 26MCC1L211 during the academic year 2026 - 2027.",
     indent=0, align="justify", size=14, after=16)
para("", indent=0, line=1.0)
para("Date:                                        Signature of the Course Teacher", indent=0,
     size=14, bold=True, after=14)
para("", indent=0, line=1.0)
para("                                             Head of the Department/Coordinator", indent=0,
     size=14, bold=True, after=14)
para("", indent=0, line=1.0)
para("Examiners (Name & Signature)", indent=0, size=14, bold=True, after=12)
para("", indent=0, line=1.0)
para("1:                                        Centre: Kristu Jayanti Institute of Technology",
     indent=0, size=14, bold=True, after=12)
para("2: ______________________________________________", indent=0, size=14, bold=True)

# ------------------------------------------------------------------ TABLE OF CONTENTS
para("Table of Contents", indent=0, align="center", size=14, bold=True, page_break=True, after=12)
for entry in [
    "Chapter 1  Introduction",
    "     1.1  Objectives of the Project",
    "     1.2  Project Description",
    "     1.3  Software Specification",
    "     1.4  Feasibility Study",
    "     1.5  User Scenarios",
    "     1.6  Workflow of the Project",
    "Chapter 2  Phase 1 - Linear Data Structures Implementation",
    "Chapter 3  Phase 2 - Hierarchical and Graph Data Structures",
    "Chapter 4  Phase 3 - Searching and Sorting Operations",
    "Chapter 5  Phase 4 - Basic Algorithms",
    "Chapter 6  Conclusion",
    "Chapter 7  References",
    "Chapter 8  Appendix",
    "     a. Sample Screenshots",
    "     b. Sample Coding",
]:
    toc_entry(entry)

# ------------------------------------------------------------------ CHAPTER 1
chapter(1, "INTRODUCTION")

h2("1.1 Objectives of the Project")
para("The main aim of the Music Player and Management System is to develop a complete desktop "
     "application that allows a user to browse a music catalogue, organise songs into playlists, "
     "save liked songs, follow a listening history and manage the catalogue through an "
     "administrator account. The application stores its data in a MySQL database so that "
     "playlists, likes and listening history are kept between sessions.")
para("The secondary aim of this project is to demonstrate how the Data Structures and Algorithms "
     "covered in the course can be used inside a real application. A doubly linked list is used "
     "for playlists, a stack records recently played songs, a queue manages the Play Next list, a "
     "binary search tree indexes songs by ID, a graph links songs that share an artist or album, "
     "and an array backs the music library. Linear search, binary search, merge sort, a greedy "
     "algorithm and a stack-based delimiter checker are demonstrated in the Algorithm Lab.")
para("The application is developed using Java 20 and JavaFX 20 for the desktop interface. MySQL 8 "
     "is used for persistent storage and JDBC is used to communicate with it. Passwords are hashed "
     "with BCrypt and the application supports two roles, ADMIN and USER.")

h2("1.2 Project Description")
para("A desktop Music Player and Management System has been developed. The application presents a "
     "dark, modern interface with a navigation sidebar, a song table, a now playing panel and a "
     "player bar. A global search box filters the catalogue by title, artist or album. Every screen "
     "reads its data from MySQL and writes changes back to the database.")
para("Users can register with a full name, username, Gmail address and password. The login screen "
     "accepts either a username or an email address. Passwords are never stored as plain text; a "
     "BCrypt hash is stored and verified at sign-in. A new or reset account is forced to choose a "
     "new password on first login.")
para("Registered users can browse the library, create private playlists, view shared public "
     "playlists, like and unlike songs, add songs to the Play Next queue and review their recently "
     "played history. Administrators additionally get an Admin Dashboard with live statistics, a "
     "Manage Songs screen to add, edit and delete songs, and a User Management screen to reset "
     "user passwords.")
para("The application is built in layers. The model package holds Song, UserAccount, UserSession, "
     "PlaylistRecord and the other records. The datastructures package holds the custom linked "
     "list, stack, queue, BST and graph implementations. The services package holds the song "
     "library, the authentication service and the greedy playlist builder. The database package "
     "holds the DAO classes and the schema migrator. The single MusicPlayerApplication class builds "
     "the JavaFX screens and connects them to these layers.")
para("The project is an academic prototype. Its purpose is to show how front-end design, object "
     "oriented programming, relational storage and classic data structures work together in one "
     "application. The Algorithm Lab makes this learning visible by running the real data "
     "structures and explaining in plain English what each algorithm does while the result is "
     "shown in the song table.")

h3("1.2.1 Existing System")
para("Music collections are commonly managed with paper lists, spreadsheets or generic media "
     "players. A spreadsheet can store song names, but it cannot search quickly, cannot link songs "
     "to playlists and cannot record history in a structured way. Generic media players are built "
     "for listening rather than for studying how the software works.")
para("Managing a collection manually is time consuming. As the number of songs grows, duplicate "
     "entries, inconsistent artist names and lost playlists become common. There is no clear record "
     "of which songs a user liked or played, and several users cannot share one catalogue safely.")
para("Existing tools also hide their internal algorithms. A student can use a media player but "
     "cannot see how a playlist is linked, how a search is performed or how a sorting algorithm "
     "reorders a catalogue. An organised application with an explicit Algorithm Lab is therefore "
     "needed to support both management and learning.")

h3("1.2.2 Proposed System")
para("The proposed system is a JavaFX desktop application backed by a MySQL database. It provides a "
     "single catalogue for all users, personal playlists, liked songs, a play queue, listening "
     "history and an administrator area. All data is stored in relational tables and accessed "
     "through prepared statements.")
para("The application uses custom data structures instead of relying only on library collections. "
     "A DoublyLinkedPlaylist stores the songs of the open playlist and supports previous and next "
     "navigation. A RecentlyPlayedStack keeps the latest played songs with LIFO behaviour. A "
     "PlayNextQueue follows FIFO order. A SongBST indexes the catalogue by song ID and provides "
     "in-order, pre-order and post-order traversal. A SongGraph connects songs that share an artist "
     "or album and supports breadth-first and depth-first traversal.")
para("Searching and sorting are implemented in the SongLibrary class. Linear search scans titles in "
     "array order, binary search works on sorted titles, and merge sort orders the array by title or "
     "artist. A greedy builder creates a time-limited playlist by selecting the shortest songs first, "
     "and an ExpressionValidator uses a linked stack to check balanced brackets.")
para("The main aims of the application are:")
bullets([
    "Provide a clean and consistent interface for browsing and managing music.",
    "Allow new users to register and existing users to sign in securely.",
    "Store playlists, likes and listening history per account in MySQL.",
    "Give administrators control over the song catalogue and user passwords.",
    "Demonstrate linear data structures: doubly linked list, stack and queue.",
    "Demonstrate non-linear data structures: binary search tree and graph.",
    "Demonstrate searching and sorting: linear search, binary search and merge sort.",
    "Demonstrate a greedy algorithm and a stack-based validation algorithm.",
    "Explain every algorithm in simple language inside the Algorithm Lab.",
    "Provide a foundation that can be extended with audio playback in the future.",
])

h2("1.3 Software Specification")
h3("Functional Requirements")
para("Functional requirements describe what the application must do. The application must allow a "
     "visitor to create an account and sign in, and it must reject invalid or duplicate accounts. It "
     "must show the song catalogue, allow searching, and let a signed-in user manage playlists, "
     "liked songs, the Play Next queue and listening history. An administrator must be able to view "
     "statistics, manage songs and reset passwords.")
para("The main functional requirements are:")
bullets([
    "Registration - create an account with a full name, username, Gmail address and password.",
    "Authentication - sign in with a username or email address and a BCrypt verified password.",
    "Password change - force a new password when an account is created or reset by an admin.",
    "Music Library - display every song with artwork, title, artist, album and duration.",
    "Search - filter the catalogue by title, artist or album as the user types.",
    "Playlists - create, rename, delete, open and fill private playlists.",
    "Public playlists - browse shared collections and copy their songs into a personal playlist.",
    "Liked Songs - like or unlike a song and view all liked songs for the account.",
    "Play Next - add songs to a FIFO queue, advance the queue and clear it.",
    "Recently Played - record each played song with a timestamp and display the history.",
    "Algorithm Lab - run BST traversals, BST search, graph BFS and DFS, linear and binary search, "
    "merge sort, the greedy playlist builder and delimiter validation.",
    "Admin Dashboard - show live counts of songs, users, playlists and likes.",
    "Manage Songs - add, edit and delete catalogue songs.",
    "User Management - list users and issue a temporary password.",
])

h3("Quality Requirements")
para("The application is expected to be easy to use, secure and reliable. The interface should give "
     "clear feedback for every action, invalid input should be rejected with a useful message, and "
     "all database access should use prepared statements. The source code should remain organised "
     "so that each layer can be understood and maintained separately.")
para("The main quality requirements are:")
bullets([
    "Usable - consistent dark theme, readable tables and clear status messages.",
    "Secure - BCrypt password hashing, role based access and no plain-text credentials.",
    "Reliable - validation, exception handling and safe database transactions.",
    "Maintainable - separate packages for model, services, data structures and database code.",
    "Compatible - Java 20 and JavaFX 20 on Windows, macOS or Linux with MySQL 8.",
    "Performant - indexed database lookups and efficient search and sort algorithms.",
    "Extensible - a layered structure that allows audio playback and reports to be added later.",
])

h2("1.4 Feasibility Study")
h3("Technical Feasibility")
para("The project is technically feasible because it uses widely available technologies. Java 20 "
     "and JavaFX 20 provide the desktop interface and the data structures are implemented in plain "
     "Java. MySQL 8 stores the data and the MySQL Connector/J driver provides JDBC access. BCrypt "
     "hashing is provided by the jBCrypt library. Maven downloads and builds these dependencies "
     "automatically.")
para("Any computer with a Java Development Kit and a running MySQL server can build and run the "
     "application. No web server, cloud service or paid tool is required.")

h3("Operational Feasibility")
para("The application is operationally feasible for academic use. A student can run it locally, "
     "create an account and explore every module. An administrator account demonstrates role based "
     "access and catalogue management. The interface is designed for a normal desktop screen and "
     "uses familiar navigation and table controls.")
para("Because the data is stored in MySQL, the same catalogue can be shared by several accounts on "
     "one machine. The database schema is created and upgraded automatically when the application "
     "starts.")

h3("Economic Feasibility")
para("The project is economically feasible because every tool used is free. Java, JavaFX, MySQL, "
     "Maven, Git and Visual Studio Code can all be used without a licence fee. The application runs "
     "on existing hardware and does not require hosting.")
para("For a wider deployment, costs would appear for a managed database, code signing and "
     "distribution. Those costs are outside the scope of this academic prototype.")

h2("1.5 User Scenarios")
h3("Administrator")
para("The administrator opens the application and signs in with an administrator account. After "
     "the first login the administrator may be asked to replace a temporary password. The sidebar "
     "then shows the Admin Dashboard, Manage Songs and User Management pages in addition to the "
     "normal music pages. The administrator can review statistics, add a new song, correct a title "
     "or artist, delete a song and issue a temporary password to a user.")
h3("Registered User")
para("A registered user signs in and lands on the Home page. The user can search the catalogue, "
     "open the Music Library, like songs, build private playlists, add songs to the Play Next queue "
     "and review listening history. The user can also open the Algorithm Lab to run the data "
     "structures and read a short explanation of each algorithm.")
h3("New User")
para("A new user chooses Create Account on the login screen, enters a full name, a unique username, "
     "a Gmail address and a password of at least eight characters. The form rejects an address that "
     "does not end with @gmail.com. After a successful registration the user is returned to the "
     "login screen and can sign in.")
h3("Maintainer")
para("The maintainer opens the project in Visual Studio Code, checks that Java 20 and MySQL 8 are "
     "installed, creates the database user, copies the environment file and runs the Maven build. "
     "The maintainer can run the automated tests with Maven and inspect the MySQL tables with "
     "MySQL Workbench.")

h2("1.6 Workflow of the Project")
h3("Software Used")
para("The application has been developed with Java 20 and JavaFX 20. MySQL 8 stores the data and "
     "the MySQL Connector/J driver connects the application to the database. jBCrypt is used for "
     "password hashing and JUnit 5 is used for automated tests. The project is built with Maven and "
     "developed in Visual Studio Code.")
para("The interface is described in a single style sheet, music-player.css, which defines the dark "
     "purple theme, the cards, tables, buttons, dialogs and login panels. A separate ArtworkService "
     "loads song and playlist artwork from the resources folder.")
h3("Runtime Requirements")
para("The application requires a desktop or laptop with a Java 20 runtime, JavaFX 20, a MySQL 8 "
     "server and the project dependencies. A standard screen resolution of 1280 by 720 or higher is "
     "recommended. The following are required:")
bullets([
    "Java Development Kit (JDK) 20 or newer.",
    "JavaFX 20 runtime, downloaded automatically by Maven.",
    "MySQL Server 8.0 with a database named music_player_db.",
    "Visual Studio Code or another Java editor.",
    "Maven 3.9 or newer.",
])
para("The database connection details are read from a .env file containing MUSIC_DB_URL, "
     "MUSIC_DB_USER and MUSIC_DB_PASSWORD. The application creates the schema and seed data on the "
     "first launch.")
h3("Building and Deployment")
para("The source code is organised into src/main/java, src/main/resources, src/test/java and the "
     "database folder. Maven resolves the dependencies and compiles the application into the target "
     "folder. To run the application locally:")
bullets([
    "Open the MusicPlayerDS folder in Visual Studio Code.",
    "Start the MySQL server.",
    "Create the music_player_db database and the music_app user.",
    "Copy .env.example to .env and set the database credentials.",
    "Run mvn clean compile to build the project.",
    "Run mvn javafx:run to start the application.",
    "Sign in with an administrator or create a new account.",
    "Explore the library, playlists, history and Algorithm Lab.",
])
para("Build command:", indent=0.3)
code(["mvn clean compile"])
para("Run command:", indent=0.3)
code(["mvn javafx:run"])
para("Test command:", indent=0.3)
code(["mvn test"])

# ------------------------------------------------------------------ CHAPTER 2
chapter(2, "PHASE 1 - LINEAR DATA STRUCTURES IMPLEMENTATION")
para("Linear data structures store elements one after another, so each element can be reached by "
     "following a link from the previous element. They are a natural fit for a music application "
     "because a playlist is an ordered sequence of songs, a listening history is a sequence of "
     "recent events and a play queue is a line of songs waiting to be played.")
para("This phase implements a doubly linked list for playlists, a linked stack for recently played "
     "songs, a linked queue for the Play Next list and a linked list for liked songs. Each structure "
     "is written from scratch so that pointer updates, insertion and removal can be studied.")
para("Main Components:")
bullets([
    "Model - Song: stores the song ID, title, artist, album and duration.",
    "Node - PlaylistNode: stores a song and references to the previous and next nodes.",
    "Node - StackNode and QueueNode: store a song and a next reference.",
    "Doubly Linked List - DoublyLinkedPlaylist: performs playlist operations.",
    "Stack - RecentlyPlayedStack: keeps the most recent songs on top.",
    "Queue - PlayNextQueue: keeps songs in first-in first-out order.",
    "Liked List - LikedSongsList: stores liked songs as a linked sequence.",
])

h2("2.1 Defining Project Input Data")
para("The main data used by the application is song data. Each song has a numeric song ID, a title, "
     "an artist name, an album name and a duration in minutes and seconds. The song ID is the unique "
     "key used by the binary search tree and by the database.")
para("The Song class stores this information and exposes getters. It does not read from the "
     "database itself; the SongDAO class loads rows and creates Song objects, which are then passed "
     "to the data structures. This separation keeps the data structures independent of MySQL.")
para("Song data:")
bullets([
    "Song ID: a unique number generated by the database.",
    "Song Name: the title shown in the table and used for searching and sorting.",
    "Artist Name: the performer, used for the artist sort and graph edges.",
    "Album Name: the album, also used to create graph edges.",
    "Duration: stored in m:ss format and converted to seconds by the greedy builder.",
])
para("Other stored data includes user accounts, playlists, playlist songs, liked songs and "
     "recently played history. A playlist belongs to a user and can be PRIVATE or PUBLIC. A user "
     "can like many songs and can have many history rows, which are removed automatically when the "
     "account or song is deleted.")

h3("2.1.1 Defining Project Input Data - Data Flow")
para("Data enters the application through the JavaFX interface. When a user types in the search "
     "box, adds a song to a playlist or clicks a play button, the interface calls a method in the "
     "application class. That method updates the relevant in-memory data structure and, where "
     "needed, calls a DAO to write the change to MySQL.")
para("When the application starts, the DatabaseMigrator creates the required tables and seed data. "
     "The SongDAO then loads all songs, and the songs are inserted into the SongLibrary array, the "
     "SongBST and the SongGraph. Playlists, likes and history for the signed-in user are loaded next, "
     "and the linked structures are rebuilt from those rows.")
para("General data flow:")
bullets([
    "The user interacts with a JavaFX control.",
    "The application validates the input and updates the relevant data structure.",
    "A DAO writes the change to MySQL using a prepared statement.",
    "The interface refreshes the table, counters and status message.",
    "On the next login the stored rows rebuild the same in-memory structures.",
])

h2("2.2 Doubly Linked List Implementation for Playlists")
para("A doubly linked list is a linear structure in which each node stores a value and two "
     "references: one to the previous node and one to the next node. The first node is called the "
     "head, the last node is called the tail and the list keeps a current pointer for navigation. "
     "The extra previous reference allows the list to move backwards as easily as forwards.")
para("The application implements this structure in the DoublyLinkedPlaylist class. When a playlist "
     "is opened, its songs are loaded from MySQL and added to a new DoublyLinkedPlaylist. The table "
     "shows the same songs, and the next and previous operations move the current pointer along the "
     "list.")
para("The list maintains three references:")
bullets([
    "Head: the first song in the playlist.",
    "Tail: the last song in the playlist.",
    "Current: the song currently selected for playback navigation.",
])
para("Because both directions are available, the next and previous controls are O(1) operations "
     "once the current node is known. Adding a song at the end only needs the tail pointer. Search, "
     "however, still requires walking the list from the head, which is O(n).")

h3("2.2.1 Node and Insert")
para("Each node is a PlaylistNode containing a Song, a previous reference and a next reference. "
     "Insertion happens at the end of the list. If the list is empty, the new node becomes both the "
     "head and the tail and the current pointer is set to it. Otherwise the new node is linked after "
     "the old tail, its previous reference is set to the old tail, and the tail is moved to the new "
     "node.")
para("Basic structure:")
code([
    "HEAD <-> Song 1 <-> Song 2 <-> Song 3 <-> NULL",
    "                              ^",
    "                            TAIL",
])
para("The head has no previous node and the tail has no next node. Every other node points in both "
     "directions. The current pointer can move to the next node or the previous node without "
     "restarting from the head.")

h2("2.3 Basic Linked List Operations")
para("The DoublyLinkedPlaylist class provides the operations needed by the playlist screen. Each "
     "operation updates the head, tail and current pointers carefully so that the list never breaks.")
bullets([
    "Add: appends a song at the tail in O(1) time.",
    "Select: walks from the head to find a song ID and sets the current pointer.",
    "Next: moves the current pointer to the next node.",
    "Previous: moves the current pointer to the previous node.",
    "Display: traverses from the head and prints each song with its position.",
    "Size and isEmpty: report the state of the list.",
    "Clear: removes all nodes and resets the pointers.",
])
para("These operations demonstrate how a linked structure differs from an array. There is no fixed "
     "size and no shifting when a song is added. The trade-off is that a search must follow the "
     "links one by one.")

h3("2.3.1 Delete and Traverse")
para("Deleting a song requires finding its node first. If the node is the head, the head moves to "
     "the next node and the new head's previous reference becomes null. If the node is the tail, the "
     "tail moves to the previous node and the new tail's next reference becomes null. If the node is "
     "in the middle, the previous node is linked directly to the next node, which removes the node "
     "from the chain.")
para("Traversal visits every node from the head to the tail and can print the songs or copy them "
     "into another collection. Traversal is used when a playlist is saved, when the table is "
     "refreshed and when the application counts the songs in the open playlist. A full traversal is "
     "O(n) because every node is visited once.")

h2("2.4 Stack and Queue Implementation Using Linked List")
para("Stacks and queues are linear structures with restricted access. A stack follows Last In First "
     "Out (LIFO), so the most recently added item is removed first. A queue follows First In First "
     "Out (FIFO), so the oldest item is removed first. Both are implemented with linked nodes, which "
     "means they can grow without a fixed capacity.")

h3("2.4.1 Stack - Recently Played")
para("The RecentlyPlayedStack stores the songs that the user has played most recently. Each played "
     "song is pushed onto the top of the stack. Because the stack is LIFO, the newest song is always "
     "on top, which is exactly the order shown in the Recently Played page.")
para("Each StackNode stores a song and a next reference. The push operation creates a node, links it "
     "to the current top and makes it the new top. The pop operation removes the top node and moves "
     "the top pointer down. Both operations take O(1) time.")
bullets([
    "Push: adds a played song to the top of the stack.",
    "Pop: removes and returns the most recent song.",
    "Peek: returns the top song without removing it.",
    "Display: walks from the top to the bottom of the stack.",
    "isEmpty: checks whether the stack has any songs.",
])
para("Every play action also writes a row to the recently_played table with a timestamp, so the "
     "history is not lost when the application closes. The stack mirrors the most recent rows in "
     "memory and provides the LIFO behaviour used by the interface.")

h3("2.4.2 Queue - Play Next")
para("The PlayNextQueue holds songs that the user wants to hear next. It follows FIFO order: the "
     "first song added is the first song played. Each QueueNode stores a song and a next reference, "
     "and the queue keeps both a front and a rear pointer.")
para("Enqueue adds a node at the rear. Dequeue removes the node at the front and advances the front "
     "pointer. When the last node is removed, the rear pointer is also reset. These operations take "
     "O(1) time because both ends are known.")
bullets([
    "Enqueue: adds a song at the rear of the queue.",
    "Dequeue: removes and returns the song at the front.",
    "Peek: returns the front song without removing it.",
    "Remove first match: removes a chosen song while keeping the links valid.",
    "Clear: empties the queue.",
    "ToList: copies the queue into a list for display.",
])
para("The queue is rebuilt from the session when the player opens and is shown in the Play Next "
     "page and the side panel preview. Advancing the queue is the visible demonstration of FIFO "
     "behaviour.")

h3("2.4.3 Liked Songs List")
para("The LikedSongsList stores the songs that a user has liked. It is another linked structure, "
     "with an add, remove, contains and display operation. Liking a song adds it to the list and "
     "writes a row to the liked_songs table. Unliking a song removes it from both places. The linked "
     "list keeps the in-memory view consistent with the database without loading the whole table for "
     "every check.")

# ------------------------------------------------------------------ CHAPTER 3
chapter(3, "PHASE 2 - HIERARCHICAL AND GRAPH DATA STRUCTURES")
para("This phase introduces non-linear data structures. Unlike a list, a tree organises data in "
     "levels, and a graph organises data as vertices connected by edges. Both are used in the "
     "application to answer questions that a linear scan answers slowly.")
para("A binary search tree indexes the catalogue by song ID, which makes lookup and ordered "
     "traversal efficient. A graph connects songs that share an artist or album and supports "
     "breadth-first and depth-first traversal. These structures show how the same song collection "
     "can be viewed in different ways.")
para("Main components:")
bullets([
    "Tree node - TreeNode: stores a song and left and right references.",
    "Binary Search Tree - SongBST: insert, search and three traversals.",
    "Graph - SongGraph: adjacency list, BFS and DFS.",
    "Queue and stack - used internally by the graph traversals.",
])

h2("3.1 Binary Search Tree Implementation")
para("A binary search tree is a binary tree with an ordering rule: for every node, all song IDs in "
     "the left subtree are smaller and all song IDs in the right subtree are larger. This rule makes "
     "searching fast because each comparison discards one side of the tree.")
para("The SongBST class is built when the library loads. Each song is inserted using its song ID as "
     "the key. Duplicate IDs are ignored. The tree node stores the Song object and references to the "
     "left and right child nodes.")
para("Key features:")
bullets([
    "Root: the first song inserted, with no parent.",
    "Left child: a song with a smaller ID.",
    "Right child: a song with a larger ID.",
    "Leaf node: a node with no children.",
    "Traversal: songs can be visited in three different orders.",
])

h3("3.1.1 Binary Search Tree - Insert and Search")
para("Insertion starts at the root and compares the new song ID with the current node. A smaller ID "
     "continues to the left child and a larger ID continues to the right child. When an empty "
     "position is reached, the new node is placed there. The shape of the tree therefore depends on "
     "the order in which songs are inserted.")
para("Search follows the same path. At each node the target ID is compared with the current ID. If "
     "they match, the song is returned. If the target is smaller the search continues on the left, "
     "and if it is larger it continues on the right. If the search reaches an empty child, the song "
     "does not exist.")
para("Example structure for song IDs 103, 101, 105 and 104:")
code([
    "             103",
    "           /     \\",
    "        101       105",
    "                 /",
    "              104",
])
para("Searching for 104 compares 103, then 105, then 104 and stops. Insertion and search both take "
     "O(h) time, where h is the height of the tree. A balanced tree is close to O(log n), while a "
     "tree built from already sorted IDs can become a chain and behave like O(n).")

h2("3.2 Tree Traversal Methods")
para("A tree traversal visits every node exactly once in a chosen order. Three depth-first "
     "traversals are implemented in SongBST, and each one is available from the Algorithm Lab.")
bullets([
    "In-order: left subtree, node, right subtree.",
    "Pre-order: node, left subtree, right subtree.",
    "Post-order: left subtree, right subtree, node.",
])
para("In-order traversal of a binary search tree produces the songs in ascending order of song ID, "
     "which is why it is the default view of the tree. Pre-order lists a parent before its children, "
     "which is useful for copying or drawing a tree. Post-order lists children before their parent, "
     "which is useful when deleting a tree.")
para("Each traversal visits every node once, so the time complexity is O(n). The recursive "
     "implementation uses call stack space proportional to the height of the tree, so the extra "
     "space is O(h).")

h3("3.2.1 Tree Traversal - Post-order and Integration")
para("Post-order is implemented by recursing into the left child, then the right child, and finally "
     "adding the current song to the result list. It is the traversal that finishes a subtree before "
     "touching its parent, which mirrors the safe order for removing nodes.")
para("All three traversals return a List of Song objects rather than printing directly. The "
     "Algorithm Lab places that list in the results table and shows a short explanation of the "
     "visiting order. This integration keeps the data structure reusable and lets the same results "
     "be displayed in the interface without changing the tree code.")

h2("3.3 Graph Representation and Traversal")
para("A graph is a set of vertices connected by edges. A vertex represents a song and an edge "
     "represents a relationship. In this application, an undirected edge is created between two "
     "songs when they share the same artist or the same album. The graph is stored as an adjacency "
     "list, so each song ID maps to a set of neighbouring song IDs.")
para("The SongGraph class builds the vertices from the loaded songs and then compares each pair of "
     "songs once. When a pair shares an artist or album, both adjacency sets are updated. Building "
     "the graph is O(V squared) in the worst case because every pair is checked, but traversal "
     "afterwards is O(V + E).")
para("Main features:")
bullets([
    "Add vertex: register a song as a vertex.",
    "Add edge: link two songs that share an artist or album.",
    "Adjacency list: store neighbours for each song.",
    "BFS: traverse level by level using a queue.",
    "DFS: traverse one path at a time using a stack.",
])

h3("3.3.1 Graph Representation - Breadth First Search")
para("Breadth-first search starts from a chosen song and visits all of its direct neighbours before "
     "moving to their neighbours. It uses a queue: the start song is marked visited and added to the "
     "queue, then songs are removed from the front and their unvisited neighbours are added at the "
     "back.")
para("The Algorithm Lab accepts a start song ID; if the field is empty the first library song is "
     "used. If the ID does not exist, an empty result is returned and the interface reports that no "
     "such song exists. BFS is useful for finding related songs close to the chosen song.")
para("Main steps of BFS:")
bullets([
    "Choose a start song.",
    "Mark it as visited and add it to the queue.",
    "Remove the song at the front and add it to the result.",
    "Add each unvisited neighbour to the back of the queue.",
    "Repeat until the queue is empty.",
])

h3("3.3.2 Graph Representation - Depth First Search")
para("Depth-first search follows one path of connected songs as far as possible before backing up. "
     "It uses a stack: the start song is pushed, and the loop pops a song, marks it visited and "
     "pushes its unvisited neighbours. Pushing neighbours in reverse order preserves the adjacency "
     "order in the result.")
para("DFS is useful for exploring a whole connected group of songs, for example every song linked "
     "to a particular artist. Like BFS, it visits every vertex and edge once, so its time complexity "
     "is O(V + E). The graph is an academic representation of relationships and does not store "
     "physical locations or user routes.")

# ------------------------------------------------------------------ CHAPTER 4
chapter(4, "PHASE 3 - SEARCHING AND SORTING OPERATIONS")
para("Searching and sorting are essential for a music application. Searching finds a particular "
     "song, while sorting presents the catalogue in a useful order. Both operations are implemented "
     "in the SongLibrary class and are demonstrated in the Algorithm Lab.")
para("The library stores songs in a fixed-size array with a count of the used positions. Linear "
     "search scans the array from the start, binary search halves a sorted array, and merge sort "
     "orders the array by song title or artist name. Each algorithm reports the number of comparisons "
     "it performed so that the difference in efficiency can be observed.")
para("Main algorithms:")
bullets([
    "Linear search - O(n) time on any order.",
    "Binary search - O(log n) time on sorted titles.",
    "Merge sort - O(n log n) time with O(n) extra space.",
])

h2("4.1 Linear Search")
para("Linear search is the simplest searching algorithm. It compares the target with each song "
     "title from the beginning of the array until a match is found or the end is reached. The method "
     "linearSearchBySongNameWithMetrics returns the matching song, the number of comparisons and "
     "whether the array had to be sorted.")
para("The search does not require the titles to be in order, so it works immediately after songs "
     "are loaded from MySQL. For example, if the titles are Believer, Thunder, Demons and "
     "Radioactive and the target is Demons, the search compares Believer, Thunder and Demons and "
     "stops after three comparisons.")
para("The Algorithm Lab also counts comparisons for a missing title. If the title is absent, the "
     "whole array is scanned and the count equals the number of songs. This makes the worst case "
     "visible to the learner.")

h3("4.1.1 Linear Search - Complexity and Uses")
para("The best case is one comparison when the first title matches. The average case is roughly n/2 "
     "comparisons and the worst case is n comparisons, so the time complexity is O(n). The iterative "
     "implementation needs only a loop counter and the target, so the extra space is O(1).")
para("Linear search is a good choice for small collections, for unsorted data and for searches that "
     "need to inspect every match. It is also the fallback when the cost of sorting is higher than "
     "the cost of scanning.")
bullets([
    "Pros: simple, works on unsorted data, needs no preparation and uses constant space.",
    "Cons: slow for large collections and performs unnecessary comparisons near the end.",
])

h2("4.2 Binary Search")
para("Binary search is a faster algorithm for sorted data. It compares the target with the middle "
     "title. If the target matches, the song is returned. If the target is alphabetically smaller, "
     "the search continues in the left half; if it is larger, the search continues in the right half. "
     "Each step removes half of the remaining songs.")
para("The library keeps a sortedBySongName flag. When binary search is called and the array is not "
     "sorted, the method first runs merge sort by title and then performs the search. The result "
     "reports whether a sort was performed, so the cost of preparation is visible.")
para("For example, with one thousand sorted songs, binary search needs about ten comparisons to "
     "reduce the range to a single song. Linear search in the same array could need up to one "
     "thousand comparisons.")

h3("4.2.1 Binary Search - Preconditions and Complexity")
para("The array must be sorted in the same order that the comparison uses. If the array is not "
     "sorted, binary search can discard the half that contains the target and report a false "
     "negative. The application enforces the precondition by sorting before the first binary search.")
para("The search range is halved on every iteration, so the time complexity is O(log n). The "
     "iterative implementation uses a left index, a right index and a middle index, which means the "
     "extra space is O(1).")
bullets([
    "Pros: much faster than linear search on large sorted data and uses constant space.",
    "Cons: requires sorted data and may need an O(n log n) sort before the first search.",
])

h2("4.3 Sorting Algorithm")
para("Merge sort is a divide-and-conquer sorting algorithm. It splits the array into two halves, "
     "sorts each half recursively and then merges the sorted halves into one ordered array. The "
     "SongLibrary implements merge sort for song title and for artist name.")
para("The sort begins by checking the count. An array with zero or one song is already sorted. "
     "Otherwise the range is divided at the middle, each half is sorted recursively and the merge "
     "method combines them. The sorted flag is updated after a successful sort.")
para("Merge sort can order the catalogue by title or by artist. Title order is used by the library "
     "view and by binary search. Artist order groups songs by performer, which makes it easy to see "
     "all songs by the same artist. Songs with equal keys keep their original relative order, so the "
     "sort is stable.")

h3("4.3.1 Sorting Algorithm - Merging")
para("The merge step combines two sorted halves. Three indexes are used: one for the left half, one "
     "for the right half and one for the destination position. The smaller title is copied first, "
     "and the index of that half advances. When one half is exhausted, the remaining songs are copied "
     "across.")
para("The merge allocates temporary arrays for the two halves, so the extra space is O(n). The "
     "recursion depth is O(log n). The overall time complexity is O(n log n) in the best, average "
     "and worst cases, which makes merge sort predictable for large catalogues.")
bullets([
    "Divide: split the array into two halves.",
    "Conquer: sort each half recursively.",
    "Combine: merge the two sorted halves.",
    "Stable: equal titles keep their previous order.",
])

h2("4.4 Comparing Performance")
para("Linear search and binary search can be compared directly in the Algorithm Lab. Both return "
     "the same song, but the number of comparisons is different. Linear search checks titles one by "
     "one, while binary search halves the remaining range at every step.")
para("Example with seven sorted titles: Believer, Blank Space, Demons, Levitating, Radioactive, "
     "Shape of You and Thunder. Searching for Shape of You with linear search takes six comparisons. "
     "Binary search checks Demons, then Radioactive, then Shape of You and stops after three.")
para("Merge sort prepares the array for binary search. The sort costs O(n log n), but it is done "
     "once and every later binary search is O(log n). For repeated searches on a large catalogue, "
     "sorting once and using binary search is faster than scanning the array every time.")

# ------------------------------------------------------------------ CHAPTER 5
chapter(5, "PHASE 4 - BASIC ALGORITHMS")
para("This phase covers problem-solving algorithms that do not fit neatly into the earlier "
     "categories. A greedy algorithm builds a time-limited playlist, and a stack-based algorithm "
     "checks whether an expression has balanced brackets. Both are available in the Algorithm Lab "
     "and both are explained in plain language after they run.")
para("The algorithms are small enough to study line by line, but they demonstrate important ideas: "
     "making a local choice, proving that the choice is safe, and using the right data structure to "
     "track state.")
para("Main algorithms:")
bullets([
    "Greedy algorithm - GreedyPlaylistBuilder: fills a time limit with the shortest songs.",
    "Delimiter validation - ExpressionValidator: checks brackets with a linked stack.",
])

h2("5.1 Greedy Algorithm")
para("A greedy algorithm makes the best-looking choice at each step and never reconsiders it. The "
     "GreedyPlaylistBuilder sorts the songs by duration, shortest first, and then adds a song only "
     "if it still fits inside the remaining time. The method returns the selected songs, the total "
     "duration and the limit that was requested.")
para("The greedy choice is safe for this problem because every song has the same value. If the goal "
     "is to fit the largest possible number of songs into a time limit, choosing the shortest song "
     "first always leaves at least as much room as choosing a longer one. This is an exchange "
     "argument: swapping a longer chosen song for a shorter unchosen song cannot reduce the count.")
para("The main steps are:")
bullets([
    "Read the time limit in seconds.",
    "Copy the library and sort it by duration, shortest first.",
    "Walk through the sorted songs.",
    "Add a song if its duration fits within the remaining time.",
    "Stop when the next song would exceed the limit.",
    "Return the chosen songs and the total duration.",
])

h3("5.1.1 Greedy Playlist Allocation")
para("The Algorithm Lab accepts a time limit in seconds and displays the number of chosen songs, "
     "the total duration and the songs in the table. A Use plan as playlist button appears when a "
     "plan is available, and the user can save the plan into the open playlist.")
para("For example, with a limit of 900 seconds, the builder selects the shortest songs until the "
     "next song would cross 15 minutes. The result might be twelve songs with a total of 14:52. The "
     "selection maximises the number of tracks, but it does not try to maximise total listening "
     "time or match a preferred genre. This limitation is intentional and is explained in the lab.")
bullets([
    "Input: the library songs and a time limit in seconds.",
    "Decision: add the shortest remaining song if it fits.",
    "Output: the selected songs and the total duration.",
    "Time complexity: O(n log n) for the sort and O(n) for the selection.",
    "Limitation: the greedy choice is optimal only because all songs have equal value.",
])

h2("5.2 Balanced Delimiter Validation")
para("The ExpressionValidator checks whether the brackets in an expression are balanced. It "
     "recognises round, square and curly brackets. Opening brackets are pushed onto a linked stack. "
     "A closing bracket must match the bracket on top of the stack, which is then removed. If a "
     "closing bracket arrives with an empty stack or the wrong partner, the expression is not "
     "balanced.")
para("After the whole expression has been read, the stack must be empty. If any opening bracket was "
     "never closed, the stack still has a node and the result is false. This is a classic use of a "
     "stack because the most recent opening bracket is always the first one that must be closed.")

h3("5.2.1 Delimiter Validation - Algorithm Steps")
para("The validator scans the string one character at a time. It ignores characters that are not "
     "brackets, so it can be used on real expressions such as (a + b) * [c - d]. The stack is "
     "implemented with a small private DelimiterNode class, which keeps the algorithm independent of "
     "the Java collections library.")
bullets([
    "Read the next character.",
    "If it is an opening bracket, push it onto the stack.",
    "If it is a closing bracket, check the top of the stack.",
    "If the stack is empty or the brackets do not match, return false.",
    "Otherwise pop the matching opening bracket.",
    "At the end, return true only if the stack is empty.",
])
para("The validator runs in O(n) time because each character is examined once. The stack can hold "
     "up to n opening brackets, so the worst-case extra space is O(n).")

h2("5.3 Overall Summary and Testing")
para("The four phases together show how data structures and algorithms support a single application. "
     "Phase 1 links songs into playlists and history. Phase 2 indexes songs in a tree and connects "
     "them in a graph. Phase 3 searches and sorts the array. Phase 4 applies a greedy strategy and a "
     "stack-based validation rule.")
para("The following test cases are used to check the application:")
h3("Linear Data Structures")
bullets([
    "Add songs to an empty playlist and to a playlist that already has songs.",
    "Move next and previous through a playlist and check the boundaries.",
    "Push and pop songs on the recently played stack.",
    "Enqueue and dequeue songs and check FIFO order.",
    "Like and unlike the same song twice.",
])
h3("Hierarchical and Graph Structures")
bullets([
    "Insert songs into the BST and run all three traversals.",
    "Search for an existing and a missing song ID.",
    "Check that in-order traversal is sorted by ID.",
    "Run BFS and DFS from the first song and from a missing ID.",
    "Verify that songs by the same artist are connected.",
])
h3("Searching and Sorting")
bullets([
    "Search for a title that exists and for a title that does not.",
    "Run binary search before and after sorting.",
    "Sort by title and confirm alphabetical order.",
    "Sort by artist and confirm that equal artists stay together.",
    "Check the comparison count reported for each search.",
])
h3("Basic Algorithms")
bullets([
    "Build a plan with a limit of zero seconds.",
    "Build a plan with a small, medium and large limit.",
    "Reject a negative or non-numeric time limit.",
    "Validate balanced and unbalanced bracket expressions.",
    "Check that saving a plan updates the open playlist.",
])

h3("Limitations and Future Improvements")
para("This project is an academic prototype. Audio playback is not implemented: the player bar, "
     "the play button and the now playing panel are visual demonstrations of the data structures and "
     "the interface. The application stores its catalogue in MySQL, but artwork is loaded from the "
     "resources folder rather than uploaded by users.")
para("The greedy builder makes a simple choice and does not consider song preference. The graph "
     "connects songs only by exact artist or album matches and does not use fuzzy matching. The "
     "binary search tree is not self-balancing, so a catalogue inserted in sorted order would produce "
     "a chain and slow searches.")
para("Future improvements could include:")
bullets([
    "Add real audio playback with JavaFX MediaPlayer and a progress slider.",
    "Balance the BST or replace it with a red-black tree or B-tree.",
    "Add fuzzy artist matching and weighted graph edges.",
    "Allow users to upload artwork and audio files.",
    "Add playlist sharing, following and recommendations.",
    "Add reports and export to CSV or PDF.",
    "Add multi-factor authentication and session timeouts.",
])

# ------------------------------------------------------------------ CHAPTER 6
chapter(6, "CONCLUSION")

h2("6.1 Project Conclusion")
para("The Music Player and Management System demonstrates how a desktop application can combine a "
     "modern JavaFX interface, a MySQL database and a set of classic data structures. Users can "
     "register, sign in, browse the catalogue, build playlists, like songs, follow a play queue and "
     "review their listening history. Administrators can manage songs and user passwords.")
para("Each phase of the project implements a different family of structures. The doubly linked list "
     "shows pointer based storage and two-way navigation. The stack and queue show restricted access "
     "with LIFO and FIFO rules. The binary search tree shows hierarchical ordering and efficient "
     "search. The graph shows relationships and two traversal strategies. Linear search, binary "
     "search and merge sort show how the same data can be searched and ordered with very different "
     "costs. The greedy builder and the delimiter validator show how a small algorithm and the right "
     "data structure can solve a practical problem.")
para("The Algorithm Lab is the learning centre of the application. It runs the real implementations "
     "rather than a simulation, shows the resulting songs in the table and explains the algorithm in "
     "simple language. This makes the connection between theory and practice visible.")
para("The main aims of the project have been met. A user can manage a music collection and, at the "
     "same time, study how the collection is stored, searched, sorted and traversed.")

h2("6.2 Final Thoughts and Improvements")
para("The project showed that choosing the right data structure has a direct effect on the design of "
     "the application. A playlist needed both directions, so a doubly linked list was a natural "
     "choice. A history needed the most recent item first, so a stack was natural. A play queue "
     "needed the oldest item first, so a queue was natural. A catalogue needed fast lookup by ID and "
     "ordered traversal, so a binary search tree was natural.")
para("The project also showed the importance of separating concerns. The data structures do not "
     "know about JavaFX or MySQL. The DAO classes do not know about the interface. The application "
     "class connects them, which keeps each part easier to test and change.")
para("A major improvement would be audio playback. The player bar already provides the visual "
     "controls, so adding a MediaPlayer and a timeline would complete the experience. A second "
     "improvement would be a balanced tree or an indexed database query for very large catalogues. "
     "A third improvement would be a richer recommendation model that uses the graph and the "
     "listening history together.")
para("Overall, the project provides a practical foundation for understanding data structures and "
     "algorithms and a clean base for a fuller music application.")

# ------------------------------------------------------------------ CHAPTER 7
chapter(7, "REFERENCES")
refs = [
    ("1. Oracle. Java Platform, Standard Edition Documentation.", "https://docs.oracle.com/en/java/"),
    ("2. OpenJFX. JavaFX Documentation and API Reference.", "https://openjfx.io/"),
    ("3. Oracle. MySQL 8.0 Reference Manual.", "https://dev.mysql.com/doc/refman/8.0/en/"),
    ("4. GeeksforGeeks. Data Structures - Linked List, Stack, Queue, Tree and Graph.",
     "https://www.geeksforgeeks.org/data-structures/"),
    ("5. GeeksforGeeks. Algorithms - Searching, Sorting and Greedy Algorithms.",
     "https://www.geeksforgeeks.org/fundamentals-of-algorithms/"),
    ("6. OWASP Foundation. Password Storage Cheat Sheet.",
     "https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html"),
    ("7. Provos, N. and Mazieres, D. A Future-Adaptable Password Scheme (bcrypt).",
     "https://www.usenix.org/legacy/events/usenix99/provos/provos.pdf"),
    ("8. Apache Maven Project. Maven - Introduction.",
     "https://maven.apache.org/guides/getting-started/"),
]
for title, url in refs:
    para(title, indent=0, align="left", before=2, after=0)
    para(url, indent=0, align="left", before=0, after=6)

# ------------------------------------------------------------------ CHAPTER 8
chapter(8, "APPENDIX")
para("a. Sample Screenshots", indent=0, align="justify", size=14, bold=True, before=6, after=4)
para("The screenshots below were captured from the running application. They show the login and "
     "registration screens, the main music pages, the Algorithm Lab and the administrator tools.")

shots = [
    ("01-login.png", "Figure 8.1 – Music Player Login Page",
     "1. Login Page",
     "The login page allows a registered user to sign in with a username or email address and a "
     "password. Passwords are verified against the BCrypt hash stored in MySQL. The panel also "
     "explains that this learning project does not play audio and points the user to the Algorithm "
     "Lab."),
    ("02-signup.png", "Figure 8.2 – Account Creation Page",
     "2. Account Creation",
     "The account creation form collects a full name, a unique username, a Gmail address and a "
     "password. The email field accepts only addresses ending in @gmail.com, and the password must "
     "contain at least eight characters."),
    ("03-home.png", "Figure 8.3 – Home Dashboard",
     "3. Home Page",
     "The home page brings the catalogue together. It shows a featured public playlist, a Continue "
     "Listening row, shared playlists and the user's recently played songs. The player bar at the "
     "bottom shows the selected track and the Now Playing panel on the right shows its artwork."),
    ("04-library.png", "Figure 8.4 – Music Library",
     "4. Music Library",
     "The library lists every song with artwork, title, artist, album and duration. The search box "
     "filters the table by title, artist or album, and the row actions provide play, like, queue and "
     "playlist controls."),
    ("05-playlists.png", "Figure 8.5 – Playlists",
     "5. Playlists",
     "The playlists page separates shared public collections from private playlists owned by the "
     "signed-in account. A playlist can be created, renamed, deleted and opened. The open playlist is "
     "stored as a doubly linked list."),
    ("06-liked.png", "Figure 8.6 – Liked Songs",
     "6. Liked Songs",
     "Liked songs are stored in the liked_songs table and mirrored in the LikedSongsList structure. "
     "The page allows a song to be selected, played, queued or removed from the liked collection."),
    ("07-play-next.png", "Figure 8.7 – Play Next Queue",
     "7. Play Next Queue",
     "The Play Next page shows the session queue, which is implemented with the PlayNextQueue class. "
     "Songs enter at the rear and leave from the front, demonstrating FIFO behaviour. The queue can "
     "be advanced, cleared or edited."),
    ("08-recently-played.png", "Figure 8.8 – Recently Played",
     "8. Recently Played",
     "The Recently Played page shows the listening history with a timestamp for each entry. The "
     "history is stored in MySQL and mirrored in the RecentlyPlayedStack, whose LIFO order places the "
     "newest song on top."),
    ("09-algorithm-bst.png", "Figure 8.9 – Algorithm Lab: BST In-order Traversal",
     "9. Algorithm Lab - Binary Search Tree",
     "The Algorithm Lab runs the real BST implementation. In-order traversal lists songs from the "
     "smallest song ID to the largest. The result table shows the order and the panel explains in "
     "simple words how the left, node and right visits produce a sorted list."),
    ("10-algorithm-sort.png", "Figure 8.10 – Algorithm Lab: Merge Sort by Artist",
     "10. Algorithm Lab - Sorting",
     "Merge sort is demonstrated by sorting the library by artist name. The explanation describes "
     "how the list is split, sorted and merged, and why equal artists keep their original order."),
    ("11-algorithm-greedy.png", "Figure 8.11 – Algorithm Lab: Greedy Playlist Plan",
     "11. Algorithm Lab - Greedy Algorithm",
     "The greedy builder creates a playlist that fits inside a chosen time limit. The plan shows the "
     "number of songs and the total duration, and the Use plan as playlist button can save the "
     "selection into the open playlist."),
    ("12-admin-dashboard.png", "Figure 8.12 – Admin Dashboard",
     "12. Admin Dashboard",
     "The administrator dashboard shows live counts of songs, users, playlists and likes loaded from "
     "MySQL. It also provides shortcuts to song and user management. The page is available only to "
     "an account with the ADMIN role."),
    ("13-manage-songs.png", "Figure 8.13 – Manage Songs",
     "13. Manage Songs",
     "The Manage Songs page allows an administrator to add a new song, edit the selected song or "
     "delete it. Every change is validated and written to MySQL, and the in-memory library, BST and "
     "graph are rebuilt."),
    ("14-user-management.png", "Figure 8.14 – User Management",
     "14. User Management",
     "The User Management page lists registered accounts and their roles. Password hashes are never "
     "displayed. An administrator can issue a temporary password, which the user must change at the "
     "next sign-in."),
]
for filename, caption, heading, description in shots:
    para(heading, indent=0, align="justify", size=12, bold=True, before=0, after=6)
    para(description, indent=0.5, align="justify", after=6)
    screenshot(filename, caption)

page_break()
para("b. Sample Coding", indent=0, align="justify", size=14, bold=True, before=0, after=0)
para("The following excerpts are selected from the project source code. They show the song model, "
     "the linear data structures, the tree and graph implementations, the searching and sorting "
     "methods, the greedy builder and the delimiter validator.", indent=0.5, align="justify",
     after=0)

code_sections = []

code_sections.append(("Song.java", "The Song model stores the catalogue fields used by every data structure and every table.",
[
    "package com.musicplayer.model;",
    "",
    "public class Song {",
    "    private int songId;",
    "    private String songName;",
    "    private String artistName;",
    "    private String albumName;",
    "    private String duration;",
    "",
    "    public Song(int songId, String songName, String artistName,",
    "                String albumName, String duration) {",
    "        this.songId = songId;",
    "        this.songName = songName;",
    "        this.artistName = artistName;",
    "        this.albumName = albumName;",
    "        this.duration = duration;",
    "    }",
    "",
    "    public int getSongId() { return songId; }",
    "    public String getSongName() { return songName; }",
    "    public String getArtistName() { return artistName; }",
    "    public String getAlbumName() { return albumName; }",
    "    public String getDuration() { return duration; }",
    "}",
]))

code_sections.append(("DoublyLinkedPlaylist.java", "A playlist is a doubly linked list, so a song can be reached from the previous or the next node.",
[
    "public class DoublyLinkedPlaylist {",
    "    private PlaylistNode head;",
    "    private PlaylistNode tail;",
    "    private PlaylistNode current;",
    "",
    "    public void addSong(Song song) {",
    "        PlaylistNode newNode = new PlaylistNode(song);",
    "",
    "        if (head == null) {",
    "            head = newNode;",
    "            tail = newNode;",
    "            current = newNode;",
    "        } else {",
    "            tail.next = newNode;",
    "            newNode.previous = tail;",
    "            tail = newNode;",
    "        }",
    "    }",
    "",
    "    public void playNextSong() {",
    "        if (current == null || current.next == null) {",
    "            return;",
    "        }",
    "        current = current.next;",
    "    }",
    "",
    "    public void playPreviousSong() {",
    "        if (current == null || current.previous == null) {",
    "            return;",
    "        }",
    "        current = current.previous;",
    "    }",
    "}",
]))

code_sections.append(("RecentlyPlayedStack.java", "The Recently Played stack pushes each played song onto the top, giving LIFO behaviour.",
[
    "public class RecentlyPlayedStack {",
    "    private StackNode top;",
    "",
    "    public void push(Song song) {",
    "        StackNode newNode = new StackNode(song);",
    "        newNode.next = top;",
    "        top = newNode;",
    "    }",
    "",
    "    public Song pop() {",
    "        if (top == null) {",
    "            return null;",
    "        }",
    "        Song removedSong = top.song;",
    "        top = top.next;",
    "        return removedSong;",
    "    }",
    "}",
]))

code_sections.append(("PlayNextQueue.java", "The Play Next queue keeps a front and a rear pointer so enqueue and dequeue are O(1).",
[
    "public class PlayNextQueue {",
    "    private QueueNode front;",
    "    private QueueNode rear;",
    "",
    "    public void enqueue(Song song) {",
    "        QueueNode newNode = new QueueNode(song);",
    "        if (rear == null) {",
    "            front = newNode;",
    "            rear = newNode;",
    "        } else {",
    "            rear.next = newNode;",
    "            rear = newNode;",
    "        }",
    "    }",
    "",
    "    public Song dequeue() {",
    "        if (front == null) {",
    "            return null;",
    "        }",
    "        Song nextSong = front.song;",
    "        front = front.next;",
    "        if (front == null) {",
    "            rear = null;",
    "        }",
    "        return nextSong;",
    "    }",
    "}",
]))

code_sections.append(("SongBST.java", "Insertion and search follow the binary search tree rule and run in O(h) time.",
[
    "public class SongBST {",
    "    private TreeNode root;",
    "",
    "    public void insert(Song song) {",
    "        root = insertRecursive(root, song);",
    "    }",
    "",
    "    private TreeNode insertRecursive(TreeNode current, Song song) {",
    "        if (current == null) {",
    "            return new TreeNode(song);",
    "        }",
    "        if (song.getSongId() < current.song.getSongId()) {",
    "            current.left = insertRecursive(current.left, song);",
    "        } else if (song.getSongId() > current.song.getSongId()) {",
    "            current.right = insertRecursive(current.right, song);",
    "        }",
    "        return current;",
    "    }",
    "",
    "    public Song search(int songId) {",
    "        return searchRecursive(root, songId);",
    "    }",
    "",
    "    private Song searchRecursive(TreeNode current, int songId) {",
    "        if (current == null) {",
    "            return null;",
    "        }",
    "        if (songId == current.song.getSongId()) {",
    "            return current.song;",
    "        }",
    "        return songId < current.song.getSongId()",
    "                ? searchRecursive(current.left, songId)",
    "                : searchRecursive(current.right, songId);",
    "    }",
    "}",
]))

code_sections.append(("SongGraph.java (BFS excerpt)", "Breadth-first search uses a queue and visits connected songs level by level.",
[
    "public List<Song> breadthFirstTraversal(int startSongId) {",
    "    List<Song> traversal = new ArrayList<>();",
    "    if (!songsById.containsKey(startSongId)) {",
    "        return traversal;",
    "    }",
    "",
    "    Set<Integer> visited = new LinkedHashSet<>();",
    "    Deque<Integer> pending = new ArrayDeque<>();",
    "    visited.add(startSongId);",
    "    pending.addLast(startSongId);",
    "",
    "    while (!pending.isEmpty()) {",
    "        int currentSongId = pending.removeFirst();",
    "        traversal.add(songsById.get(currentSongId));",
    "",
    "        for (int neighborId : adjacencyList.get(currentSongId)) {",
    "            if (visited.add(neighborId)) {",
    "                pending.addLast(neighborId);",
    "            }",
    "        }",
    "    }",
    "    return traversal;",
    "}",
]))

code_sections.append(("SongLibrary.java (search and merge sort excerpts)", "The library stores songs in an array and provides both search algorithms and merge sort.",
[
    "public SearchResult linearSearchBySongNameWithMetrics(String songName) {",
    "    for (int index = 0; index < count; index++) {",
    "        if (songs[index].getSongName().equalsIgnoreCase(songName.trim())) {",
    "            return new SearchResult(songs[index], index + 1, false);",
    "        }",
    "    }",
    "    return new SearchResult(null, count, false);",
    "}",
    "",
    "public SearchResult binarySearchBySongNameWithMetrics(String songName) {",
    "    boolean sortPerformed = !sortedBySongName;",
    "    if (sortPerformed) {",
    "        sortBySongName();",
    "    }",
    "    String target = songName.trim();",
    "    int left = 0;",
    "    int right = count - 1;",
    "    int comparisons = 0;",
    "",
    "    while (left <= right) {",
    "        int middle = left + (right - left) / 2;",
    "        comparisons++;",
    "        int comparison = songs[middle].getSongName()",
    "                .compareToIgnoreCase(target);",
    "        if (comparison == 0) {",
    "            return new SearchResult(songs[middle], comparisons, sortPerformed);",
    "        }",
    "        if (comparison < 0) {",
    "            left = middle + 1;",
    "        } else {",
    "            right = middle - 1;",
    "        }",
    "    }",
    "    return new SearchResult(null, comparisons, sortPerformed);",
    "}",
]))

code_sections.append(("GreedyPlaylistBuilder.java", "The greedy builder sorts by duration and adds each song that still fits.",
[
    "public PlaylistPlan buildPlaylist(List<Song> songs, int timeLimitSeconds) {",
    "    if (timeLimitSeconds < 0) {",
    "        throw new IllegalArgumentException(\"Time limit cannot be negative.\");",
    "    }",
    "",
    "    List<Song> shortestFirst = new ArrayList<>(songs);",
    "    shortestFirst.sort(Comparator",
    "            .comparingInt((Song song) -> durationInSeconds(song.getDuration()))",
    "            .thenComparing(Song::getSongName, String.CASE_INSENSITIVE_ORDER));",
    "",
    "    List<Song> selectedSongs = new ArrayList<>();",
    "    int totalDurationSeconds = 0;",
    "",
    "    for (Song song : shortestFirst) {",
    "        int duration = durationInSeconds(song.getDuration());",
    "        if (totalDurationSeconds + duration > timeLimitSeconds) {",
    "            break;",
    "        }",
    "        selectedSongs.add(song);",
    "        totalDurationSeconds += duration;",
    "    }",
    "    return new PlaylistPlan(selectedSongs, totalDurationSeconds, timeLimitSeconds);",
    "}",
]))

code_sections.append(("ExpressionValidator.java", "A linked stack checks that every closing bracket matches the most recent opening bracket.",
[
    "public boolean hasBalancedDelimiters(String expression) {",
    "    if (expression == null) {",
    "        return false;",
    "    }",
    "",
    "    DelimiterNode top = null;",
    "    for (int index = 0; index < expression.length(); index++) {",
    "        char current = expression.charAt(index);",
    "",
    "        if (isOpeningDelimiter(current)) {",
    "            top = new DelimiterNode(current, top);",
    "        } else if (isClosingDelimiter(current)) {",
    "            if (top == null || !matches(top.value, current)) {",
    "                return false;",
    "            }",
    "            top = top.next;",
    "        }",
    "    }",
    "    return top == null;",
    "}",
]))

code_sections.append(("AuthenticationService.java (validation excerpt)", "Registration validates the full name, username, Gmail address and password before database access.",
[
    "private void validateRegistration(String fullName, String username, String email,",
    "                                  char[] password, char[] confirmation) {",
    "    if (fullName == null || fullName.isBlank() || fullName.trim().length() > 100) {",
    "        throw new IllegalArgumentException(",
    "                \"Enter a full name of at most 100 characters.\");",
    "    }",
    "    if (username == null || !username.trim()",
    "            .matches(\"[A-Za-z0-9_.-]{3,50}\")) {",
    "        throw new IllegalArgumentException(\"Invalid username.\");",
    "    }",
    "    if (email == null || !email.trim()",
    "            .matches(\"(?i)^[A-Za-z0-9._%+-]+@gmail\\\\.com$\")) {",
    "        throw new IllegalArgumentException(",
    "                \"Enter a Gmail address ending with @gmail.com.\");",
    "    }",
    "    if (password == null || password.length < 8) {",
    "        throw new IllegalArgumentException(",
    "                \"Password must contain at least 8 characters.\");",
    "    }",
    "    if (confirmation == null || !passwordsMatch(password, confirmation)) {",
    "        throw new IllegalArgumentException(\"Passwords do not match.\");",
    "    }",
    "}",
]))

for filename, description, lines in code_sections:
    para("File: " + filename, indent=0, align="justify", size=12, bold=True, before=12, after=0)
    para(description, indent=0.5, align="justify", after=0)
    code(lines)

doc.save(OUT)
print("saved", OUT)
