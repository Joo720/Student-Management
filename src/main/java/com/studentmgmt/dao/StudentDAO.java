package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) handling all JDBC operations for Student records.
 * Every query uses PreparedStatement to prevent SQL injection and try-with-resources to avoid leaks.
 */
public class StudentDAO {

    private static final String SELECT_BASE =
            "SELECT id, roll_number, full_name, email, department, year_of_study, gpa, created_at FROM students";

    private static final String SELECT_ALL_SQL =
            SELECT_BASE + " ORDER BY id DESC";

    private static final String SEARCH_SQL =
            SELECT_BASE + " WHERE roll_number ILIKE ? OR full_name ILIKE ? OR email ILIKE ? OR department ILIKE ? " +
            "ORDER BY id DESC";

    private static final String SELECT_BY_ID_SQL =
            SELECT_BASE + " WHERE id = ?";

    private static final String INSERT_SQL =
            "INSERT INTO students (roll_number, full_name, email, department, year_of_study, gpa) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE students SET roll_number = ?, full_name = ?, email = ?, " +
            "department = ?, year_of_study = ?, gpa = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM students WHERE id = ?";

    /**
     * Returns all students ordered newest first.
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        }
        return students;
    }

    /**
     * Searches students across roll number, name, email, or department (case-insensitive).
     */
    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> students = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRowToStudent(rs));
                }
            }
        }
        return students;
    }

    /**
     * Fetches a single student by primary key ID.
     */
    public Optional<Student> getStudentById(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Inserts a new student record into PostgreSQL.
     */
    public boolean addStudent(Student student) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            setStudentParameters(ps, student);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates an existing student identified by student.getId().
     */
    public boolean updateStudent(Student student) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            setStudentParameters(ps, student);
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a student by primary key ID.
     */
    public boolean deleteStudent(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void setStudentParameters(PreparedStatement ps, Student student) throws SQLException {
        ps.setString(1, student.getRollNumber());
        ps.setString(2, student.getFullName());
        ps.setString(3, student.getEmail());
        ps.setString(4, student.getDepartment());
        ps.setInt(5, student.getYearOfStudy());
        ps.setBigDecimal(6, student.getGpa());
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        Timestamp createdTs = rs.getTimestamp("created_at");
        return new Student(
                rs.getInt("id"),
                rs.getString("roll_number"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getInt("year_of_study"),
                rs.getBigDecimal("gpa"),
                createdTs != null ? createdTs.toLocalDateTime() : null
        );
    }
}
