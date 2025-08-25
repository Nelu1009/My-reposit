package medic_appointment_app.user;

import com.clinic.medic_appointment_app.PostgresContainerFunctionalTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

class AdminControllerTest extends PostgresContainerFunctionalTestBase {

    @Test
    void adminPanel_HappyPath() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/admin-panel", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("admin-panel");
    }

    @Test
    void addDoctor_HappyPath() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("firstName", "Ion");
        params.add("lastName", "Ciobanu");
        params.add("username", "ionciobanu");
        params.add("email", "ionciobanu@example.com");
        params.add("password", "password");
        params.add("specialization", "Cardiologie");
        params.add("academicAchievements", "Facultate");
        params.add("phoneNumber", "1234567890");
        params.add("consultationPrice", "100");
        params.add("photoUrl", "photoUrl");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/admin-panel/add-doctor", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("admin-panel");
    }

    @Test
    void addDoctor_Error() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/admin-panel/add-doctor", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void deleteDoctor_HappyPath() {
        Long userId = 1L;
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .exchange(getBaseHost() + "/admin-panel/delete-doctor?userId=" + userId,
                        HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void deleteDoctor_Error() {
        Long userId = 999999L;
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .exchange(getBaseHost() + "/admin-panel/delete-doctor?userId=" + userId,
                        HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void editDoctor_HappyPath() {
        Long userId = 1L;
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/admin-panel/edit-doctor?userId=" + userId, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("edit-doctor");
    }

    @Test
    void editDoctor_Error() {
        Long userId = 999999L;
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/admin-panel/edit-doctor?userId=" + userId, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void updateDoctor_HappyPath() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("id", "1");
        params.add("firstName", "Updated");
        params.add("lastName", "Doctor");
        params.add("password", "newpass");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/admin-panel/update-doctor", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void updateDoctor_Error() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/admin-panel/update-doctor", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}