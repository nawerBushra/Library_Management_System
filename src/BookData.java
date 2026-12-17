
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookData {

    // Add a new book to MySQL
    public boolean addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books (id, title, author, issued) VALUES (?, ?, ?, false)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, book.getId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());

            return ps.executeUpdate() == 1;
        }
    }

    // Remove a book from MySQL
    public boolean removeBook(int id) throws SQLException {

        String sql = "DELETE FROM books WHERE id = ? AND issued = false";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }

    // Search a book using its ID
    public Book findById(int id) throws SQLException {

        String sql = "SELECT id, title, author, issued FROM books WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Book(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getBoolean("issued")
                    );
                }
            }
        }

        return null;
    }

    // Display all books
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT id, title, author, issued FROM books ORDER BY id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getBoolean("issued")
                );

                books.add(book);
            }
        }

        return books;
    }

    // Search books using title
    public List<Book> searchByTitle(String keyword) throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT id, title, author, issued FROM books WHERE title LIKE ? ORDER BY title";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getBoolean("issued")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }
}
