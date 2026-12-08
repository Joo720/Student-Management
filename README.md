# Student Management System (Java + Servlet + JSP + HTML + JDBC + PostgreSQL)

A beginner-friendly, interview-ready **MVC web application** built with pure Java web technologies—no Spring Boot or ORM frameworks—so you can clearly see and explain how HTTP requests, Servlets, JSP, JDBC, and PostgreSQL work together.

---

## 1. Project Structure

```text
Student Management JDBC/
├── pom.xml                                             # Maven WAR build + Servlet/JSTL/PostgreSQL dependencies
├── sql/
│   └── schema.sql                                      # PostgreSQL table definition + sample seed data
└── src/
    └── main/
        ├── java/com/studentmgmt/
        │   ├── model/Student.java                      # JavaBean / POJO representing a student row
        │   ├── util/DBConnection.java                  # Loads db.properties and creates JDBC Connections
        │   ├── dao/StudentDAO.java                     # Pure JDBC CRUD + Search using PreparedStatement
        │   └── servlet/StudentServlet.java             # MVC Controller handling GET/POST requests
        ├── resources/
        │   └── db.properties                           # PostgreSQL URL, username, and password
        └── webapp/
            ├── index.jsp                               # Redirects root "/" to "/students"
            ├── css/style.css                           # Clean responsive styling
            └── WEB-INF/
                ├── web.xml                             # Jakarta EE 6.0 deployment descriptor
                └── views/
                    ├── student-list.jsp                # List + Search + Delete UI
                    └── student-form.jsp                # Reusable Add / Edit form UI
```

---

## 2. How MVC Works in This App

```text
Browser ──(GET /students)──▶ StudentServlet (Controller)
                                  │
                                  ▼
                             StudentDAO ──(JDBC / SQL)──▶ PostgreSQL
                                  │
                                  ▼
Browser ◀──(HTML response)── student-list.jsp (View)
```

1. **Browser** sends an HTTP request to `/students`.
2. **`StudentServlet`** (Controller) reads request parameters (`action`, `q`, `id`), validates input, and calls **`StudentDAO`**.
3. **`StudentDAO`** opens a JDBC `Connection` via `DBConnection`, executes a `PreparedStatement` on **PostgreSQL**, and maps `ResultSet` rows into **`Student`** (Model) objects.
4. **`StudentServlet`** attaches data (`request.setAttribute(...)`) and forwards to a JSP inside `WEB-INF/views/` (View) to render HTML.

---

## 3. Prerequisites & Setup

Because this machine did not yet have `java`, `mvn`, or `psql` on `PATH` when the project was created, install these four tools first:

1. **JDK 17** (e.g., Eclipse Temurin 17) — verify with `java -version`
2. **Apache Maven** — verify with `mvn -version`
3. **PostgreSQL** — verify with `psql --version`
4. **Apache Tomcat 10.1+** (Tomcat 10.1+ uses `jakarta.servlet.*`; Tomcat 9 uses older `javax.servlet.*`)

### Step A: Create the PostgreSQL Database & Table

Open `psql` (or pgAdmin) and create the database:

```sql
CREATE DATABASE student_db;
```

Connect to `student_db` and run `sql/schema.sql`:

```bash
psql -U postgres -d student_db -f sql/schema.sql
```

### Step B: Configure Database Credentials

Edit `src/main/resources/db.properties` and set your PostgreSQL password:

```properties
db.url=jdbc:postgresql://localhost:5432/student_db
db.username=postgres
db.password=YOUR_POSTGRES_PASSWORD
```

### Step C: Build the WAR File

From the project root directory, run:

```bash
mvn clean package
```

This creates `target/student-management.war`.

### Step D: Deploy to Apache Tomcat 10.1+

1. Copy `target/student-management.war` into `<TOMCAT_HOME>/webapps/`.
2. Start Tomcat (`<TOMCAT_HOME>/bin/startup.bat` on Windows).
3. Open your browser to:
   `http://localhost:8080/student-management/`

*(Or open the folder in IntelliJ IDEA / Eclipse / VS Code and configure a Tomcat 10.1 Run Configuration.)*

---

## 4. Java Interview Concepts You Can Explain From This Project

| Topic | Where It Appears | What to Say in an Interview |
| :--- | :--- | :--- |
| **MVC Architecture** | `Student.java`, `StudentServlet.java`, `WEB-INF/views/*.jsp` | Model holds data, Controller (`Servlet`) handles routing/validation, View (`JSP`) renders HTML without business logic. |
| **Why JSPs live in `WEB-INF/`** | `src/main/webapp/WEB-INF/views/` | Files inside `WEB-INF` cannot be opened directly via browser URL; users must go through `StudentServlet` first. |
| **`PreparedStatement` vs `Statement`** | `StudentDAO.java` | `PreparedStatement` precompiles SQL and binds parameters safely, preventing **SQL Injection**. |
| **`try-with-resources`** | `DBConnection.java`, `StudentDAO.java` | Automatically closes `Connection`, `PreparedStatement`, and `ResultSet` in reverse order, preventing connection leaks. |
| **Post-Redirect-Get (PRG)** | `StudentServlet.doPost()` | After `INSERT`/`UPDATE`/`DELETE`, the servlet calls `sendRedirect` instead of `forward` so refreshing the browser does not resubmit the form. |
| **`forward` vs `sendRedirect`** | `StudentServlet.java` | `forward` happens server-side (same request, preserves request attributes, URL stays the same). `sendRedirect` tells the browser to make a new `GET` request (new URL, uses session flash attributes). |
| **XSS Prevention in JSP** | `<c:out value="..."/>` | JSTL `<c:out>` escapes HTML special characters (`<`, `>`, `&`) before rendering user input. |
| **`BigDecimal` for GPA** | `Student.java` (`NUMERIC(4,2)`) | Avoids binary floating-point rounding inaccuracies of `double`/`float`. |
| **SQL Exception Handling** | `PG_UNIQUE_VIOLATION = "23505"` | Catches PostgreSQL unique constraint violations (duplicate roll number or email) and shows a friendly validation error. |
