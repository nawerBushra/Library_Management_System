import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/* this class is to show a grafical user interface for
out system(acts as view and controler)...(database is the model)🤯🤯
 */
public class LibraryGUI extends JFrame {

    private final Library library;

    //used to switch page📚
    private CardLayout cardLayout;
    private JPanel mainContainer;//holds home and workspace
    private JPanel homeView;
    private JPanel workspaceView;

    private CardLayout workspaceCardLayout;//swap card and workspace<->
    private JPanel workspaceControlPanel;// holds 3 buttons💪💪

    private JTextArea displayArea;//print list area
    private JTextArea receiptArea;
    private JTextField bookIdField, titleField, authorField;//book area
    private JTextField stdIdField, stdNameField;//std area
    private JTextField issueBookIdField, issueStdIdField;//issue area

    // Aesthetic dark theme colors 👻(fav 💃)
    private final Color BG_DARK = new Color(33, 37, 41);
    private final Color PANEL_BG = new Color(44, 48, 54);
    private final Color ACCENT_BLUE = new Color(13, 110, 253);
    private final Color ACCENT_GREEN = new Color(25, 135, 84);
    private final Color ACCENT_RED = new Color(220, 53, 69);
    private final Color TEXT_LIGHT = new Color(248, 249, 250);
    private final Color FIELD_BG = new Color(52, 58, 64);

    public LibraryGUI() {
        library = new Library();//instantiate core backend🤓🤓

        setTitle("Library Management System");
        setSize(800, 600);
        setMinimumSize(new Dimension(700, 550));//can't be minimize than that
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//close the window❌
        setLocationRelativeTo(null);//window at center

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(BG_DARK);
        createHomeView();
        createWorkSpaceView();
        mainContainer.add(homeView, "Home");
        mainContainer.add(workspaceView, "Workspace");
        add(mainContainer);
        cardLayout.show(mainContainer, "Home");//show at starting

        setVisible(true);//show jframe💻
    }

    private void createHomeView() { // creat home view
        homeView = new JPanel(new BorderLayout(20, 20));//button gaps
        homeView.setBackground(BG_DARK);
        homeView.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(TEXT_LIGHT);

        JLabel subtitle = new JLabel("Manage Books, Students and Issue records", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(173, 181, 189));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setOpaque(false);
        headerPanel.add(title);
        headerPanel.add(subtitle);

        //title at top
        homeView.add(headerPanel, BorderLayout.NORTH);

        //1 row, 3 columns
        JPanel menuGrid = new JPanel(new GridLayout(1, 3, 10, 10));
        menuGrid.setOpaque(false);

        //buttons of menu cards🟥🟧🟨
        JButton bookMenuBtn = createMenuCard("Book Management", "Add, remove, search, and view all books", ACCENT_BLUE);
        JButton studentMenuBtn = createMenuCard("Student Management", "Register and display student profiles", ACCENT_GREEN);
        JButton issueMenuBtn = createMenuCard("Issue / Return", "Issue books to students or process returns", new Color(108, 117, 125));

        //connect buttons with their specific workspace🤩🤩
        bookMenuBtn.addActionListener(e -> navigateToSection("Book"));
        studentMenuBtn.addActionListener(e -> navigateToSection("Student"));
        issueMenuBtn.addActionListener(e -> navigateToSection("Issue"));

        menuGrid.add(bookMenuBtn);
        menuGrid.add(studentMenuBtn);
        menuGrid.add(issueMenuBtn);

        homeView.add(menuGrid, BorderLayout.CENTER);
    }

