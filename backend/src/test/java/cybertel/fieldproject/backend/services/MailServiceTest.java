package cybertel.fieldproject.backend.services;

import jakarta.mail.Address;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MailServiceTest {

    private JavaMailSender mailSender;
    private MailService mailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        mailService = new MailService(mailSender);
    }

    @Test
    @DisplayName("sendHtml() builds HTML email correctly and sends it")
    void sendHtmlSendsEmailCorrectly() throws Exception {

        //Use a REAL MimeMessage implementation
        MimeMessage realMessage = new JavaMailSenderImpl().createMimeMessage();

        when(mailSender.createMimeMessage()).thenReturn(realMessage);

        String to = "recipient@example.com";
        String subject = "Alert!";
        String html = "<h1>Hello</h1>";

        mailService.sendHtml(to, subject, html);

        //Verify the send() call happened
        verify(mailSender).send(realMessage);

        //Now we can assert real email content
        assertThat(realMessage.getSubject()).isEqualTo(subject);
        assertThat(realMessage.getRecipients(MimeMessage.RecipientType.TO))
                .extracting(Address::toString)
                .containsExactly(to);

        assertThat(realMessage.getContent().toString()).contains(html);
    }

}