
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class IssueRecord {

    private final int issueId;
    private final Book book;
    private final Student student;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final boolean returned;

    // Constructor
    public IssueRecord(int issueId, Book book, Student student,
                       LocalDate issueDate, LocalDate dueDate,
                       boolean returned) {

        this.issueId = issueId;
        this.book = book;
        this.student = student;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returned = returned;
    }

    // Get issue ID
    public int getIssueId() {
        return issueId;
    }

    // Get book information
    public Book getBook() {
        return book;
    }

    // Get student information
    public Student getStudent() {
        return student;
    }

    // Get issue date
    public LocalDate getIssueDate() {
        return issueDate;
    }

    // Get due date
    public LocalDate getDueDate() {
        return dueDate;
    }

    // Check whether book has been returned
    public boolean isReturned() {
        return returned;
    }

    // Check whether book is overdue
    public boolean isOverdue() {
        return !returned && LocalDate.now().isAfter(dueDate);
    }

    // Calculate remaining days
    public long getDaysLeft() {
        return ChronoUnit.DAYS.between(
                LocalDate.now(), dueDate
        );
    }

    // Check whether reminder should be sent
    public boolean isReminderDue() {

        return !returned
                && !isOverdue()
                && getDaysLeft() >= 0
                && getDaysLeft() <= 3;
    }
}
