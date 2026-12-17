# Student Management System – Java

A Java-based, console-driven **Student Management System** developed using **Java 17 or newer** for the B202 Advanced Programming module at Gisma University of Applied Sciences.

This project illustrates the practical implementation of the four core Object-Oriented Programming (OOP) concepts: Encapsulation, Inheritance, Polymorphism and Abstraction. It follows a structured, multi-layered design and uses local file handling to retain student information between application sessions.

---

## Table of Contents

1. Project Overview
2. Application Objectives
3. Main Features
4. OOP Concepts Implemented
5. Technologies and Tools
6. Java Requirements
7. Directory Structure
8. Installation Guide
9. Compiling the Application
10. Running the Application
11. How to Use the System
12. Data Storage Mechanism
13. Input Validation and Error Management
14. Testing Procedure
15. Current Limitations

---

## 1. Project Overview

The Student Management System is an independent Java application designed to help administrators maintain and organise student registration information through a command-line interface.

Student records are saved locally in the `data/students.txt` file through Java File I/O operations. This allows information to remain available even after the application has been closed and reopened.

The project operates without requiring a database server, graphical interface or third-party development framework.

---

## 2. Application Objectives

The main goals of developing this application are:

- Develop a working system for managing student information.
- Demonstrate the practical use of all four OOP fundamentals.
- Provide complete CRUD functionality for student records.
- Maintain student information through permanent file storage.
- Load existing records automatically whenever the program starts.
- Apply appropriate validation to user-provided information.
- Manage invalid inputs and runtime errors without unexpectedly closing the application.
- Ensure that each student has a unique identification number.
- Separate the source code into organised packages based on their individual responsibilities.

---

## 3. Main Features

The application provides the following functionality:

| Functionality | Explanation |
|---|---|
| **Student Registration** | Allows administrators to create new student records after checking the entered information. |
| **Display Student Records** | Presents all available student information in an organised table. |
| **Student Search** | Locates an individual student using their unique ID without considering letter case. |
| **Modify Student Information** | Enables existing student details to be changed while keeping the original student ID fixed. |
| **Remove Student Records** | Deletes a selected student after receiving confirmation from the user. |
| **Statistical Information** | Calculates the student count, average age, minimum and maximum age, and course distribution. |
| **Permanent Data Saving** | Automatically records modifications in `data/students.txt`. |
| **Protected File Updating** | Uses an atomic file replacement approach to minimise the possibility of data corruption. |
| **Invalid Record Management** | Identifies incorrectly formatted file entries, skips them and continues loading other valid records. |

---

## 4. OOP Concepts Implemented

The project applies the four fundamental object-oriented programming principles through its class structure and implementation.

### 4.1 Encapsulation

Encapsulation is implemented by restricting direct access to class attributes.

- Variables declared inside the `Person` and `Student` classes use the `private` access modifier.
- Public getter and setter methods provide controlled access to the required information.
- The `studentId` attribute can only be retrieved through its getter method.
- No setter is provided for `studentId`, ensuring that its value remains unchanged after the object has been created.

### 4.2 Inheritance

The application uses inheritance to avoid repeating common attributes across different classes.

- `Person` acts as an abstract parent class containing shared information such as `firstName`, `lastName`, `age` and `contactNumber`.
- `Student` inherits from `Person` using the `extends` keyword.
- The Student class introduces additional attributes, including `studentId`, `email`, `course` and `enrollmentDate`.

This arrangement creates a clear relationship between the general person entity and the more specialised student entity.

### 4.3 Polymorphism

Polymorphism is demonstrated through method overriding and parent-class references.

- The abstract `Person` class declares a method named `displayDetails()`.
- The `Student` class provides its own implementation of this method.
- `ConsoleMenu.displayStudentViaPersonRef()` accesses a Student object through a Person reference and invokes the overridden method.

This demonstrates runtime polymorphism, where the method implementation is determined by the actual object type.

### 4.4 Abstraction

Abstraction is achieved by defining essential operations separately from their internal implementation.

- `StudentRepository` provides an interface containing the required data-management operations: `save`, `findById`, `findAll`, `update`, `delete` and `existsById`.
- `StudentFileRepository` implements the interface and handles the actual file-related operations.
- `StudentService` communicates through the repository interface rather than depending directly on its implementation.
- The `Person` class is also abstract, meaning that objects cannot be created directly from it.

This approach follows the Dependency Inversion Principle and makes the application easier to maintain.

### Additional Object-Oriented Techniques

Other programming concepts used throughout the project include:

- Constructor overloading through protected constructors in `Person`.
- Method overriding in `displayDetails()` and `toString()`.
- Composition through the relationship between `ConsoleMenu`, `StudentService` and `InputHandler`.
- Static helper methods implemented in `StudentValidator`.
- Use of the `final` keyword for constants and the immutable student ID.
- Appropriate application of `private`, `protected` and `public` access modifiers.
- A custom `StudentNotFoundException` class derived from `RuntimeException`.

