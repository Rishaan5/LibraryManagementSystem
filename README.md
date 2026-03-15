# 📚 LibraryPro — Library Management System
### Student Hackathon 2026 Submission

---

## 🌟 Features Overview

### Core Requirements ✅
| Feature | Status |
|---|---|
| Add / Edit / Delete Books | ✅ Full CRUD |
| Search Books (Title, Author, ISBN, Category) | ✅ Real-time |
| Issue Books to Members | ✅ With due-date picker |
| Return Books | ✅ With overdue detection |
| Manage Student/Member Details | ✅ Full CRUD |
| Java Swing Interface | ✅ Premium UI |

### Bonus Features ✅
| Feature | Status |
|---|---|
| Login Authentication (Admin / Librarian) | ✅ Role-based |
| Database Integration (SQLite) | ✅ Persistent |
| Book Availability Status | ✅ Live colour-coded |
| Fine Calculation for Late Returns | ✅ ₹2/day engine |

### Extra Features 🚀
| Feature | Description |
|---|---|
| Live Dashboard | Statistics cards + overdue alerts + recent transactions |
| Advanced Search | Unified search across books AND members |
| Reports & Export | Export transactions, books, members to CSV |
| Fine Calculator | Standalone date-based fine estimator |
| Clock | Live date & time in top bar |
| Role-Based Access | Admin vs Librarian permissions |
| Animated Login Screen | Gradient panel with drag support |
| Colour-coded Tables | Green = available, Red = overdue/unavailable |
| Status Badges | ISSUED / RETURNED / OVERDUE badges |
| Sample Data | 8 books + 4 members pre-loaded on first run |

---

## 📁 Project Structure

```
LibraryManagementSystem/
├── src/
│   └── library/
│       ├── Main.java                    ← Entry point
│       ├── DatabaseManager.java         ← SQLite CRUD layer
│       ├── UITheme.java                 ← Premium theme engine
│       ├── models/
│       │   ├── Book.java
│       │   ├── Member.java
│       │   └── Transaction.java
│       └── ui/
│           ├── LoginFrame.java          ← Animated login screen
│           ├── MainFrame.java           ← Main window + sidebar
│           └── panels/
│               ├── DashboardPanel.java  ← Stats + overdue alerts
│               ├── BooksPanel.java      ← Book CRUD + search
│               ├── MembersPanel.java    ← Member CRUD
│               ├── IssueReturnPanel.java← Issue & Return
│               ├── FinesPanel.java      ← Fines + calculator
│               ├── SearchPanel.java     ← Unified search
│               └── ReportsPanel.java    ← Reports + CSV export
├── lib/
│   └── sqlite-jdbc.jar                 ← SQLite driver (download)
├── bin/                                 ← Compiled classes (auto)
├── library.db                           ← Database (auto-created)
├── build.sh / build.bat
└── run.sh  / run.bat
```

---

## 🚀 Quick Start

### Prerequisites
- **Java JDK 11 or higher** — [Download](https://adoptium.net/)
- **SQLite JDBC Driver** — [Download JAR](https://github.com/xerial/sqlite-jdbc/releases)

### Step 1 — Get the SQLite JDBC Driver
1. Go to https://github.com/xerial/sqlite-jdbc/releases
2. Download `sqlite-jdbc-3.x.x.x.jar`
3. Rename it to `sqlite-jdbc.jar`
4. Place it in the `lib/` folder

### Step 2 — Build

**Linux / macOS:**
```bash
chmod +x build.sh run.sh
./build.sh
```

**Windows:**
```
build.bat
```

### Step 3 — Run

**Linux / macOS:**
```bash
./run.sh
```

**Windows:**
```
run.bat
```

Or run directly:
```bash
# Linux/macOS
java -cp "bin:lib/sqlite-jdbc.jar" library.Main

# Windows
java -cp "bin;lib\sqlite-jdbc.jar" library.Main
```

---

## 🔐 Default Login Credentials

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Librarian | `librarian` | `lib123` |

---

## 💡 Usage Guide

### Dashboard
- View live statistics: total books, members, issued books, overdue count
- See overdue alerts in the warning panel
- View recent transactions

### Books Management
- **Add** a book via the ➕ button
- **Edit** by selecting a row and clicking ✏️ Edit
- **Delete** with the 🗑 Delete button
- **Search** by Title, Author, ISBN, or Category
- Availability shown in **green** (available) / **red** (none) / **amber** (1 copy)

### Members Management
- Register new members with auto-generated Member IDs (MEM001, MEM002, …)
- View full transaction history per member
- Deactivate members without deleting them

### Issue Books
1. Enter the Member ID → click **Lookup**
2. Enter the Book ISBN → click **Lookup**
3. Adjust loan period (default 14 days)
4. Click **Issue Book**

### Return Books
1. Select the active transaction from the table
2. Click **Process Return**
3. If overdue, choose to collect or waive the fine

### Fines
- See all overdue books with calculated fines (₹2/day)
- Use the **Fine Calculator** to estimate fines by date
- Collect or waive fines from the overdue table

### Search
- Unified search across books AND members
- Filter by: Title, Author, ISBN, Category, Member Name, Member ID

### Reports
- View all transactions with status filter (All / Issued / Returned / Overdue)
- Books inventory report
- Members report with borrowing history
- **Export any report to CSV** for Excel/Google Sheets

---

## 🗄 Database Schema

The app auto-creates `library.db` (SQLite) on first run with these tables:

- **users** — Login credentials + roles
- **books** — Book catalogue with copy tracking
- **members** — Library member registry
- **transactions** — Issue/return audit trail with fine tracking

---

## 📦 Tech Stack

| Component | Technology |
|---|---|
| Language | Java 11+ |
| GUI Framework | Java Swing |
| Database | SQLite (via JDBC) |
| Build | Shell / Batch scripts |
| Architecture | MVC-inspired layered design |

---

*Built with ❤️ for Student Hackathon 2026*
