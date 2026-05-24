<p align="center">
  <img src="docs/preview-banner.png" alt="LibraryMS Banner" width="100%" />
</p>

<h1 align="center">📚 LibraryMS</h1>
<p align="center">A full-featured Library Management System built with Java Swing</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-4A90E2?style=for-the-badge&logo=java&logoColor=white" />
  <img src="https://img.shields.io/badge/Architecture-MVC-48C78E?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey?style=for-the-badge" />
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" />
</p>

<p align="center">
  <a href="#-features">Features</a> •
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-project-structure">Structure</a> •
  <a href="#-fine-policy">Fine Policy</a> •
  <a href="#-extending">Extending</a>
</p>

---

## ✨ Features

| Module | Capabilities |
|---|---|
| 📊 **Dashboard** | Live stats — total books, active borrows, overdue count, available copies |
| 📚 **Books** | Full CRUD, search by title / author / ISBN / genre, per-copy availability tracking |
| 👥 **Members** | Member directory with 4 membership tiers, full borrow history per member |
| 📋 **Transactions** | Borrow & return workflow, automatic fine calculation, status filtering |
| 📊 **Reports** | Overdue report, most-borrowed ranking, member activity breakdown, inventory |

---

## 🚀 Quick Start

### Prerequisites

- **Java JDK 17** or later — [Download from Adoptium ↗](https://adoptium.net)

### Clone & Run

```bash
git clone https://github.com/YOUR_USERNAME/LibraryMS.git
cd LibraryMS
```

**Linux / macOS**
```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

**Windows**
```bat
build_and_run.bat
```

The script automatically compiles all source files, packages a `LibraryMS.jar`, and launches the application.

### Manual Build

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out -sourcepath src @sources.txt
echo "Main-Class: library.Main" > manifest.txt
cd out && jar cfm ../LibraryMS.jar ../manifest.txt . && cd ..
java -jar LibraryMS.jar
```

---

## 🗂 Project Structure

```
LibraryMS/
│
├── src/library/
│   │
│   ├── Main.java                      # Application entry point
│   │
│   ├── model/                         # Data entities (plain Java objects)
│   │   ├── Book.java                  # Book with title, author, ISBN, copies
│   │   ├── Member.java                # Member with type, contact, status
│   │   └── BorrowRecord.java          # Loan record with fine calculation
│   │
│   ├── dao/                           # Data Access Object layer
│   │   └── LibraryDAO.java            # In-memory store + all business logic
│   │
│   ├── ui/                            # Swing GUI panels & dialogs
│   │   ├── MainWindow.java            # Root frame with sidebar navigation
│   │   ├── DashboardPanel.java        # Stats cards + recent activity
│   │   ├── BooksPanel.java            # Book catalog table + toolbar
│   │   ├── BookDialog.java            # Add / edit book modal
│   │   ├── MembersPanel.java          # Member table + toolbar
│   │   ├── MemberDialog.java          # Add / edit member modal
│   │   ├── TransactionsPanel.java     # Borrow / return + filter
│   │   └── ReportsPanel.java          # Tabbed reports view
│   │
│   └── util/
│       └── Theme.java                 # Centralized color palette & component factories
│
├── build_and_run.sh                   # Linux/macOS one-command build & launch
├── build_and_run.bat                  # Windows one-command build & launch
└── README.md
```

---

## 🖥 Screenshots

> **Live interactive preview** — open `docs/ui-preview.html` in any browser for a fully clickable mockup.

### Dashboard
The main landing view shows real-time stats and recent borrow activity at a glance.

- 5 stat cards: Total Books · Members · Active Borrows · Overdue · Available
- Recent activity feed with color-coded status badges
- Quick-reference panel (fine rate, loan duration, hours)

### Book Catalog
Full table with search and inline availability tracking.

- Search across title, author, ISBN, and genre simultaneously
- Color-coded status column (green = Available, red = Unavailable)
- Add / Edit dialogs with validation; delete with confirmation

### Members
Member directory with tiered membership support.

| Tier | Color |
|---|---|
| PREMIUM | Gold |
| STUDENT | Blue |
| SENIOR | Amber |
| STANDARD | Default |

- Per-member loan history dialog
- Active / Inactive toggle per member

### Transactions
Full borrow / return workflow with fine enforcement.

- Dropdown selectors show only available books and active members
- Return calculates fine automatically on overdue records
- Filter by: All · Active · Returned · Overdue

### Reports (4 tabs)
| Tab | What it shows |
|---|---|
| Overdue Books | All overdue records with days late and fine amount |
| Most Borrowed | Books ranked by total borrow count |
| Member Activity | Per-member totals broken down by status |
| Inventory | All books with total vs available vs on-loan counts |

---

## 💰 Fine Policy

| Rule | Value |
|---|---|
| Standard loan period | 14 days |
| Fine rate | PHP 5.00 per day overdue |
| Maximum borrows per member | 5 books |
| Renewals allowed | 1 |
| Fine calculation | Automatic on return or status check |

---

## 🌱 Sample Data (pre-loaded)

The app starts with sample data so you can explore every feature immediately:

**Books (12)** — spanning Fiction, Fantasy, Dystopian, Classic, Romance, and Technology genres:
- The Great Gatsby, To Kill a Mockingbird, 1984, Pride and Prejudice, The Hobbit, Harry Potter, The Catcher in the Rye, Brave New World, The Lord of the Rings, Clean Code, Design Patterns, The Pragmatic Programmer

**Members (5)** — covering all membership types:
- Maria Santos (Premium), Juan dela Cruz (Standard), Ana Reyes (Student), Carlos Garcia (Senior), Luz Mendoza (Standard)

**Borrow Records (2)**:
- 1 active borrow (The Great Gatsby — due in 7 days)
- 1 overdue borrow (1984 — 6 days overdue, PHP 30.00 fine)

---

## 🏗 Architecture

```
┌─────────────────────────────────────┐
│              UI Layer               │
│  MainWindow → CardLayout panels     │
│  Each panel is self-contained       │
└────────────────┬────────────────────┘
                 │ calls
┌────────────────▼────────────────────┐
│           DAO Layer                 │
│  LibraryDAO (Singleton)             │
│  In-memory ArrayList storage        │
│  Business logic + fine calculation  │
└────────────────┬────────────────────┘
                 │ operates on
┌────────────────▼────────────────────┐
│           Model Layer               │
│  Book / Member / BorrowRecord       │
│  Plain Java objects (POJOs)         │
└─────────────────────────────────────┘
```

The DAO is a **singleton** — swap the `ArrayList` internals for JDBC and the UI layer needs zero changes.

---

## 🔧 Extending the System

### Connect a Real Database (SQLite / MySQL)

Replace the `ArrayList` fields in `LibraryDAO.java` with JDBC calls:

```java
// Before (in-memory)
private List<Book> books = new ArrayList<>();

// After (SQLite example)
Connection conn = DriverManager.getConnection("jdbc:sqlite:library.db");
```

All DAO method signatures stay the same — the UI layer is unaffected.

### Add Login / Authentication

Add a `LoginDialog` that shows before `MainWindow`:

```java
// In Main.java
LoginDialog login = new LoginDialog(null);
login.setVisible(true);
if (login.isAuthenticated()) {
    new MainWindow();
}
```

### Export Reports to Excel / PDF

In `ReportsPanel.java`, add an Export button and use:
- **Apache POI** for `.xlsx` — `XSSFWorkbook`
- **iText** for `.pdf` — `PdfDocument`

### Add Book Cover Images

Add an `imagePath` field to `Book.java`, store the path, and render with `ImageIcon` in the Book dialog.

---

## 🎨 UI Theme

The application uses a custom **deep navy × gold** luxury theme defined entirely in `Theme.java`:

| Token | Color | Usage |
|---|---|---|
| `BG_PRIMARY` | `#0D111F` | Main background |
| `BG_CARD` | `#1C2440` | Card surfaces |
| `ACCENT_GOLD` | `#D4AF37` | Active nav, headers, values |
| `SUCCESS` | `#48C78E` | Available status, positive stats |
| `DANGER` | `#FF6363` | Overdue, unavailable, delete |
| `WARNING` | `#FFB932` | Borrowed / pending status |

All component factories (`Theme.createPrimaryButton()`, `Theme.createTextField()`, etc.) are centralized — changing the theme requires editing one file.

---

## 📋 Requirements

| Requirement | Detail |
|---|---|
| Java version | JDK 17 or later |
| Dependencies | None — pure Java SE (no external libraries) |
| OS | Windows, macOS, Linux |
| RAM | ~64 MB at runtime |
| Display | Minimum 1200 × 750 px recommended |

---

## 📄 License

MIT License — free to use, modify, and distribute. See [LICENSE](LICENSE) for details.

---

<p align="center">Built with Java Swing · No external dependencies · Pure Java SE</p>