---

## 5. Technologies and Tools

The following Java technologies and development tools are used:

| Technology | Application |
|---|---|
| Java 17+ | Main programming language used to build the system. |
| Java File I/O | Reading and writing student information to local files. |
| Java Collections (`ArrayList`, `Map`) | Organising and managing records in memory. |
| `java.time.LocalDate` | Working with dates in a structured format. |
| `java.nio.file.*` | Performing file operations and safe file replacement. |
| `java.util.regex` | Checking user input against defined patterns. |
| Git and GitHub | Managing source code versions and repository history. |

The implementation relies entirely on built-in Java functionality. It does not require external packages, database systems or graphical development libraries.

---

## 6. Java Requirements

To compile and execute the application, the following environment is required:

- **Minimum Java version:** Java 17
- **Tested environment:** OpenJDK 23 (Amazon Corretto 23.0.2)

---

## 7. Directory Structure

The project is organised into separate folders to keep the application code, stored information and testing files properly structured.

```text
StudentManagementSystem/
│
├── src/
│   ├── Main.java
│   │
│   ├── model/
│   │   ├── Person.java
│   │   └── Student.java
│   │
│   ├── service/
│   │   └── StudentService.java
│   │
│   ├── repository/
│   │   ├── StudentRepository.java
│   │   └── StudentFileRepository.java
│   │
│   ├── validation/
│   │   └── StudentValidator.java
│   │
│   ├── ui/
│   │   ├── ConsoleMenu.java
│   │   └── InputHandler.java
│   │
│   └── exception/
│       └── StudentNotFoundException.java
│
├── data/
│   └── students.txt
│
├── tests/
│   └── StudentManagementSystemTest.java
│
├── screenshots/
│
├── out/
│
├── README.md
├── .gitignore
└── LICENSE (optional)
```

**Folder and file responsibilities:**

- `model/` contains the classes representing people and students.
- `service/` contains the application's main business operations.
- `repository/` manages access to stored student information.
- `validation/` provides methods for checking entered values.
- `ui/` contains the console menus and input-processing functionality.
- `exception/` contains application-specific exception classes.
- `data/` stores student records in a text file.
- `tests/` contains the manual testing program with 39 test cases.
- `screenshots/` holds application screenshots.
- `out/` stores generated Java class files.

---

## 8. Installation Guide

Follow these steps to prepare the application on your computer.

### Step 1: Check Java Installation

First, confirm that Java 17 or a newer version is available.

```bash
java --version
```

### Step 2: Download the Repository

Clone the project from GitHub using the following commands:

```bash
git clone https://github.com/<your-username>/student-management-system-java.git
cd student-management-system-java
```

### Step 3: Check Project Dependencies

No additional libraries or external build tools need to be installed. The application uses standard Java features.

---

## 9. Compiling the Application

Open a terminal in the main project directory (`StudentManagementSystem/`) before compiling the source files.

### Option 1: Compile Individual Source Files

Execute the following command:

```bash
javac -d out src/model/Person.java src/model/Student.java src/exception/StudentNotFoundException.java src/repository/StudentRepository.java src/repository/StudentFileRepository.java src/validation/StudentValidator.java src/service/StudentService.java src/ui/InputHandler.java src/ui/ConsoleMenu.java src/Main.java
```

### Option 2: Compile All Files Using Windows PowerShell

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -d out $sources
```

### Option 3: Compile Using Linux or macOS

```bash
find src -name "*.java" | xargs javac -d out
```

All compiled `.class` files will be placed inside the `out` directory.

---

## 10. Running the Application

Once compilation has finished successfully, launch the program from the project root using:

```bash
java -cp out Main
```

**Important:** Execute the command from the main project folder. The application uses a relative file location (`data/students.txt`) to access student information, so running it from another directory may prevent the expected file from being located.

---

## 11. How to Use the System

After starting the application, the main menu provides access to the available student-management operations.

### Main Menu

```text
============================================================
  MAIN MENU
------------------------------------------------------------
  1. Add New Student
  2. View All Students
  3. Search Student by ID
  4. Update Student Details
  5. Delete Student
  6. View Student Statistics
  7. Exit Application
