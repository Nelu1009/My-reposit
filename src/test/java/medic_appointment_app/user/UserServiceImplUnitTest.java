package medic_appointment_app.user;

import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import com.clinic.medic_appointment_app.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDO user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = UserDO.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .role(Role.DOCTOR)
                .build();
    }

    @Test
    void createUser_HappyPath() {
        when(userRepository.save(user)).thenReturn(user);
        UserDO result = userService.createUser(user);
        assertEquals("test@example.com", result.getUsername());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void createUser_Error() {
        when(userRepository.save(user)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> userService.createUser(user));
    }

    @Test
    void save_HappyPath() {
        when(userRepository.save(user)).thenReturn(user);
        UserDO result = userService.save(user);
        assertEquals("test@example.com", result.getUsername());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void save_Error() {
        when(userRepository.save(user)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> userService.save(user));
    }

    @Test
    void getAllUsers_HappyPath() {
        List<UserDO> users = Arrays.asList(user);
        when(userRepository.findAll()).thenReturn(users);
        List<UserDO> result = userService.getAllUsers();
        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getUsername());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getAllUsers_Error() {
        when(userRepository.findAll()).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> userService.getAllUsers());
    }

    @Test
    void getUserById_HappyPath() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserDO result = userService.getUserById(1L);
        assertEquals("test@example.com", result.getUsername());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_Error() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.getUserById(1L));
    }

    @Test
    void getAllDoctors_HappyPath() {
        List<UserDO> doctors = Arrays.asList(user);
        when(userRepository.findByRole(Role.DOCTOR)).thenReturn(doctors);
        List<UserDO> result = userService.getAllDoctors();
        assertEquals(1, result.size());
        assertEquals(Role.DOCTOR, result.get(0).getRole());
        verify(userRepository, times(1)).findByRole(Role.DOCTOR);
    }

    @Test
    void getAllDoctors_Error() {
        when(userRepository.findByRole(Role.DOCTOR)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> userService.getAllDoctors());
    }

    @Test
    void findByEmail_HappyPath() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        Optional<UserDO> result = userService.findByEmail("test@example.com");
        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void findByEmail_Error() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());
        Optional<UserDO> result = userService.findByEmail("notfound@example.com");
        assertTrue(result.isEmpty());
    }

    @Test
    void getByUsername_HappyPath() {
        when(userRepository.findByUsername("testuser")).thenReturn(user);
        UserDO result = userService.getByUsername("testuser");
        assertEquals("test@example.com", result.getUsername());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void getByUsername_Error() {
        when(userRepository.findByUsername("unknown")).thenReturn(null);
        UserDO result = userService.getByUsername("unknown");
        assertNull(result);
    }

    @Test
    void deleteUserById_HappyPath() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(doctorProfileRepository.findByUser_Id(1L)).thenReturn(Optional.empty());
        UserDO result = userService.deleteUserById(1L);
        assertEquals("test@example.com", result.getUsername());
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void deleteUserById_Error() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.deleteUserById(1L));
    }
}
