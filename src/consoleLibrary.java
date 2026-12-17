import java.util.Scanner;

public class consoleLibrary {

    private final Library library;
    private final Scanner scanner;

    public consoleLibrary(Library library) {
        this.library = library;
        this.scanner = new Scanner(System.in);
    }

    public void start() {

        System.out.println("==========================================");
        System.out.println("       LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==========================================");
        System.out.println("System started successfully!");

        while (true) {

            showMenu();

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    addBook();
                    break;

                case 2:
                    removeBook();
                    break;

                case 3:
                    showAllBooks();
                    break;

                case 4:
                    searchBook();
                    break;

                case 5:
                    addStudent();
                    break;

                case 6:
                    showAllStudents();
                    break;

                case 7:
                    issueBook();
                    break;

                case 8:
                    returnBook();
                    break;

                case 9:
                    System.out.println("Thank you for using the system!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void showMenu() {

        System.out.println();
        System.out.println("==========================================");
        System.out.println("       LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==========================================");
        System.out.println("1. Add Book");
        System.out.println("2. Remove Book");
        System.out.println("3. Show All Books");
        System.out.println("4. Search Book");
        System.out.println("5. Add Student");
        System.out.println("6. Show All Students");
        System.out.println("7. Issue Book");
        System.out.println("8. Return Book");
        System.out.println("9. Exit");
        System.out.println("==========================================");
    }

    private void addBook() {
    }

    private void removeBook() {
        // console code for removing book
    }

    private void showAllBooks() {
        // console code for showing books
    }

    private void searchBook() {
        // console code for searching book
    }

    private void addStudent() {
        // console code for adding student
    }

    private void showAllStudents() {
        // console code for showing students
    }

    private void issueBook() {
        // console code for issuing book
    }

    private void returnBook() {
        // console code for returning book
    }
}