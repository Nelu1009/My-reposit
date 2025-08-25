package medic_appointment_app.user;

import com.clinic.medic_appointment_app.PostgresContainerFunctionalTestBase;
import com.clinic.medic_appointment_app.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class UserControllerTest extends PostgresContainerFunctionalTestBase {

    @Test
    void create_HappyPath() {
        UserDO user = UserDO.builder()
                .firstName("John")
                .lastName("Doe")
                .username("johndoe")
                .email("johndoe@example.com")
                .password("password")
                .role(Role.PATIENT)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UserDO> request = new HttpEntity<>(user, headers);

        ResponseEntity<UserDO> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/api/users", request, UserDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        UserDO result = response.getBody();
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(user.getEmail());
    }

    @Test
    void create_Erro() {
        UserDO user = new UserDO();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UserDO> request = new HttpEntity<>(user, headers);

        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .postForEntity(getBaseHost() + "/api/users", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getAllUsers_HappyPath() {
        ResponseEntity<UserDO[]> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/users", UserDO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void getUserById_HappyPath() {
        ResponseEntity<UserDO[]> users = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/users", UserDO[].class);

        Long userId = users.getBody()[0].getId();

        ResponseEntity<UserDO> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/users/" + userId, UserDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isEqualTo(userId);
    }

    @Test
    void getUserById_Erro() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/users/999999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void getDoctors_HappyPath() {
        ResponseEntity<UserDO[]> response = restTemplate
                .withBasicAuth("doctor@example.com", "doctorpass")
                .getForEntity(getBaseHost() + "/api/users/doctors", UserDO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void deleteUserById_HappyPath() {
        ResponseEntity<UserDO[]> users = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .getForEntity(getBaseHost() + "/api/users", UserDO[].class);

        Long userId = users.getBody()[0].getId();

        HttpEntity<Void> request = new HttpEntity<>(null);
        ResponseEntity<UserDO> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .exchange(getBaseHost() + "/api/users/" + userId, HttpMethod.DELETE, request, UserDO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isEqualTo(userId);
    }

    @Test
    void deleteUserById_Erro() {
        HttpEntity<Void> request = new HttpEntity<>(null);
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin@example.com", "adminpass")
                .exchange(getBaseHost() + "/api/users/999999", HttpMethod.DELETE, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