    private JButton createMenuCard(String title, String description, Color accentColor) {
        JButton card = new JButton();
        card.setLayout(new BorderLayout(15, 15));
        card.setBackground(PANEL_BG);
        card.setFocusPainted(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 3, true),
                new EmptyBorder(25, 20, 25, 20)
        ));
        //main manu title
        JLabel titleLabel = new JLabel("<html><body style='text-align: center;'>" + title + "</body></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_LIGHT);
        //description🫡🫡
        JLabel descLabel = new JLabel("<html><body style='text-align: center; color: #ADB5BD;'>" + description + "</body></html>", SwingConstants.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        card.add(titleLabel, BorderLayout.CENTER);
        card.add(descLabel, BorderLayout.SOUTH);

        return card;
    }
    //wow!! our workspace 🥲🥲
    private void createWorkSpaceView() {
        workspaceView = new JPanel(new BorderLayout(15, 15));
        workspaceView.setBackground(BG_DARK);
        workspaceView.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topBar.setOpaque(false);

        JButton backBtn = createStyledButton("BACK", ACCENT_RED);
        backBtn.setPreferredSize(new Dimension(100, 25));
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "Home"));

        topBar.add(backBtn, BorderLayout.WEST);
        workspaceView.add(topBar, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        workspaceCardLayout = new CardLayout();
        workspaceControlPanel = new JPanel(workspaceCardLayout);
        workspaceControlPanel.setOpaque(false);
        workspaceControlPanel.setPreferredSize(new Dimension(360, 0));

        workspaceControlPanel.add(buildBookSection(), "Book");
        workspaceControlPanel.add(buildStudentSection(), "Student");
        workspaceControlPanel.add(buildIssueSection(), "Issue");

        centerPanel.add(workspaceControlPanel, BorderLayout.WEST);

        // Main display area on the right🗂️
        displayArea = new JTextArea();
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 14));//font of the text
        displayArea.setBackground(PANEL_BG);
        displayArea.setForeground(TEXT_LIGHT);//txt colour
        displayArea.setCaretColor(TEXT_LIGHT);//carsor colour
        displayArea.setEditable(false);
        displayArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 64, 68), 1));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        workspaceView.add(centerPanel, BorderLayout.CENTER);
    }

    //construct book panel using gridlayout💃💃
    private JPanel buildBookSection() {
        JPanel panel = createCardPanel("BOOK MANAGEMENT");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        //gbc is how components will behave inside grid🔪🔪
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;//scratch horzontally if it's out of text box

        bookIdField = createStyledTextField();
        titleField = createStyledTextField();
        authorField = createStyledTextField();

        JButton addBtn = createStyledButton("Add Book", ACCENT_GREEN);
        JButton removeBtn = createStyledButton("Remove Book", ACCENT_RED);
        JButton showAllBtn = createStyledButton("Show All Books", PANEL_BG);
        JButton searchBtn = createStyledButton("Search Book", PANEL_BG);

        addBtn.addActionListener(e -> addBook());
        removeBtn.addActionListener(e -> removeBook());
        showAllBtn.addActionListener(e -> showBooks());
        searchBtn.addActionListener(e -> searchBook());

        //add damn little buttons of each section🫩..
        gbc.gridx = 0; gbc.gridy = 0; panel.add(createLabel("Book ID:"), gbc);
        gbc.gridx = 1; panel.add(bookIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(createLabel("Title:"), gbc);
        gbc.gridx = 1; panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(createLabel("Author:"), gbc);
        gbc.gridx = 1; panel.add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(addBtn, gbc);
        gbc.gridx = 1; panel.add(removeBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(showAllBtn, gbc);
        gbc.gridy = 5; panel.add(searchBtn, gbc);

        return panel;
    }

    private JPanel buildStudentSection() {
        JPanel panel = createCardPanel("STUDENT MANAGEMENT");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        stdIdField = createStyledTextField();
        stdNameField = createStyledTextField();

        JButton addStdBtn = createStyledButton("Add Student", ACCENT_GREEN);
        JButton showStdBtn = createStyledButton("Show All Students", PANEL_BG);

        addStdBtn.addActionListener(e -> addStd());
        showStdBtn.addActionListener(e -> showStd());

        //choose buttons positions :)
        gbc.gridx = 0; gbc.gridy = 0; panel.add(createLabel("Student ID:"), gbc);
        gbc.gridx = 1; panel.add(stdIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(createLabel("Student Name:"), gbc);
        gbc.gridx = 1; panel.add(stdNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1; panel.add(addStdBtn, gbc);
        gbc.gridy = 3; panel.add(showStdBtn, gbc);

        return panel;
    }

    private JPanel buildIssueSection() {
        JPanel mainPanel = createCardPanel("ISSUE / RETURN");
        mainPanel.setLayout(new GridLayout(2, 1, 0, 10)); // 2 vertical stacked sections inside the sidebar width

        //  Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        issueBookIdField = createStyledTextField();
        issueStdIdField = createStyledTextField();

        JButton issueBtn = createStyledButton("Issue Book", ACCENT_BLUE);
        JButton returnBtn = createStyledButton("Return Book", new Color(108, 117, 125));

        issueBtn.addActionListener(e -> issueBook());
        returnBtn.addActionListener(e -> returnBook());

        //those buttons again!!😬
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(createLabel("Book ID:"), gbc);
        gbc.gridx = 1; formPanel.add(issueBookIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(createLabel("Student ID:"), gbc);
        gbc.gridx = 1; formPanel.add(issueStdIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 1; formPanel.add(issueBtn, gbc);
        gbc.gridx = 1; formPanel.add(returnBtn, gbc);

        // recent Details Summary Box
        JPanel summaryPanel = new JPanel(new BorderLayout(5, 5));
        summaryPanel.setOpaque(false);

        //recipte section
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 80), 1),
                "Recent Issue Receipt"
        );
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 11));
        border.setTitleColor(new Color(173, 181, 189));
        summaryPanel.setBorder(border);

        receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        receiptArea.setBackground(FIELD_BG);
        receiptArea.setForeground(TEXT_LIGHT);
        receiptArea.setEditable(false);
        receiptArea.setText("\n  No recent issues yet.");

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        summaryPanel.add(scroll, BorderLayout.CENTER);

        //adding new type panels at the main panel
        mainPanel.add(formPanel);
        mainPanel.add(summaryPanel);

        return mainPanel;
    }
    //this methode tells which section i want to open🧐🧐
    private void navigateToSection(String sectionKey) {
        workspaceCardLayout.show(workspaceControlPanel, sectionKey);
        cardLayout.show(mainContainer, "Workspace");

        if (sectionKey.equals("Book")) {
            showBooks();
        } else if (sectionKey.equals("Student")) {
            showStd();
        } else if (sectionKey.equals("Issue")) {
            showBooks();
        }
    }
    //styled title panel of sidebar
    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BG);

        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 80), 1),
                title
        );
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        border.setTitleColor(new Color(173, 181, 189));

        panel.setBorder(BorderFactory.createCompoundBorder(
                border,
                new EmptyBorder(10, 12, 10, 12)
        ));
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_LIGHT);
        return label;
    }
    //styled txt
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 85, 90), 1),
                new EmptyBorder(5, 6, 5, 6)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bg);
        button.setForeground(TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.brighter(), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return button;
    }
    //now our logical part starts😌😌🫠
    private void addBook() {
        try {
            int id = Integer.parseInt(bookIdField.getText());
            String title = titleField.getText();
            String author = authorField.getText();

            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter all book info!");
                return;
            }
            if (library.searchBook(id) != null) {
                JOptionPane.showMessageDialog(this, "Book ID already exists!");
                return;
            }
            ResultSet rs = null;
            Book book = new Book(id, title, author, rs.getBoolean("issued"));
            library.addBook(book);
            JOptionPane.showMessageDialog(this, "Book added successfully!");
            clearBookFields();
            showBooks();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number!");
        } catch (SQLException e) {

        }
    }

    private void clearBookFields() {
        bookIdField.setText("");
        titleField.setText("");
        authorField.setText("");
    }

    private void removeBook() {
        try {
            int id = Integer.parseInt(bookIdField.getText());
            Book book = library.searchBook(id);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book not found!");
                return;
            }
            if (book.isIssued()) {
                JOptionPane.showMessageDialog(this, "Issued book cannot be removed!");
                return;
            }
            library.removeBook(id);
            JOptionPane.showMessageDialog(this, "Book removed successfully!");
            showBooks();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid Book ID!");
        }
    }

    private void addStd() {
        try {
            int id = Integer.parseInt(stdIdField.getText());
            String name = stdNameField.getText();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter student name!");
                return;
            }

            if (library.searchStudent(id) != null) {
                JOptionPane.showMessageDialog(this, "Student ID already exists!");
                return;
            }

            Student student;
            ResultSet rs = null;
            student = new Student(id, name, rs.getString("email"));
            library.addStudent(student);
            JOptionPane.showMessageDialog(this, "Student added successfully! ");
            stdIdField.setText("");
            stdNameField.setText("");
            showStd();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Student ID must be a number! ");
        } catch (SQLException e) {

        }
    }

    private void issueBook() {
        try {
            int bookId = Integer.parseInt(issueBookIdField.getText().trim());
            int studentId = Integer.parseInt(issueStdIdField.getText().trim());

            String result = library.issueBook(bookId, studentId);

            if (result.startsWith("SUCCESS|")) {
                String[] parts = result.split("\\|");
                String bId = parts[1];
                String bTitle = parts[2];
                String sId = parts[3];

                StringBuilder sb = new StringBuilder();
                sb.append("=========================\n");
                sb.append("   BOOK ISSUED RECEIPT   \n");
                sb.append("=========================\n");
                sb.append(" Book ID   : ").append(bId).append("\n");
                sb.append(" Title     : ").append(bTitle).append("\n");
                sb.append(" Student ID: ").append(sId).append("\n");
                sb.append(" Date      : ").append(LocalDate.now()).append("\n");
                sb.append("=========================");

                receiptArea.setText(sb.toString());
                JOptionPane.showMessageDialog(this, "Book issued successfully! ");

                issueBookIdField.setText("");
                issueStdIdField.setText("");
                showBooks();
            } else {
                JOptionPane.showMessageDialog(this, result);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numerical IDs! ");
        }
    }

    private void returnBook() {
        try {
            int bookId = Integer.parseInt(issueBookIdField.getText());
            String message = library.returnBook(bookId);

            JOptionPane.showMessageDialog(this, message);
            showBooks();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid Book ID! ");
        }
    }

    private void showBooks() {
        displayArea.setText("");
        displayArea.append("============================================================\n");
        displayArea.append("                        BOOK LIST                           \n");
        displayArea.append("============================================================\n");
        displayArea.append(String.format("%-8s %-25s %-20s %-12s\n", "ID", "TITLE", "AUTHOR", "STATUS"));
        displayArea.append("------------------------------------------------------------\n");

        for (Book book : library.getBooks()) {
            displayArea.append(String.format("%-8d %-25s %-20s %-12s\n",
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.isIssued() ? "Issued" : "Available"));
        }
    }

    private void showStd() {
        displayArea.setText("");
        displayArea.append("=============================================\n");
        displayArea.append("                STUDENT LIST                 \n");
        displayArea.append("=============================================\n");
        displayArea.append(String.format("%-10s %-30s\n", "ID", "NAME"));
        displayArea.append("---------------------------------------------\n");

        for (Student student : library.getStudents()) {
            displayArea.append(String.format("%-10d %-30s\n",
                    student.getId(),
                    student.getName()
            ));
        }
    }

    private void searchBook() {
        String keyword = JOptionPane.showInputDialog(this, "Enter book title:");
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        var results = library.searchByTitle(keyword);
        displayArea.setText("");
        displayArea.append("=============================================\n");
        displayArea.append("               SEARCH RESULTS                \n");
        displayArea.append("=============================================\n\n");

        if (results.isEmpty()) {
            displayArea.append("No books found matching! '" + keyword + "'.");//☢️☢️ exceptional fact man!
            return;
        }

        for (Book book : results) {
            displayArea.append(book.toString() + "\n");
        }
    }
}