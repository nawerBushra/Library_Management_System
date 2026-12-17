
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailService {

    private final String senderEmail;
    private final String appPassword;

    // Constructor
    public EmailService() {

        senderEmail = System.getenv("LIBRARY_EMAIL");
        appPassword = System.getenv("LIBRARY_EMAIL_APP_PASSWORD");

        if (senderEmail == null || appPassword == null) {
            throw new IllegalStateException(
                    "Email configuration is missing!"
            );
        }
    }

    // Send book due reminder email
    public void sendDueReminder(
            String recipient,
            String studentName,
            String bookTitle,
            String dueDate
    ) throws MessagingException {

        // Gmail SMTP configuration
        Properties properties = new Properties();

        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");

        // Create email session
        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(
                                senderEmail,
                                appPassword
                        );
                    }
                }
        );

        // Create email message
        Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(senderEmail));

        message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(recipient)
        );

        message.setSubject("Library Book Return Reminder");

        message.setText(
                "Hello " + studentName + ",\n\n" +
                        "This is a friendly reminder that your borrowed book \"" +
                        bookTitle + "\" is due on " + dueDate + ".\n\n" +
                        "Please return the book on or before the due date.\n\n" +
                        "Thank you!\n" +
                        "Library Management System"
        );

        // Send email
        Transport.send(message);
    }
}
