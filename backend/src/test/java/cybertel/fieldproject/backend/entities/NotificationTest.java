package cybertel.fieldproject.backend.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Notification#evaluate(SoilSensorType, double)}.
 * Verifies automatic severity evaluation and message generation.
 */
@DisplayName("Notification entity – evaluation logic")
class NotificationTest {

    @Test
    @DisplayName("Returns SUCCESS when value is within normal range")
    void evaluateReturnsSuccessWhenValueWithinRange() {
        Notification notification = Notification.evaluate(SoilSensorType.TEMP, 25.0);

        assertThat(notification.getSeverity()).isEqualTo(NotificationSeverity.SUCCESS);
        assertThat(notification.getTitle()).contains(SoilSensorType.TEMP.getLabel());
        assertThat(notification.getTitle()).contains(NotificationSeverity.SUCCESS.name());
        assertThat(notification.getContent()).containsIgnoringCase("regolare");
        assertThat(notification.getTimestamp()).isNotNull();
        assertThat(notification.isRead()).isFalse();
    }

    @Test
    @DisplayName("Returns WARNING when value is slightly outside the range")
    void evaluateReturnsWarningWhenValueSlightlyOutsideRange() {
        double borderlineValue = SoilSensorType.TEMP.getMax() + 0.5;

        Notification notification = Notification.evaluate(SoilSensorType.TEMP, borderlineValue);

        assertThat(notification.getSeverity()).isEqualTo(NotificationSeverity.WARNING);
        assertThat(notification.getContent()).containsIgnoringCase("attenzione");
        assertThat(notification.getTitle()).contains(NotificationSeverity.WARNING.name());
    }

    @Test
    @DisplayName("Returns DANGER when value is critically outside the range")
    void evaluateReturnsDangerWhenValueCriticallyOutsideRange() {
        double criticalValue = SoilSensorType.TEMP.getMax() * 1.21;

        Notification notification = Notification.evaluate(SoilSensorType.TEMP, criticalValue);

        assertThat(notification.getSeverity()).isEqualTo(NotificationSeverity.DANGER);
        assertThat(notification.getContent()).containsIgnoringCase("allarme");
        assertThat(notification.getTitle()).contains(NotificationSeverity.DANGER.name());
    }
}