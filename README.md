# Personal & Family Finance Tracker

A modern desktop application built with **JavaFX 21** and **SQLite** for tracking personal and shared family finances.

---

## Screenshots

> After cloning and running the project, you will see:
> - A dark-themed login/register screen
> - A full dashboard with filterable transaction table and live summary cards
> - A statistics screen with interactive PieChart and BarChart

---

## Features

| Feature | Details |
|---|---|
| **User accounts** | Register & login with BCrypt-hashed passwords |
| **Transaction management** | Add, edit, and delete income & expense entries |
| **Categories** | 16 predefined categories (Salary, Food, Housing, Travel, …) |
| **Filtering** | Filter by year, month, and category simultaneously |
| **Family mode** | Mark transactions as *Private* or *Shared* (visible to all users) |
| **Statistics** | PieChart for expense breakdown; BarChart for monthly income vs. expense |
| **Validation** | User-friendly error dialogs for all invalid inputs |
| **Data persistence** | File-based SQLite database – zero installation required |

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| UI Framework | JavaFX 21 (FXML + CSS) |
| Database | SQLite 3 via `sqlite-jdbc` |
| Password hashing | BCrypt (`at.favre.lib:bcrypt`) |
| Build tool | Apache Maven |
| Architecture | MVC + Service/DAO (layered architecture) |

---

## Project Structure

```
finance-tracker/
├── .gitignore
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/financetracker/
    │   ├── Launcher.java                  
    │   ├── MainApp.java                   
    │   ├── model/                         
    │   │   ├── User.java
    │   │   ├── Transaction.java
    │   │   ├── Category.java
    │   │   ├── TransactionType.java
    │   │   └── Visibility.java
    │   ├── dao/                           
    │   │   ├── DatabaseConnection.java
    │   │   ├── UserDAO.java
    │   │   └── TransactionDAO.java
    │   ├── service/                       
    │   │   ├── AuthService.java
    │   │   └── TransactionService.java
    │   ├── controller/                    
    │   │   ├── LoginController.java
    │   │   ├── RegisterController.java
    │   │   ├── MainController.java
    │   │   ├── TransactionFormController.java
    │   │   └── StatisticsController.java
    │   └── util/
    │       ├── SessionManager.java        
    │       ├── AlertUtil.java             
    │       └── ViewLoader.java            
    └── resources/com/financetracker/
        ├── view/                          
        │   ├── login.fxml
        │   ├── register.fxml
        │   ├── main.fxml
        │   ├── transaction-form.fxml
        │   └── statistics.fxml
        └── css/
            └── styles.css                 
```

---

## Installation & Running

### Prerequisites

| Tool | Version |
|---|---|
| Java JDK | 17 or newer |
| Apache Maven | 3.8+ |

> **Note:** JavaFX, SQLite driver, and BCrypt are downloaded automatically by Maven — no manual installation needed.

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/YOUR_USERNAME/finance-tracker.git
cd finance-tracker

# 2. Build the project
mvn clean package -q

# 3. Run via Maven JavaFX plugin
mvn javafx:run

# — OR — run the fat JAR directly (after mvn package)
java -jar target/finance-tracker-1.0.0-fat.jar
```

The SQLite database file (`finance_tracker.db`) is created automatically in the directory where you run the application.

---

## Security

- Passwords are **never** stored or logged in plain text.
- BCrypt with a cost factor of 12 is used for all password hashing.
- SQL injection is prevented via `PreparedStatement` throughout.
- Ownership checks prevent users from editing or deleting other users' private transactions.

---

## Architecture Highlights

### SOLID Principles

| Principle | Implementation |
|---|---|
| **Single Responsibility** | Models hold data only; DAO handles SQL; Service handles business rules; Controller handles UI events |
| **Open/Closed** | Adding a new category requires only a new enum constant in `Category.java` |
| **Liskov Substitution** | N/A (no inheritance hierarchies required at this scale) |
| **Interface Segregation** | Each DAO and Service exposes only the methods relevant to its domain |
| **Dependency Inversion** | Controllers depend on Service classes, not directly on DAO/SQL |

### Design Patterns Used

- **Singleton** – `DatabaseConnection`, `SessionManager`
- **DAO (Data Access Object)** – `UserDAO`, `TransactionDAO`
- **MVC** – JavaFX controllers (C), FXML (V), model package (M)
- **Service Layer** – business logic isolated from persistence and presentation

---

## Database Schema

```sql
CREATE TABLE users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    email         TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL
);

CREATE TABLE transactions (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type        TEXT    NOT NULL,   -- 'INCOME' | 'EXPENSE'
    category    TEXT    NOT NULL,   -- enum name from Category.java
    amount      REAL    NOT NULL,
    date        TEXT    NOT NULL,   -- ISO-8601 (YYYY-MM-DD)
    description TEXT,
    visibility  TEXT    NOT NULL DEFAULT 'PRIVATE'  -- 'PRIVATE' | 'SHARED'
);
```
