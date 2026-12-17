import java.util.List;

public class Library {

    private BookData bookData;
    private StudentData studentData;
    private IssueData issueData;

    public Library() {
        bookData = new BookData();
        studentData = new StudentData();
        issueData = new IssueData();
    }

    // Add Book
    public void addBook(Book book) {
        try {
            bookData.addBook(book);
        } catch (Exception e) {
            throw new RuntimeException("Could not add book: " + e.getMessage());
        }
    }

    // Remove Book
    public void removeBook(int id) {
        try {
            boolean removed = bookData.removeBook(id);

            if (!removed) {
                throw new RuntimeException(
                        "Book not found or currently issued."
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not remove book: " + e.getMessage());
        }
    }

    // Search Book
    public Book searchBook(int id) {
        try {
            return bookData.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Could not search book: " + e.getMessage());
        }
    }

    // Search by Title
    public List<Book> searchByTitle(String title) {
        try {
            return bookData.searchByTitle(title);
        } catch (Exception e) {
            throw new RuntimeException("Could not search books: " + e.getMessage());
        }
    }

    // Get All Books
    public List<Book> getBooks() {
        try {
            return bookData.getAllBooks();
        } catch (Exception e) {
            throw new RuntimeException("Could not load books: " + e.getMessage());
        }
    }

    // Add Student
    public void addStudent(Student student) {
        try {
            studentData.addStudent(student);
        } catch (Exception e) {
            throw new RuntimeException("Could not add student: " + e.getMessage());
        }
    }

    // Search Student
    public Student searchStudent(int id) {
        try {
            return studentData.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Could not search student: " + e.getMessage());
        }
    }

    // Get All Students
    public List<Student> getStudents() {
        try {
            return studentData.getAllStudents();
        } catch (Exception e) {
            throw new RuntimeException("Could not load students: " + e.getMessage());
        }
    }

    // Issue Book
    public String issueBook(int bookId, int studentId) {
        try {
            return issueData.issueBook(bookId, studentId);
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // Return Book
    public String returnBook(int bookId) {
        try {
            return issueData.returnBook(bookId);
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }

    // Get Books Requiring Due Reminders
    public List<IssueRecord> getReminderRecords() {
        try {
            return issueData.getReminderRecords();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not load reminder records: " + e.getMessage()
            );
        }
    }
}