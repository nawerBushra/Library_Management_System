import java.util.Scanner;

public class LibraryConsole {
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n--- Library Management System ---");
            System.out.println("1. View All Books");
            System.out.println("2. Add Book");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> viewBooks();
                case "2" -> addBook();
                case "3" -> {
                    System.out.println("Exiting system. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void viewBooks() {
        // Call your backend service methods here
        System.out.println("\n[Displaying book list]");
    }

    private void addBook() {
        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine();
        // Pass title to your backend service
        System.out.println("Book '" + title + "' added successfully.");
    }
}