package medic_appointment_app.appointment;

import com.clinic.medic_appointment_app.PostgresContainerFunctionalTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import java.time.LocalDateTime;

class AppointmentControllerTest extends PostgresContainerFunctionalTestBase {

    @Test
    void create_HappyPath() {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setUserId(1L);
        dto.setScheduleId(1L);
        dto.setReason("Checkup");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AppointmentDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<AppointmentDO> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .postForEntity(getBaseHost() + "/api/appointments", request, AppointmentDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getReason()).isEqualTo("Checkup");
    }

    @Test
    void create_Erro() {
        AppointmentDTO dto = new AppointmentDTO();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AppointmentDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .postForEntity(getBaseHost() + "/api/appointments", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void list_HappyPath() {
        ResponseEntity<AppointmentDO[]> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments", AppointmentDO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void list_Erro() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("wrong@example.com", "wrongpass")
                .getForEntity(getBaseHost() + "/api/appointments", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getById_HappyPath() {
        ResponseEntity<AppointmentDO[]> all = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments", AppointmentDO[].class);

        Long id = all.getBody()[0].getId();

        ResponseEntity<AppointmentDO> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/" + id, AppointmentDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isEqualTo(id);
    }

    @Test
    void getById_Erro() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/999999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void getAppointmentsByUser_HappyPath() {
        ResponseEntity<AppointmentDO[]> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/by-user/1", AppointmentDO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void getAppointmentsByUser_Erro() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/by-user/999999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void addNotes_HappyPath() {
        AppointmentCommentDTO dto = new AppointmentCommentDTO();
        dto.setComment("Good");
        dto.setPrescription("Take meds");

        ResponseEntity<AppointmentDO[]> all = restTemplate
                .withBasicAuth("doctor@example.com", "doctorpass")
                .getForEntity(getBaseHost() + "/api/appointments", AppointmentDO[].class);

        Long id = all.getBody()[0].getId();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AppointmentCommentDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<AppointmentDO> response = restTemplate
                .withBasicAuth("doctor@example.com", "doctorpass")
                .exchange(getBaseHost() + "/api/appointments/" + id + "/notes", HttpMethod.PUT, request, AppointmentDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getDoctorComment()).isEqualTo("Good");
    }

    @Test
    void addNotes_Erro() {
        AppointmentCommentDTO dto = new AppointmentCommentDTO();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AppointmentCommentDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("doctor@example.com", "doctorpass")
                .exchange(getBaseHost() + "/api/appointments/999999/notes", HttpMethod.PUT, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getTakenSlots_HappyPath() {
        ResponseEntity<LocalDateTime[]> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/taken-slots/1", LocalDateTime[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void getTakenSlots_Erro() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("patient@example.com", "patientpass")
                .getForEntity(getBaseHost() + "/api/appointments/taken-slots/999999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
