
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IssueData {

    // Issue a book to a student
    public String issueBook(int bookId, int studentId) throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether the book exists and is available
                Book book;

                String bookSql = "SELECT * FROM books WHERE id = ? FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(bookSql)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return "Book not found!";
                        }

                        book = new Book(
                                rs.getInt("id"),
                                rs.getString("title"),
                                rs.getString("author"),
                                rs.getBoolean("issued")
                        );
                    }
                }

                if (book.isIssued()) {
                    con.rollback();
                    return "This book is already issued!";
                }

                // Check whether the student exists
                String studentSql =
                        "SELECT student_id FROM students WHERE student_id = ?";

                try (PreparedStatement ps = con.prepareStatement(studentSql)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return "Student not found!";
                        }
                    }
                }

                // Calculate issue date and due date
                LocalDate issueDate = LocalDate.now();
                LocalDate dueDate = issueDate.plusDays(14);

                // Save issue record
                String issueSql =
                        "INSERT INTO issue_records " +
                                "(book_id, student_id, issue_date, due_date, returned) " +
                                "VALUES (?, ?, ?, ?, false)";

                try (PreparedStatement ps = con.prepareStatement(issueSql)) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, studentId);
                    ps.setDate(3, Date.valueOf(issueDate));
                    ps.setDate(4, Date.valueOf(dueDate));

                    ps.executeUpdate();
                }

                // Update book status
                String updateSql =
                        "UPDATE books SET issued = true WHERE id = ?";

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();

                return "SUCCESS|" + book.getId() + "|" +
                        book.getTitle() + "|" + studentId;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // Return a borrowed book
    public String returnBook(int bookId) throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int issueId = -1;

                String findSql =
                        "SELECT issue_id FROM issue_records " +
                                "WHERE book_id = ? AND returned = false " +
                                "ORDER BY issue_id DESC LIMIT 1 FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(findSql)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            issueId = rs.getInt("issue_id");
                        }
                    }
                }

                if (issueId == -1) {
                    con.rollback();
                    return "No active issue record found!";
                }

                // Update issue record
                String returnSql =
                        "UPDATE issue_records " +
                                "SET returned = true, return_date = ? " +
                                "WHERE issue_id = ?";

                try (PreparedStatement ps = con.prepareStatement(returnSql)) {

                    ps.setDate(1, Date.valueOf(LocalDate.now()));
                    ps.setInt(2, issueId);

                    ps.executeUpdate();
                }

                // Make book available again
                String bookSql =
                        "UPDATE books SET issued = false WHERE id = ?";

                try (PreparedStatement ps = con.prepareStatement(bookSql)) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();

                return "Book returned successfully!";

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // Find books that are due within the next 3 days
    public List<IssueRecord> getReminderRecords() throws SQLException {

        List<IssueRecord> records = new ArrayList<>();

        String sql =
                "SELECT ir.issue_id, ir.issue_date, ir.due_date, ir.returned, " +
                        "b.id AS book_id, b.title, b.author, b.issued, " +
                        "s.student_id, s.name, s.email " +
                        "FROM issue_records ir " +
                        "JOIN books b ON ir.book_id = b.id " +
                        "JOIN students s ON ir.student_id = s.student_id " +
                        "WHERE ir.returned = false " +
                        "AND ir.due_date BETWEEN CURDATE() " +
                        "AND DATE_ADD(CURDATE(), INTERVAL 3 DAY) " +
                        "ORDER BY ir.due_date";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getBoolean("issued")
                );

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email")
                );

                IssueRecord record = new IssueRecord(
                        rs.getInt("issue_id"),
                        book,
                        student,
                        rs.getDate("issue_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate(),
                        rs.getBoolean("returned")
                );

                records.add(record);
            }
        }

        return records;
    }
}
