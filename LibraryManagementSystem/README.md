
# Library Management System

A console-driven Java application developed to streamline everyday library operations. The system enables book administration, membership management, lending and return processing, overdue penalty calculation and permanent record storage using CSV files.

---

## Project Overview

The Library Management System provides an organised approach to handling the daily responsibilities of a librarian. It allows users to maintain book inventories, register different categories of members, monitor lending activities and retrieve historical transactions.

The application uses CSV-based persistent storage to ensure that information remains accessible across multiple sessions.

---

## System Features

- **Book Administration:** Create, edit, delete and locate book records using identifiers, titles or author names.
- **Membership Management:** Register, modify and remove student and staff members with separate lending privileges.
- **Book Lending:** Issue available books, automatically generate loan identifiers, determine return deadlines and verify member eligibility.
- **Return Processing:** Complete lending transactions and automatically calculate applicable overdue penalties.
- **Penalty Management:** Calculate overdue charges dynamically and display outstanding fines.
- **Historical Records:** Retrieve previous transactions by book or member, including records associated with deleted entities.
- **Input Validation:** Detect invalid entries and handle exceptions through appropriate error messages.
- **Persistent Storage:** Automatically save and retrieve records from CSV files.

---

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Build Automation | Apache Maven 3.9.x |
| Testing Framework | JUnit 5.10.1 |
| Storage Mechanism | CSV Files |
| Date Processing | java.time.LocalDate |
| Data Structures | ArrayList and HashMap |

---

## Application Architecture

The application adopts a layered structure that separates the user interface, business rules and data management responsibilities.

```text
       ConsoleUI
  (User Interaction Layer)
            |
            v
      LibraryService
   (Business Logic Layer)
            |
            v
      DataRepository
    (Repository Interface)
            |
            v
     CsvDataRepository
    (Persistence Layer)
            |
            v
       data/*.csv
   (Permanent Data Storage)
```

---

## Directory Structure

```text
LibraryManagementSystem/
├── src/
│   ├── main/java/com/library/
│   │   ├── Main.java
│   │   ├── model/
│   │   │   ├── Book.java
│   │   │   ├── Member.java
│   │   │   ├── StudentMember.java
│   │   │   ├── StaffMember.java
│   │   │   └── Loan.java
│   │   ├── service/
│   │   │   └── LibraryService.java
│   │   ├── repository/
│   │   │   ├── DataRepository.java
│   │   │   └── CsvDataRepository.java
│   │   ├── ui/
│   │   │   └── ConsoleUI.java
│   │   ├── util/
│   │   │   └── InputValidator.java
│   │   └── exception/
│   │       └── LibraryException.java
│   └── test/java/com/library/
│       ├── BookTest.java
│       ├── MemberTest.java
│       ├── LoanTest.java
│       ├── LibraryServiceTest.java
│       └── CsvDataRepositoryTest.java
├── data/
│   ├── books.csv
│   ├── members.csv
│   └── loans.csv
├── docs/
│   ├── architecture.md
│   ├── class-diagram.md
│   ├── use-case-diagram.md
│   └── borrowing-flowchart.md
├── screenshots/
├── README.md
├── pom.xml
└── .gitignore
```

---

## Object-Oriented Programming Implementation

The system applies object-oriented programming principles to support modular development, code reusability and efficient maintenance.

| Principle | Implementation |
|---|---|
| Encapsulation | Model attributes remain private and are accessed through getter and setter methods. |
| Inheritance | StudentMember and StaffMember inherit common properties from the Member superclass. |
| Abstraction | The abstract Member class establishes common methods for lending limits, loan duration and fine rates. |
| Polymorphism | Membership-specific policies are applied dynamically through subclass implementations. |
| Interfaces | DataRepository defines the standard operations implemented by CsvDataRepository. |
| Collections | ArrayList manages record collections, while HashMap supports efficient identifier-based searches. |
| Exception Handling | LibraryException handles errors associated with business rule violations. |

---

## Membership and Lending Rules

Different borrowing conditions are assigned to student and staff members.

| Member Category | Maximum Books | Loan Duration | Daily Overdue Fine |
|---|---:|---:|---:|
| Student | 3 | 14 days | €1.00 |
| Staff | 5 | 30 days | €0.50 |

### Fine Calculation

Overdue charges are determined according to the number of days a book remains unreturned after its deadline.

```text
Fine = max(0, Return Date - Due Date) × Daily Fine Rate
```

No penalty is applied when a book is returned within the permitted borrowing period.

---

