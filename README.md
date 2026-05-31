# Java Swing + MySQL Library Management System

This is a complete, beginner-friendly **Library Management System** built using **Java Swing** and **MySQL (via JDBC)**. It is designed to serve as an excellent semester mini-project for college DBMS labs, incorporating standard GUI layout styles, extensive field validations, and transaction-safe database operations using `PreparedStatement`.

---

## 📂 Project Folder Structure

Once compiled, your project directory looks like this:

```
LibraryManagementSystem/
├── src/
│   ├── DBConnection.java    # Handles MySQL connection configuration
│   ├── LoginForm.java       # User authentication and entry point
│   ├── Dashboard.java       # Live statistics and navigation panel
│   ├── AddBook.java         # Modal dialog for registering new books
│   ├── ViewBooks.java       # Table directory with update/delete capability
│   ├── StudentForm.java     # Student registry and search panel
│   ├── IssueBook.java       # Book check-out system (transaction safe)
│   └── ReturnBook.java      # Book check-in system (transaction safe)
├── bin/                     # Contains compiled bytecode (.class files)
├── database.sql             # SQL script to generate the database & tables
└── README.md                # Execution steps and instructions
```

---

## 🗄️ Database Design

The system runs on a MySQL database named `library_db` with four tables:

1. **`users`**: Stores admin credentials. (Default: `admin` / `admin123`).
2. **`books`**: Stores book catalog details (`book_id`, `title`, `author`, `category`, `quantity`). Enforces a database check constraint `quantity >= 0`.
3. **`students`**: Stores registered student profiles (`student_id`, `student_name`, `phone`).
4. **`issued_books`**: Stores active and past issue histories. Maps foreign keys to `students` and `books` with `ON DELETE CASCADE`.

---

## 🛠️ Step-by-Step Execution Guide

### Step 1: Database Setup
1. Open your MySQL Command Line Client or phpMyAdmin.
2. Run the SQL script found in `database.sql`:
   ```sql
   SOURCE C:/Users/varni/.gemini/antigravity/scratch/LibraryManagementSystem/database.sql;
   ```
   *This automatically creates `library_db`, generates the schema, and populates initial demo data for students and books.*

### Step 2: Set MySQL Credentials (Optional)
If your local MySQL username or password differs from standard defaults (username: `root`, password: empty), update the credentials in `src/DBConnection.java`:
```java
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

### Step 3: Compiling the Project
Open terminal/cmd inside the `LibraryManagementSystem` folder and compile all source files into the `bin/` directory:
```bash
mkdir bin
javac -d bin src/*.java
```

### Step 4: Running the Application
Launch the login screen by running `LoginForm` while attaching the MySQL Connector J-Driver JAR to your classpath:
```bash
# Windows syntax
java -cp "bin;C:/path/to/mysql-connector-j-8.x.jar" LoginForm

# Linux/macOS syntax
java -cp "bin:C:/path/to/mysql-connector-j-8.x.jar" LoginForm
```
*(Replace `C:/path/to/mysql-connector-j-8.x.jar` with the actual path to your downloaded MySQL Connector driver).*

---

## 🔑 Default Administrator Credentials
- **Username**: `admin`
- **Password**: `admin123`

---

## ✨ Features and Validations Enforced
- **Lock-out Integrity**: Blank username/passwords or incorrect credentials block entry to the Dashboard.
- **Form Validations**: Standard fields cannot be empty.
- **Phone Validation**: Restricts student registration unless the phone number is exactly 10 numeric digits.
- **Stock Integrity**: Blocks checkouts when a book's catalog quantity is `0` (Out of Stock).
- **Double Issue Prevention**: Prevents checking out the same book to the same student until the student returns the previous copy.
- **DBMS Transactions**: Deducting/incrementing quantity and inserting issue/return dates are combined into single atomic database transactions (`conn.setAutoCommit(false)`). If one query fails, it rolls back to prevent data discrepancies.
