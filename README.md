# Multithreaded Network-Based Student Management System

*A robust, multithreaded client-server desktop application built in Java. It features a responsive Swing GUI, concurrent network socket handling via an `ExecutorService` thread pool, and a JDBC-backed MySQL database.*

## Overview

This project is a desktop-based Student Management System built using Java. It follows a client-server architecture where multiple clients can simultaneously connect to a central server over TCP sockets. The application provides a Swing-based graphical user interface for managing student records, while the backend handles concurrent client connections and persists data using MySQL through JDBC.

The project demonstrates practical concepts in networking, multithreading, database integration, and object-oriented software design.

---

## Features

* Client-server architecture using Java Sockets
* Responsive Java Swing graphical interface
* Concurrent client handling with `ExecutorService`
* CRUD operations for student records
* MySQL database integration using JDBC
* Modular, object-oriented project structure
* Automated build script for compilation

---

## Tech Stack

* Java
* Java Swing
* Java Sockets (TCP)
* ExecutorService
* JDBC
* MySQL
* Bash

---

## Project Structure

```text
.
├── build.sh
├── lib/
│   └── mysql-connector-j.jar
├── src/
│   └── com/
│       └── sms/
│           ├── database/
│           ├── gui/
│           ├── model/
│           └── server/
└── bin/
```

---

## Key Concepts Demonstrated

| Concept                     | Implementation                                                      |
| --------------------------- | ------------------------------------------------------------------- |
| Client-Server Networking    | Socket communication between client GUI and server                  |
| Multithreading              | `ExecutorService` thread pool manages concurrent client connections |
| GUI Development             | Java Swing desktop interface                                        |
| Database Connectivity       | JDBC integration with MySQL                                         |
| Object-Oriented Programming | Modular package structure with encapsulated models and services     |
| Data Persistence            | CRUD operations using SQL                                           |
| Build Automation            | `build.sh` automates project compilation                            |

---

## Prerequisites

* Java JDK 17 (or compatible version)
* MySQL Server
* MySQL Connector/J
* Linux/macOS terminal (or Git Bash on Windows)

---

## Database Setup

Before running the application, ensure that MySQL is configured correctly.

### 1. Verify the Database Exists

Log into MySQL:

```bash
mysql -u root -p
```

List all databases:

```sql
SHOW DATABASES;
```

If `student_db` does not exist, create it:

```sql
CREATE DATABASE student_db;
USE student_db;
```

---

### 2. Create the Required User

The application connects using the following credentials by default:

```java
private static final String USER = "sms_user";
private static final String PASSWORD = "password123";
```

Verify that the user exists:

```sql
SELECT User, Host FROM mysql.user;
```

If `sms_user` is not listed, create it and grant the required permissions:

```sql
CREATE USER 'sms_user'@'localhost' IDENTIFIED BY 'password123';

GRANT ALL PRIVILEGES ON student_db.* TO 'sms_user'@'localhost';

FLUSH PRIVILEGES;
```

---

### 3. Create the Students Table

Run the following SQL inside the `student_db` database:

```sql
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    roll_number VARCHAR(50) UNIQUE NOT NULL,
    department VARCHAR(100),
    semester INT,
    marks DOUBLE
);
```

---

### 4. Update Database Credentials (Optional)

If you choose a different username, password, or database name, update the connection details in:

```text
src/com/sms/db/DatabaseHelper.java
```

```java
private static final String URL =
    "jdbc:mysql://localhost:3306/student_db?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
private static final String USER = "sms_user";
private static final String PASSWORD = "password123";
```

> **Security Note:** Never commit your personal database credentials to a public repository. Replace the placeholder values with your own locally, or consider loading them from environment variables or a configuration file in production.

---

## Compile & Run

A shell script is included to automate the build process and link the MySQL connector.

### 1. Build the Project

Open your terminal at the project root and run:

```bash
chmod +x build.sh
./build.sh
```

### 2. Run the Server

In your first terminal, start the backend:

```bash
java -cp "bin:lib/*" com.sms.server.StudentServer
```

### 3. Run the Client UI

In a second terminal, launch the graphical interface. You can open multiple client instances simultaneously to test concurrent connections.

```bash
java -cp "bin:lib/*" com.sms.gui.StudentManagementGUI
```

---

## Architecture

```text
+-------------------+
|  Swing Client GUI |
+---------+---------+
          |
          | TCP Socket
          |
+---------v---------+
| Student Server    |
| ExecutorService   |
+---------+---------+
          |
          | JDBC
          |
+---------v---------+
|     MySQL DB      |
+-------------------+
```

---
