# TL Fusion Gymnastics Management System

A responsive web-based management system built with **Java 21 Servlets**, **JSP/JSTL**, **JDBC**, **MySQL**, **Apache Maven**, and **Bootstrap 5** following the **MVC** architecture.

## Features

- **Authentication & Role-Based Access Control**: BCrypt password hashing, HTTP session management, `ADMIN` and `COACH` roles, and password changes.
- **Dashboard**: Role-aware summary cards, upcoming sessions, expiring memberships, and recent activity logs.
- **Gymnast Management**: Add, edit, view profiles, deactivate, search, and filter gymnasts.
- **Coach Management**: Add, edit, view profiles, deactivate, and link to user accounts.
- **Training Group Management**: Create/edit/deactivate groups, set max capacity, assign/remove gymnasts and coaches.
- **Training Schedule Management**: Schedule sessions, daily and weekly views, cancel/complete sessions, and coach scheduling conflict detection.
- **Attendance Management**: Record `Present`/`Absent` attendance per session, view history, and view attendance rate summaries.
- **Membership Management**: Register memberships, filter Active/Expired/Expiring Soon (30 days), and update statuses.
- **Reports & Analytics**: Gymnast, coach, training group, attendance, membership, and monthly registration reports with **PDF** (OpenPDF) and **CSV** export.
- **System Settings**: Manage user accounts/roles, update centre information, and view audit activity logs.

## Technology Stack

- **Backend**: Java 21, Java Servlets 4.0, JSP, JSTL 1.2, JDBC
- **Database**: MySQL 8+
- **Frontend**: HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons
- **Build & Server**: Apache Maven, Apache Tomcat 9.x (required for `javax.servlet`)
- **Libraries**: `mysql-connector-j`, `jbcrypt`, `openpdf`, `gson`

## Setup & Installation (Windows PowerShell)

### 1. Prerequisites
- **Java 21 JDK** (with `JAVA_HOME` set)
- **MySQL Server 8+** (running)
- **Apache Maven 3.9+**
- **Apache Tomcat 9.x** (note: Tomcat 10/11 use `jakarta.servlet` and are not compatible with Servlets 4.0)

### 2. Database Setup
Run the database script in MySQL Workbench or CLI:
```bash
mysql -u root -p < database/schema.sql
```
This creates the `gymnastics_centre` database, all 11 tables, and sample fictional records.

### 3. Configure Database Credentials
Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and update it with your MySQL username and password:
```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/gymnastics_centre?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_mysql_password
```

For cloud/Docker hosting (such as Render with Aiven MySQL), set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables instead of `db.properties`.

### 4. Build the WAR File
```powershell
mvn clean package
```
This generates `target/gymnastics-centre.war`.

### 5. Deploy to Apache Tomcat 9
1. Copy `target/gymnastics-centre.war` into your Tomcat `webapps/` folder.
2. Ensure `JAVA_HOME` and `CATALINA_HOME` are set, then start Tomcat (`bin/startup.bat`).
3. Open your browser and navigate to:
   ```
   http://localhost:8080/gymnastics-centre/
   ```

## Demo Accounts

All accounts seeded by `database/schema.sql` use BCrypt-hashed passwords:

| Username | Password | Role | Name |
|----------|----------|------|------|
| `admin` | `admin123` | `ADMIN` | System Administrator |
| `thabitha` | `admin123` | `ADMIN` | Thabitha Muduvhadzi |
| `jane.louw` | `coach123` | `COACH` | Jane Louw |
| `andries.pitsi` | `coach456` | `COACH` | Andries Pitsi |

## Pushing to GitHub

`src/main/resources/db.properties` is listed in `.gitignore` so local database credentials are never committed.
```bash
git init
git add .
git commit -m "Initial commit: TL Fusion Gymnastics Management System"
git branch -M main
git remote add origin https://github.com/ThabithaMuduvhadzi/FusionGymnastics.git
git push -u origin main
```
