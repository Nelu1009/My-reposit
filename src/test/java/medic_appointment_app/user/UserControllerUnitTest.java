package medic_appointment_app.user;

import com.clinic.medic_appointment_app.model.Role;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserControllerUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserController userController;

    @BeforeAll
    void beforeAll() {
        openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(userService, userRepository);
    }

    @Test
    void create_HappyPath() {
        UserDO user = UserDO.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("johndoe@example.com")
                .username("johndoe")
                .password("password")
                .role(Role.PATIENT)
                .build();

        when(userService.createUser(user)).thenReturn(user);

        UserDO result = userController.create(user);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(userService).createUser(user);
    }

    @Test
    void create_Erro() {
        UserDO user = new UserDO();

        when(userService.createUser(user)).thenThrow(new RuntimeException("Invalid user"));

        try {
            userController.create(user);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Invalid user");
        }

        verify(userService).createUser(user);
    }

    @Test
    void getAllUsers_HappyPath() {
        UserDO user1 = new UserDO();
        UserDO user2 = new UserDO();
        when(userService.getAllUsers()).thenReturn(List.of(user1, user2));

        List<UserDO> result = userController.getAllUsers();

        assertThat(result).hasSize(2);
        verify(userService).getAllUsers();
    }

    @Test
    void getUserById_HappyPath() {
        UserDO user = UserDO.builder().id(1L).build();
        when(userService.getUserById(1L)).thenReturn(user);

        UserDO result = userController.getUserById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(userService).getUserById(1L);
    }

    @Test
    void getUserById_Erro() {
        when(userService.getUserById(1L)).thenThrow(new RuntimeException("User not found"));

        try {
            userController.getUserById(1L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("User not found");
        }

        verify(userService).getUserById(1L);
    }

    @Test
    void getDoctors_HappyPath() {
        UserDO doctor = new UserDO();
        when(userService.getAllDoctors()).thenReturn(List.of(doctor));

        List<UserDO> result = userController.getDoctors();

        assertThat(result).hasSize(1);
        verify(userService).getAllDoctors();
    }

    @Test
    void deleteUserById_HappyPath() {
        UserDO user = UserDO.builder().id(1L).build();
        when(userRepository.deleteUserDOById(1L)).thenReturn(user);

        UserDO result = userController.deleteUserById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        verify(userRepository).deleteUserDOById(1L);
    }

    @Test
    void deleteUserById_Erro() {
        when(userRepository.deleteUserDOById(1L)).thenThrow(new RuntimeException("Cannot delete"));

        try {
            userController.deleteUserById(1L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Cannot delete");
        }

        verify(userRepository).deleteUserDOById(1L);
    }
}
