package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.NotificationDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.entities.NotificationSeverity;
import cybertel.fieldproject.backend.services.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web layer tests for {@link NotificationController}.
 * Verifies endpoint behavior, response mapping, and security handling.
 */
@WebMvcTest(controllers = NotificationController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
@DisplayName("NotificationController – REST endpoints")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    // ----------------------------------------------------------------------
    // PATCH /notifications/{notificationDid}/read
    // ----------------------------------------------------------------------

    /**
     * Ensures that a notification is marked as read and the controller
     * returns HTTP 204 No Content.
     */
    @Test
    @DisplayName("PATCH /notifications/{id}/read – marks notification as read")
    void markAsReadReturnsNoContent() throws Exception {
        UUID did = UUID.randomUUID();

        mockMvc.perform(patch("/notifications/{notificationDid}/read", did)
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isNoContent());

        verify(notificationService).markAsRead(eq(did), eq("user-1"));
    }

    /**
     * Ensures AccessDeniedException thrown by the service is mapped to 403.
     */
    @Test
    @DisplayName("PATCH /notifications/{id}/read – propagates AccessDeniedException as 403")
    void markAsReadPropagatesAccessDenied() throws Exception {
        UUID did = UUID.randomUUID();
        doThrow(new AccessDeniedException("forbidden"))
                .when(notificationService).markAsRead(eq(did), eq("user-1"));

        mockMvc.perform(patch("/notifications/{notificationDid}/read", did)
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isForbidden());
    }

    // ----------------------------------------------------------------------
    // GET /notifications/sensors/{sensorUuid}
    // ----------------------------------------------------------------------

    /**
     * Ensures notifications for a specific sensor are returned properly.
     */
    @Test
    @DisplayName("GET /notifications/sensors/{uuid} – returns notification list for sensor")
    void getNotificationsForSensorReturnsPayload() throws Exception {
        UUID sensorUuid = UUID.randomUUID();

        NotificationDTO dto = new NotificationDTO(
                UUID.randomUUID(),
                "Sensor Name",
                "serial",
                NotificationSeverity.SUCCESS,
                "title",
                "content",
                false,
                LocalDateTime.now()
        );

        when(notificationService.getNotificationsForSensor(eq(sensorUuid), eq("user-1")))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/notifications/sensors/{sensorUuid}", sensorUuid)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].notificationDid").value(dto.notificationDid().toString()))
                .andExpect(jsonPath("$[0].sensorSerial").value("serial"));
    }

    /**
     * Ensures forbidden access is propagated when the service denies access.
     */
    @Test
    @DisplayName("GET /notifications/sensors/{uuid} – propagates forbidden when unauthorized")
    void getNotificationsForSensorForbiddenWhenServiceThrows() throws Exception {
        UUID sensorUuid = UUID.randomUUID();
        when(notificationService.getNotificationsForSensor(eq(sensorUuid), eq("user-1")))
                .thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(get("/notifications/sensors/{sensorUuid}", sensorUuid)
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isForbidden());
    }

    // ----------------------------------------------------------------------
    // GET /notifications/me
    // ----------------------------------------------------------------------

    /**
     * Ensures notifications belonging to the authenticated user are returned.
     */
    @Test
    @DisplayName("GET /notifications/me – returns notifications for user")
    void getNotificationsForUserReturnsPayload() throws Exception {

        NotificationDTO dto = new NotificationDTO(
                UUID.randomUUID(),
                "Sensor Name",
                "serial",
                NotificationSeverity.WARNING,
                "title",
                "content",
                true,
                LocalDateTime.now()
        );

        when(notificationService.getNotificationsForUser("user-1")).thenReturn(List.of(dto));

        mockMvc.perform(get("/notifications/me")
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].read").value(true));
    }

    // ----------------------------------------------------------------------
    // GET /notifications/farms/{farmUuid}
    // ----------------------------------------------------------------------

    /**
     * Ensures forbidden access is handled when the user does not own the farm.
     */
    @Test
    @DisplayName("GET /notifications/farms/{uuid} – propagates forbidden when unauthorized")
    void getNotificationsForFarmPropagatesForbidden() throws Exception {
        UUID farmUuid = UUID.randomUUID();
        when(notificationService.getNotificationsForFarm(eq(farmUuid), eq("user-1")))
                .thenThrow(new AccessDeniedException("forbidden"));

        mockMvc.perform(get("/notifications/farms/{farmUuid}", farmUuid)
                        .with(jwt().jwt(builder -> builder.claim("sub", "user-1"))))
                .andExpect(status().isForbidden());
    }

    /**
     * Ensures notifications for a farm owned by the user are returned correctly.
     */
    @Test
    @DisplayName("GET /notifications/farms/{uuid} – returns notifications for a farm the user owns")
    void getNotificationsForFarmReturnsPayload() throws Exception {
        UUID farmUuid = UUID.randomUUID();

        NotificationDTO dto = new NotificationDTO(
                UUID.randomUUID(),
                "Farm Sensor",
                "SERIAL-1",
                NotificationSeverity.WARNING,
                "High Temperature",
                "Value above threshold",
                false,
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );

        when(notificationService.getNotificationsForFarm(eq(farmUuid), eq("user-1")))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/notifications/farms/{farmUuid}", farmUuid)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "user-1"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].sensorSerial").value("SERIAL-1"))
                .andExpect(jsonPath("$[0].title").value("High Temperature"))
                .andExpect(jsonPath("$[0].severity").value("WARNING"));

        verify(notificationService).getNotificationsForFarm(eq(farmUuid), eq("user-1"));
    }
}