package com.sms.db;

import com.sms.model.Student;

import java.sql.*;

/**
 * DatabaseHelper handles all JDBC interactions with the MySQL database.
 * Uses PreparedStatements to prevent SQL injection.
 */
public class DatabaseHelper {

    // ── Connection Details (update before running) ────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/student_db?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER     = "sms_user";
    private static final String PASSWORD = "YOUR_DATABASE_PASSWORD";   // ← CHANGE THIS

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ── CREATE ────────────────────────────────────────────────────────────────
    public String addStudent(Student s) {
        String sql = "INSERT INTO students (name, roll_number, department, semester, marks) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getRollNumber());
            ps.setString(3, s.getDepartment());
            ps.setInt(4, s.getSemester());
            ps.setDouble(5, s.getMarks());
            ps.executeUpdate();
            return "SUCCESS|Student added successfully.";

        } catch (SQLIntegrityConstraintViolationException e) {
            return "ERROR|Roll number already exists.";
        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────
    /**
     * Returns all students serialised as: DATA|rec1;;rec2;;rec3
     * Each record: id|name|roll|dept|sem|marks
     */
    public String getAllStudents() {
        StringBuilder sb  = new StringBuilder();
        String        sql = "SELECT * FROM students ORDER BY id";

        try (Connection conn = getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            while (rs.next()) {
                if (sb.length() > 0) sb.append(";;");
                sb.append(rs.getInt("id")).append("|")
                  .append(rs.getString("name")).append("|")
                  .append(rs.getString("roll_number")).append("|")
                  .append(rs.getString("department")).append("|")
                  .append(rs.getInt("semester")).append("|")
                  .append(rs.getDouble("marks"));
            }
            return "DATA|" + sb.toString();

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // ── READ ONE ──────────────────────────────────────────────────────────────
    public String getStudentByRoll(String roll) {
        String sql = "SELECT * FROM students WHERE roll_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String record = rs.getInt("id")             + "|"
                              + rs.getString("name")        + "|"
                              + rs.getString("roll_number") + "|"
                              + rs.getString("department")  + "|"
                              + rs.getInt("semester")       + "|"
                              + rs.getDouble("marks");
                return "DATA|" + record;
            }
            return "ERROR|No student found with that roll number.";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    public String updateStudent(Student s) {
        String sql = "UPDATE students SET name=?, department=?, semester=?, marks=? "
                   + "WHERE roll_number=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getDepartment());
            ps.setInt(3, s.getSemester());
            ps.setDouble(4, s.getMarks());
            ps.setString(5, s.getRollNumber());

            int rows = ps.executeUpdate();
            return rows > 0 ? "SUCCESS|Student updated successfully."
                            : "ERROR|No student found with that roll number.";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    public String deleteStudent(String roll) {
        String sql = "DELETE FROM students WHERE roll_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roll);
            int rows = ps.executeUpdate();
            return rows > 0 ? "SUCCESS|Student deleted successfully."
                            : "ERROR|No student found with that roll number.";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }
}
