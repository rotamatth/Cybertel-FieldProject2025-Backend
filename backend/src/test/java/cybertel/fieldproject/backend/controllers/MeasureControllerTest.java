package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.MeasureDTO;
import cybertel.fieldproject.backend.TestFixtures;
import cybertel.fieldproject.backend.services.MeasureService;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MeasureControllerTest {

    private MeasureService measureService;
    private MeasureController measureController;

    @BeforeEach
    void setUp() {
        measureService = mock(MeasureService.class);
        measureController = new MeasureController(measureService);
    }

    private Jwt jwtWithSub(String sub) {
        return JwtTestUtils.jwt(builder -> builder.claim("sub", sub));
    }

    @Test
    @DisplayName("getLatestMeasurements() returns latest measures for given sensor and user")
    void getLatestMeasurementsReturnsList() {
        // given
        String serialNumber = "SENSOR-123";
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);

        MeasureDTO m1 = mock(MeasureDTO.class);
        MeasureDTO m2 = mock(MeasureDTO.class);
        List<MeasureDTO> measures = List.of(m1, m2);

        when(measureService.getLatestMeasurements(eq(serialNumber), eq(userId)))
                .thenReturn(measures);

        // when
        ResponseEntity<List<MeasureDTO>> response =
                measureController.getLatestMeasurements(serialNumber, jwt);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactlyElementsOf(measures);
        verify(measureService).getLatestMeasurements(eq(serialNumber), eq(userId));
    }

    @Test
    @DisplayName("getAllMeasurements() returns all measures for given sensor and user")
    void getAllMeasurementsReturnsList() {
        // given
        String serialNumber = "SENSOR-456";
        String userId = TestFixtures.DEFAULT_KEYCLOAK_ID;
        Jwt jwt = jwtWithSub(userId);

        MeasureDTO m1 = mock(MeasureDTO.class);
        MeasureDTO m2 = mock(MeasureDTO.class);
        MeasureDTO m3 = mock(MeasureDTO.class);
        List<MeasureDTO> measures = List.of(m1, m2, m3);

        when(measureService.getAllMeasurements(eq(serialNumber), eq(userId)))
                .thenReturn(measures);

        // when
        ResponseEntity<List<MeasureDTO>> response =
                measureController.getAllMeasurements(serialNumber, jwt);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactlyElementsOf(measures);
        verify(measureService).getAllMeasurements(eq(serialNumber), eq(userId));
    }
}