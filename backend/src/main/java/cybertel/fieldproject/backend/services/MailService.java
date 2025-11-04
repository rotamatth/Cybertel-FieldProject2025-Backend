package cybertel.fieldproject.backend.services;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Service responsible for sending HTML email messages through the configured mail sender.
 * Used for delivering alert and notification emails to users.
 */
@Service
public class MailService {

    private final JavaMailSender mailSender;

    /**
     * Creates a new {@code MailService} using the provided {@link JavaMailSender}.
     *
     * @param mailSender configured mail sender used for dispatching emails
     */
    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an HTML email to the specified recipient.
     * Uses UTF-8 encoding and supports rich text formatting.
     *
     * @param to        recipient email address
     * @param subject   email subject line
     * @param htmlBody  email body content in HTML format
     * @throws MessagingException if the message cannot be created or sent
     */
    public void sendHtml(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(message);
    }
}