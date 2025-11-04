package cybertel.fieldproject.backend.events;

import cybertel.fieldproject.backend.services.MailService;
import jakarta.mail.MessagingException;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Listener for DangerNotificationEvent events.
 * Sends an email to the user with the danger measurement.
 */
@Component
public class DangerNotificationListener {

    private final MailService mailService;

    /**
     * Constructs a new DangerNotificationListener with the given MailService.
     * @param mailService service for sending emails
     * */
    public DangerNotificationListener(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * Handles DangerNotificationEvent events and sends an email to the user.
     * @param event the event to handle
     *
     * */
    @EventListener
    public void handleDangerNotificationEvent(DangerNotificationEvent event) {
        try {
            String html = Files.readString(
                    new ClassPathResource("templates/DangerMailTemplate.html").getFile().toPath(),
                    StandardCharsets.UTF_8
            )
            .replace("{{sensorName}}", event.sensorName())
            .replace("{{misura}}", event.measurementType());

            mailService.sendHtml(
                    event.email(),
                    String.format(
                            "Attenzione! C'è un problema con il sensore %s su %s",
                            event.sensorName(),
                            event.measurementType()
                    ),
                    html
            );
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
