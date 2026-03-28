# Student Enrolment System
Admin: username = admin, password = admin123
Student:  username = student1, password = student123 

## Overview
The **Student Enrolment System** is a comprehensive Java-based application built using a **Client-Server architecture**.  
It enables students to register, browse available courses, and submit enrolment requests, while administrators can manage students, courses, and approve or reject enrolment applications.

---

## Features

### Student Functions
- **Registration** – Create a student account with personal information  
- **Course Browsing** – View all available courses  
- **Enrolment Management**  
  - Submit requests to enrol in courses  
  - View approved and pending enrolments  
  - Cancel existing enrolments  

### Administrator Functions
- **Student Management** – Add, view, update, and delete student records  
- **Course Management** – Create, update, and remove course details  
- **Enrolment Management**  
  - Approve or reject student enrolment requests  
  - View enrolments by course or student  
  - Remove enrolments from the system  
- **User Management** – Manage users and assign roles  

---

## Technology Stack

| Component | Technology Used |
|------------|----------------|
| **Backend** | Java (Socket Programming) |
| **Frontend** | Java Swing (Graphical User Interface) |
| **Database** | Apache Derby |
| **Architecture** | Client-Server Model |

---

## Prerequisites
- Java **JDK 8** or later  
- Apache **Derby Database**  
- Network access for communication between client and server  

---

## Installation and Setup

### 1. Database Initialization
Run the setup script to create all required tables:
```bash
java za.ac.mycput.studentenrolmentsystem.setup.DatabaseSetup
