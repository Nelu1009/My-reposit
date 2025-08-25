package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.PostgresContainerFunctionalTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class DoctorProfileControllerTest extends PostgresContainerFunctionalTestBase {

    @Test
    void create_HappyPath() {
        DoctorProfileDTO dto = new DoctorProfileDTO();
        dto.setUserId(1L);
        dto.setSpecialization("Cardiology");
        dto.setAcademicAchievements("PhD in Medicine");
        dto.setPhoneNumber("123456789");
        dto.setConsultationPrice(100);
        dto.setPhotoUrl("http://photo.url");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DoctorProfileDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<DoctorProfileDO> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/api/doctor-profiles", request, DoctorProfileDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        DoctorProfileDO result = response.getBody();
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUser().getId()).isEqualTo(dto.getUserId());
    }

    @Test
    void create_Erro() {
        DoctorProfileDTO dto = new DoctorProfileDTO();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DoctorProfileDTO> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/api/doctor-profiles", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void getById_HappyPath() {
        Long userId = 1L;

        ResponseEntity<DoctorProfileDO> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/doctor-profiles/" + userId, DoctorProfileDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        DoctorProfileDO doctor = response.getBody();
        assertThat(doctor).isNotNull();
        assertThat(doctor.getUser().getId()).isEqualTo(userId);
    }

    @Test
    void getById_Erro() {
        Long invalidId = 999999L;

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/doctor-profiles/" + invalidId, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}