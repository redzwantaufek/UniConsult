<p align="center">
  <img src="src/main/webapp/images/UniConsult_Logo_5.jpeg" alt="UniConsult Logo" width="84" />
</p>

<h1 align="center">UniConsult</h1>

<p align="center">
  <strong>University Consultation & FYP Supervision Portal</strong><br />
  A role-based Java web application for managing Final Year Project (FYP) supervision, consultation slot bookings, and task progress tracking.
</p>

---

## Overview

**UniConsult** streamlines FYP coordination between **Students**, **Lecturers (Supervisors)**, and **Administrators** inside a single MVC web application backed by MySQL/MariaDB. Built with **Jakarta Servlets, JSP, JSTL, and Chart.js**, it replaces manual appointment scheduling and scattered progress tracking with structured workflows and live database-driven dashboards.

### Key Features

#### Student Portal
* **Dashboard & Analytics:** View assigned supervisor, approved bookings count, completed task ratio, upcoming consultation details, and a Chart.js **doughnut chart** tracking FYP tasks (`Pending`, `In Progress`, `Completed`, `Verified`).
* **Consultation Booking:** Browse and filter available supervisor slots, request consultations with discussion topics, track approval status, and cancel pending requests.
* **FYP Task Progress:** Full CRUD task tracking with target dates, statuses, external submission links (e.g., Google Drive / GitHub links), and supervisor feedback viewing.
* **Supervisor Directory:** View the assigned lecturer's office number, contact details, and online meeting link.

#### Lecturer Portal
* **Dashboard & Analytics:** Monitor supervised students, pending booking requests, active student tasks, upcoming approved consultations, and a Chart.js **stacked horizontal bar chart** breaking down each supervisee's task status side by side.
* **Supervisee Management:** Search and manage assigned FYP students and project titles.
* **Consultation Timetable:** Create, filter, edit, and delete `Physical` or `Online` consultation slots (`AVAILABLE` / `BOOKED`), and approve or reject booking requests with remarks.
* **Task Review & Feedback:** Inspect student tasks and submission links, leave supervisor comments (`SV_Comment`), and mark completed work as `VERIFIED`.
* **Profile Management:** Maintain office location, contact number, and online meeting link.

#### Admin Portal
* **Dashboard & Analytics:** System-wide KPI counters, a **System Bookings by Status** doughnut chart, a **User Accounts Breakdown** bar chart, and a **Recent Account Activity** log (latest 5 events).
* **Account Management:** Full CRUD management for **Lecturer**, **Student**, and **Admin** accounts with unique Staff ID, Matric ID, and email constraints.

---

## Screenshots

> Add your captured screenshots under `docs/screenshots/` using the filenames below.

| Login | Student Dashboard |
| :---: | :---: |
| ![Login](docs/screenshots/login.png) | ![Student Dashboard](docs/screenshots/student-dashboard.png) |

| Lecturer Dashboard | Admin Dashboard |
| :---: | :---: |
| ![Lecturer Dashboard](docs/screenshots/lecturer-dashboard.png) | ![Admin Dashboard](docs/screenshots/admin-dashboard.png) |

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language / Runtime** | Java (`JavaSE-25`) |
| **Web Server / Spec** | Apache Tomcat v11.0 (Jakarta Servlet 6.0, JSP, JSTL) |
| **Database** | MySQL / MariaDB (`10.4.32-MariaDB` via XAMPP) |
| **Frontend** | HTML5, CSS3 (`style.css`), JSP/JSTL, Chart.js (jsDelivr CDN) |
| **Architecture** | 3-Tier / MVC (`uni.controller`, `uni.dao`, `uni.model`, `uni.db`) |
| **IDE** | Eclipse IDE for Enterprise Java and Web Developers |

---

## Project Structure

```text
UniConsult/
├── database/
│   └── uniconsult.sql                # 6-table schema and seed data dump
├── docs/
│   └── screenshots/                  # Dashboard & UI preview images
├── src/
│   └── main/
│       ├── java/
│       │   └── uni/
│       │       ├── controller/       # Auth, Dashboard, Admin, Lecturer, Student,
│       │       │                     # Appointment, StudentAppointment, Task Controllers
│       │       ├── dao/              # JDBC data access layer (AdminDAO, LecturerDAO,
│       │       │                     # StudentDAO, StudentAppointmentDAO, TaskDAO, etc.)
│       │       ├── db/
│       │       │   └── DBConnection.java
│       │       └── model/            # Entity/JavaBean classes (e.g., StudentFyp, Task)
│       └── webapp/
│           ├── images/
│           │   └── UniConsult_Logo_5.jpeg
│           ├── WEB-INF/
│           │   ├── lib/              # MySQL Connector/J & Jakarta JSTL JARs
│           │   └── web.xml
│           ├── admin_dashboard.jsp
│           ├── lecturer_dashboard.jsp
│           ├── student_dashboard.jsp
│           ├── student_lecturer_info.jsp
│           └── style.css
├── .classpath
├── .gitignore
├── .project
└── README.md
```

