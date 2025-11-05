package cybertel.fieldproject.backend.events;

import cybertel.fieldproject.backend.services.MailService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link DangerNotificationListener}.
 * Ensures that critical sensor alerts trigger an HTML email through {@link MailService}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DangerNotificationListener – event handling")
class DangerNotificationListenerTest {

    @Mock
    private MailService mailService;

    @Test
    @DisplayName("Publishes an HTML email when a danger event is received")
    void handleDangerNotificationEventSendsHtmlEmail() throws Exception {
        // Arrange
        DangerNotificationListener listener = new DangerNotificationListener(mailService);
        DangerNotificationEvent event =
                new DangerNotificationEvent(this, "user@example.com", "Sensor-A", "Temperature");

        // Act
        listener.handleDangerNotificationEvent(event);

        // Assert
        ArgumentCaptor<String> subject = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> html = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendHtml(eq("user@example.com"), subject.capture(), html.capture());

        assertThat(subject.getValue())
                .as("Email subject should include sensor name")
                .contains("Sensor-A");

        assertThat(html.getValue())
                .as("Email body should include sensor name and parameter type")
                .contains("Sensor-A")
                .contains("Temperature");
    }
}