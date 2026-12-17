
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentData {

    // Add a new student to MySQL
    public boolean addStudent(Student student) throws SQLException {

        String sql = "INSERT INTO students (student_id, name, email) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, student.getId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());

            return ps.executeUpdate() == 1;
        }
    }

    // Search a student using ID
    public Student findById(int id) throws SQLException {

        String sql = "SELECT student_id, name, email FROM students WHERE student_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email")
                    );
                }
            }
        }

        return null;
    }

    // Display all students
    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT student_id, name, email FROM students ORDER BY student_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email")
                );

                students.add(student);
            }
        }

        return students;
    }
}