---

## Database Schema

The `uniconsult` database uses **6 normalized InnoDB tables** with foreign-key integrity:

| Table | Primary Key | Purpose |
| :--- | :--- | :--- |
| `admin` | `AdminID` | Administrator accounts (`Staff_Id`, email, salted password hash, status) |
| `lecturer` | `LecturerID` | Supervisor accounts, office room, phone number, and meeting link |
| `student_fyp` | `StudentMatric` | FYP student accounts, assigned `LecturerID` (`ON DELETE SET NULL`), and FYP title |
| `appointment` | `AppointmentID` | Lecturer consultation slots (date, start/end time, `Physical`/`Online`, `AVAILABLE`/`BOOKED`) |
| `student_appointment` | `StudentAppointmentID` | Student booking requests, discussion topic, status (`PENDING`/`APPROVED`/`REJECTED`/`CANCELLED`), and remarks |
| `task` | `TaskID` | Student FYP tasks, external `Submission_Link`, status (`PENDING`/`IN PROGRESS`/`COMPLETED`/`VERIFIED`), target date, and `SV_Comment` |

---

## Local Setup Guide

### Prerequisites
* **JDK 25** (`JavaSE-25`) — if you run JDK 17/21, update the JRE System Library in Eclipse **Build Path**.
* **Apache Tomcat v11.0** configured in Eclipse.
* **XAMPP** (MySQL/MariaDB + phpMyAdmin) or a standalone MySQL/MariaDB server.
* **Eclipse IDE for Enterprise Java and Web Developers**.
* Internet access for loading **Chart.js** from `cdn.jsdelivr.net`.

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone [https://github.com/redzwantaufek/UniConsult.git](https://github.com/redzwantaufek/UniConsult.git)
   ```

2. **Import the database**
   * Start **Apache** and **MySQL** in XAMPP.
   * Open **phpMyAdmin** (`http://localhost/phpmyadmin`).
   * Create a new database named **`uniconsult`**.
   * Select `uniconsult`, open the **Import** tab, choose `database/uniconsult.sql`, and click **Import**.

3. **Verify database credentials**
   * Open `src/main/java/uni/db/DBConnection.java` and confirm these values match your local MySQL setup:
```java
private static final String URL = "jdbc:mysql://localhost/uniconsult";
private static final String USER = "root";
private static final String PASSWORD = "";
```

4. **Import into Eclipse**
   * Go to **File → Import → General → Existing Projects into Workspace**.
   * Select the cloned `UniConsult` folder and click **Finish**.
   * Confirm **Apache Tomcat v11.0** is targeted under **Project Properties → Targeted Runtimes**.
   * Confirm `src/main/webapp/WEB-INF/lib/` contains your MySQL JDBC driver and Jakarta JSTL JARs.

5. **Run the application**
   * Right-click the `UniConsult` project → **Run As → Run on Server** → select **Tomcat v11.0 Server at localhost**.
   * Open `http://localhost:8080/UniConsult/` in your browser.

---

## Demo Accounts (Local Testing Only)

The seeded accounts in `database/uniconsult.sql` use salted password hashes. Use these credentials strictly for local testing after importing the SQL dump:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `Admin1@gmail.com` | `123456` |
| **Lecturer** | `ali@gmail.com` | `123456` |
| **Student** | `Abu@gmail.com` | `123456` |

*(Change these passwords before deploying outside a local machine.)*

---

## Security & Design Highlights

* **Role-Based Access Control (RBAC):** Session checks guard every dashboard and controller endpoint by role (`ADMIN`, `LECTURER`, `STUDENT`), preventing unauthorized cross-role access.
* **Cache Control:** Protected dashboards send `no-store, no-cache, must-revalidate` headers to prevent stale pages after logout.
* **SQL Injection Protection:** Database queries use parameterized `PreparedStatement` calls across the DAO layer.
* **Output Escaping:** JSTL `<c:out>` escapes rendered HTML values, and dynamic Chart.js student labels are sanitized with `escapeJs(...)` in `TaskDAO.java`.
* **Slot Integrity:** Booking statuses lock consultation slots between `AVAILABLE` and `BOOKED` to prevent double-booking.

---

## Author

**Muhammad Redzwan bin Md Taufek**  
Bachelor of Computer Science (Hons), Universiti Teknologi MARA (UiTM) Kampus Jasin, Melaka  
GitHub: [@redzwantaufek](https://github.com/redzwantaufek)

*Built as an academic Software Engineering & Enterprise Web Programming coursework project.*
