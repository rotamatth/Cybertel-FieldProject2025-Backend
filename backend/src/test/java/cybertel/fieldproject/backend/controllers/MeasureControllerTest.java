package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.services.MeasureService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FarmController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
@DisplayName("MeasureController")
class MeasureControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private MeasureService measureService;

    @Test
    @DisplayName("GET /measures/sensors/{serial}/latest – authorised user receives latest payload")
    void latestAuthorised() throws Exception {
        String serial = UUID.randomUUID().toString();
        LocalDateTime recordedAt = LocalDateTime.of(2024, 4, 10, 15, 0);
        MeasureDTO dto = new MeasureDTO(serial, "temperature", BigDecimal.valueOf(22.3), "°C", recordedAt);

        when(measureService.getLatestMeasurements(serial, "kc-1")).thenReturn(List.of(dto));

        mvc.perform(get("/measures/sensors/" + serial + "/latest")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "kc-1"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$[0].serialNumber", is(serial)))
                .andExpect(jsonPath("$[0].measurementType", is("temperature")))
                .andExpect(jsonPath("$[0].value", is(22.3)))
                .andExpect(jsonPath("$[0].unit", is("°C")))
                .andExpect(jsonPath("$[0].recordedAt", is(recordedAt.toString())));

        verify(measureService).getLatestMeasurements(serial, "kc-1");
    }

    @Test
    @DisplayName("GET /measures/sensors/{serial}/all_measurements – authorised user receives history")
    void allMeasurementsAuthorised() throws Exception {
        String serial = UUID.randomUUID().toString();
        LocalDateTime recordedAt = LocalDateTime.of(2024, 4, 11, 9, 30);
        MeasureDTO dto = new MeasureDTO(serial, "humidity", BigDecimal.valueOf(55.1), "%", recordedAt);

        when(measureService.getAllMeasurements(serial, "kc-2")).thenReturn(List.of(dto));

        mvc.perform(get("/measures/sensors/" + serial + "/all_measurements")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "kc-2"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$[0].measurementType", is("humidity")))
                .andExpect(jsonPath("$[0].value", is(55.1)))
                .andExpect(jsonPath("$[0].unit", is("%")))
                .andExpect(jsonPath("$[0].recordedAt", is(recordedAt.toString())));

        verify(measureService).getAllMeasurements(serial, "kc-2");
    }

    @Test
    @DisplayName("Unauthenticated access returns 401")
    void unauthenticated() throws Exception {
        String serial = UUID.randomUUID().toString();

        mvc.perform(get("/measures/sensors/" + serial + "/latest"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(measureService);
    }
}