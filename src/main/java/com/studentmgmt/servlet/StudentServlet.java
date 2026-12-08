package com.studentmgmt.servlet;

import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Front controller Servlet for all Student Management operations (MVC Controller).
 * Uses Post-Redirect-Get (PRG) for state-changing actions to avoid duplicate form submissions.
 */
@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/student-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/student-form.jsp";
    private static final String PG_UNIQUE_VIOLATION = "23505";

    private StudentDAO studentDAO;

    @Override
    public void init() {
        this.studentDAO = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "new" -> showNewForm(request, response);
                case "edit" -> showEditForm(request, response);
                default -> listStudents(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error while processing GET request.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("delete".equals(action)) {
                deleteStudent(request, response);
            } else {
                saveStudent(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error while processing POST request.", e);
        }
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        moveFlashToRequest(request);

        String query = request.getParameter("q");
        List<Student> students;
        if (query != null && !query.isBlank()) {
            students = studentDAO.searchStudents(query);
            request.setAttribute("searchQuery", query.trim());
        } else {
            students = studentDAO.getAllStudents();
        }

        request.setAttribute("students", students);
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlash(request, "flashError", "Invalid student ID.");
            response.sendRedirect(request.getContextPath() + "/students");
            return;
        }

        Optional<Student> studentOpt = studentDAO.getStudentById(id);
        if (studentOpt.isEmpty()) {
            setFlash(request, "flashError", "Student not found.");
            response.sendRedirect(request.getContextPath() + "/students");
            return;
        }

        request.setAttribute("student", studentOpt.get());
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void saveStudent(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = parsePositiveInt(request.getParameter("id"));
        String rollNumber = trimOrEmpty(request.getParameter("rollNumber"));
        String fullName = trimOrEmpty(request.getParameter("fullName"));
        String email = trimOrEmpty(request.getParameter("email"));
        String department = trimOrEmpty(request.getParameter("department"));
        String yearRaw = trimOrEmpty(request.getParameter("yearOfStudy"));
        String gpaRaw = trimOrEmpty(request.getParameter("gpa"));

        Student student = new Student();
        if (id != null) {
            student.setId(id);
        }
        student.setRollNumber(rollNumber);
        student.setFullName(fullName);
        student.setEmail(email);
        student.setDepartment(department);

        String validationError = validateAndPopulateNumericFields(student, yearRaw, gpaRaw);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.setAttribute("student", student);
            request.getRequestDispatcher(FORM_VIEW).forward(request, response);
            return;
        }

        try {
            if (id == null) {
                studentDAO.addStudent(student);
                setFlash(request, "flashSuccess", "Student \"" + fullName + "\" added successfully.");
            } else {
                boolean updated = studentDAO.updateStudent(student);
                setFlash(request, updated ? "flashSuccess" : "flashError",
                        updated ? "Student \"" + fullName + "\" updated successfully." : "Student not found.");
            }
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (SQLException e) {
            if (PG_UNIQUE_VIOLATION.equals(e.getSQLState())) {
                request.setAttribute("errorMessage", "A student with that roll number or email already exists.");
                request.setAttribute("student", student);
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }
            throw e;
        }
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlash(request, "flashError", "Invalid student ID for deletion.");
        } else {
            boolean deleted = studentDAO.deleteStudent(id);
            setFlash(request, deleted ? "flashSuccess" : "flashError",
                    deleted ? "Student deleted successfully." : "Student not found.");
        }
        response.sendRedirect(request.getContextPath() + "/students");
    }

    private String validateAndPopulateNumericFields(Student student, String yearRaw, String gpaRaw) {
        if (student.getRollNumber().isEmpty() || student.getFullName().isEmpty()
                || student.getEmail().isEmpty() || student.getDepartment().isEmpty()) {
            return "Roll number, full name, email, and department are required.";
        }
        if (!student.getEmail().contains("@")) {
            return "Please enter a valid email address.";
        }

        try {
            int year = Integer.parseInt(yearRaw);
            if (year < 1 || year > 4) {
                return "Year of study must be between 1 and 4.";
            }
            student.setYearOfStudy(year);
        } catch (NumberFormatException e) {
            return "Year of study must be a whole number between 1 and 4.";
        }

        try {
            BigDecimal gpa = new BigDecimal(gpaRaw);
            if (gpa.compareTo(BigDecimal.ZERO) < 0 || gpa.compareTo(new BigDecimal("10.00")) > 0) {
                return "GPA must be between 0.00 and 10.00.";
            }
            student.setGpa(gpa);
        } catch (NumberFormatException e) {
            return "GPA must be a valid decimal number (e.g., 8.50).";
        }
        return null;
    }

    private Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private void setFlash(HttpServletRequest request, String key, String message) {
        request.getSession().setAttribute(key, message);
    }

    private void moveFlashToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        for (String key : new String[]{"flashSuccess", "flashError"}) {
            Object value = session.getAttribute(key);
            if (value != null) {
                request.setAttribute(key, value);
                session.removeAttribute(key);
            }
        }
    }
}