============================================================
```

### Registering a New Student

1. Choose menu option `1`.
2. Provide a student ID following the required format, such as `STU1001`.
3. Enter the remaining student information.
4. The application checks each value before accepting the record.
5. If the ID already exists, the system prevents the registration.

### Displaying Student Information

Choose option `2` from the main menu to display the available student records in a structured table.

### Finding a Student

1. Select option `3`.
2. Enter the required student ID.
3. The application searches for the matching record.

The search function ignores uppercase and lowercase differences. For example, entering `stu1001` will also locate `STU1001`.

### Editing Student Information

1. Select option `4`.
2. Enter the ID of the student whose details need to be changed.
3. The current information will be displayed.
4. Press Enter when you want to retain an existing field value.
5. Enter new values for the fields that need updating.

The student ID remains unchanged during this process.

### Removing a Student

1. Select option `5`.
2. Enter the relevant student ID.
3. Review the deletion request.
4. Confirm the operation using `Y` or cancel it using `N`.

The record is removed only after the required confirmation.

### Checking Student Statistics

Select option `6` to access the statistical summary, which includes:

- Overall number of registered students.
- Average student age.
- Lowest recorded age.
- Highest recorded age.
- Distribution of students across courses.

---

## 12. Data Storage Mechanism

The system maintains student information in the `data/students.txt` file. Records are written using a pipe-separated structure.

### Example Stored Records

```text
STU1001|Rahul|Sharma|22|rahul@example.com|Computer Science|9876543210|2026-10-31
STU1002|Priya|Verma|21|priya@example.com|Data Science|9876543211|2026-10-31
```

### Record Structure

Each line follows this format:

```text
studentId|firstName|lastName|age|email|course|contactNumber|enrollmentDate
```

### Operations Performed During Startup

Whenever the application is launched:

1. The program checks whether the `data/` directory exists and creates it if necessary.
2. If `students.txt` is missing, an empty file is generated.
3. Existing valid student entries are read and loaded into memory.
4. Incorrectly structured records are ignored, with a warning generated for those entries.
5. Other valid records continue to load normally.

### Process Used When Saving Changes

Whenever a student is added, modified or removed, the application follows a controlled file-update procedure:

1. The updated student collection is first saved to a temporary file named `students.tmp`.
2. The temporary file replaces the original `students.txt` through an atomic move operation.
3. If the operating system does not support atomic replacement, the application uses a copy-and-delete alternative.
4. If the original data cannot be loaded safely during startup, further write operations are disabled to reduce the risk of losing existing information.

---

## 13. Input Validation and Error Management

The `StudentValidator` class is responsible for checking the information entered by users before it is accepted.

### Validation Requirements

| Field | Accepted Input |
|---|---|
| Student ID | Must not be empty and must follow the `STU` + 4 or more digits format. Each ID must be unique. |
| First Name / Last Name | Only letters, spaces, hyphens and apostrophes are accepted. Length must be between 1 and 50 characters. Names cannot begin with a digit. |
| Age | Must be a whole number between 16 and 100. |
| Email | Must follow a standard email structure, such as `user@domain.tld`. |
| Course | Cannot be empty and must not exceed 100 characters. |
| Contact Number | Must contain between 7 and 15 digits, with an optional leading `+`. |
| Enrollment Date | Must use the `YYYY-MM-DD` format and cannot represent a future date. |

### Exception Management

Different types of errors are handled using appropriate exception mechanisms.

- **`StudentNotFoundException`:** Used when an operation attempts to access a student record that does not exist.
- **`IllegalArgumentException`:** Reports incorrect or unacceptable values entered during data validation.
- **`IOException`:** Handles file-related problems within the repository layer without allowing unexpected file errors to crash the application.
- **Invalid Menu Selections:** Incorrect menu entries, including non-numeric values and numbers outside the available options, are handled while keeping the menu operational.

---

## 14. Testing Procedure

The project includes a standalone testing program containing 39 test cases.

### Step 1: Compile the Test Class

Run the following command from the project directory:

```bash
javac -cp out -d out tests/StudentManagementSystemTest.java
```

### Step 2: Execute the Tests

```bash
java -cp out StudentManagementSystemTest
```

### Expected Test Output

```text
TEST RESULTS: 39 PASSED  |  0 FAILED  |  39 TOTAL
All tests PASSED. The application is ready for submission.
```

### Overview of Test Coverage

The test suite covers the following areas:

| Testing Category | Test References | Number of Cases |
|---|---|---:|
| Input Validation | TC11 – TC16 | 18 |
| Application Functionality | TC01 – TC10 | 10 |
| File Management | TC17 – TC22 | 6 |
| OOP Implementation | OOP-1 – OOP-5 | 5 |
| **Total** | | **39** |

These tests examine the application's validation rules, core operations, file-handling behaviour and implementation of object-oriented concepts.

---

## 15. Current Limitations

Although the application provides the required student-management functionality, certain restrictions remain:

- **Command-Line Interface Only:** The system operates through a text-based menu and does not include a graphical user interface. This follows the intended console-based project requirements.
- **Local File Storage:** Student information is maintained in a text file rather than a database. As a result, simultaneous access by multiple users is not supported.
- **Single Storage File:** All student records are maintained in one file. Handling very large collections could affect performance, although this is not expected to be an issue for normal academic use.
- **Operating System File Support:** Some Windows file systems may not support atomic file replacement. In such situations, the application switches to its alternative copy-and-delete procedure.
- **Standalone Testing Framework:** The test suite uses a manually implemented test runner instead of an external framework such as JUnit 5.
- **Terminal Character Display:** Certain special characters may appear differently on Windows terminals depending on their configured code page. The application uses UTF-8 encoding when working with stored files.

---