## Data Persistence

The application maintains three CSV files to preserve library records between sessions.

### Book Information

File: `data/books.csv`

```csv
bookId,title,author,category,publicationYear
B001,Clean Code,Robert Martin,Programming,2008
```

### Member Information

File: `data/members.csv`

```csv
memberId,name,email,memberType
M001,Alice Smith,alice@example.com,STUDENT
M002,David Brown,david@example.com,STAFF
```

### Loan Information

File: `data/loans.csv`

```csv
loanId,bookId,memberId,borrowDate,dueDate,returnDate
L001,B001,M001,2026-11-01,2026-11-15,
L002,B002,M002,2026-11-02,2026-12-02,2026-12-01
```

An empty return date indicates that the corresponding book is currently borrowed. Dates follow the ISO `yyyy-MM-dd` format.

---

## System Requirements

The following software must be available before running the project:

- Java Development Kit (JDK) 17 or later
- Apache Maven 3.6 or later
- Internet connection for initial Maven dependency installation

---

## Installation and Configuration

Clone the repository using Git:

```bash
git clone <https://github.com/pratikshingala11/B202-Advanced-Programming.git>
```

Navigate to the project directory:

```bash
cd LibraryManagementSystem
```

---

## Project Compilation

Compile the application using Maven:

```bash
mvn clean compile
```

This command removes previous build files and compiles the Java source code.

---

## Unit Testing

The application uses JUnit 5 to test model classes, membership policies, loan operations, service functionality and CSV storage.

Run the complete test suite with:

```bash
mvn clean test
```

Expected test results:

```text
Tests run: 52, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Running the System

Execute the application through Maven:

```bash
mvn exec:java -Dexec.mainClass="com.library.Main"
```

Alternatively, generate an executable JAR file:

```bash
mvn clean package
```

Launch the packaged application:

```bash
java -jar target/library-management-system.jar
```

**Important:** Run the application from the project root directory to ensure that CSV files are stored and retrieved correctly.

---

## Console Interface Example

```text
==================================================
           LIBRARY MANAGEMENT SYSTEM
==================================================

1. Book Management
2. Member Management
3. Borrow a Book
4. Return a Book
5. Search Books
6. View Active Loans
7. View Transaction History
8. View Overdue Fines
9. Save and Exit

Enter your choice: 1

--- Add New Book ---

Book ID: B001
Title: Clean Code
Author: Robert Martin
Category: Programming
Publication Year: 2008

Book added successfully!

--------------------------------------------------
ID       : B001
Title    : Clean Code
Author   : Robert Martin
Category : Programming
Year     : 2008
--------------------------------------------------

Enter your choice: 3

--- Borrow a Book ---

Member ID: M001
Book ID: B001

Book borrowed successfully!

--------------------------------------------------
Loan ID     : L001
Book        : [B001] Clean Code
Member      : [M001] Alice Smith (STUDENT)
Borrow Date : 30-Nov-2026
Due Date    : 14-Dec-2026
--------------------------------------------------
```

---

## Error Handling

The system incorporates input verification and custom exception handling to manage unexpected situations, including:

- Duplicate book or membership identifiers.
- Invalid publication years.
- Attempts to borrow unavailable books.
- Exceeding permitted borrowing limits.
- Incorrect loan identifiers.
- Invalid menu selections.
- Missing or incorrectly formatted input values.

---

## Project Documentation

Additional technical documentation is available within the `docs/` directory.

| File | Description |
|---|---|
| architecture.md | Explanation of the layered system architecture |
| class-diagram.md | Representation of classes and their relationships |
| use-case-diagram.md | Description of user interactions and system functions |
| borrowing-flowchart.md | Visual representation of the borrowing process |

---

## Existing Limitations

- The application calculates fines but does not process financial payments.
- Concurrent access by multiple users is not supported.
- User interaction is limited to a console-based interface.
- The CSV storage mechanism does not support multi-line field values.

---

## Future Development Opportunities

The following improvements could extend the capabilities of the application:

- Introduce a graphical or web-based user interface.
- Implement user authentication and role-based permissions.
- Add book reservation and waiting-list functionality.
- Provide automated overdue reminders through email.
- Generate downloadable PDF and Excel reports.
- Introduce advanced searching, sorting and pagination.
- Replace CSV storage with a relational database.

---

## Conclusion

The Library Management System demonstrates the practical application of Java programming, object-oriented design, automated testing and persistent data management. Its modular architecture provides a foundation for managing essential library operations while supporting future development and functional expansion.
