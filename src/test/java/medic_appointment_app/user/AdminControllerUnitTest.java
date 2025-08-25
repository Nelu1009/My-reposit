package medic_appointment_app.user;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileDTO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import com.clinic.medic_appointment_app.doctor.DoctorProfileService;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AdminControllerUnitTest {

    @InjectMocks
    private AdminController adminController;

    @Mock
    private UserService userService;

    @Mock
    private DoctorProfileService doctorService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private DoctorScheduleRepository doctorScheduleRepository;

    @Mock
    private Model model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void adminPanel_HappyPath() {
        List<DoctorProfileDTO> doctors = List.of(new DoctorProfileDTO());
        when(doctorService.getAllDoctors()).thenReturn(doctors);

        String view = adminController.adminPanel(model);

        assertThat(view).isEqualTo("admin-panel");
        verify(model).addAttribute("doctors", doctors);
    }

    @Test
    void adminPanel_Error() {
        when(doctorService.getAllDoctors()).thenThrow(new RuntimeException("DB error"));

        try {
            adminController.adminPanel(model);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(RuntimeException.class).hasMessage("DB error");
        }
    }

    @Test
    void addDoctor_HappyPath() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(doctorService.getAllDoctors()).thenReturn(List.of(new DoctorProfileDTO()));

        String view = adminController.addDoctor(
                "John","Doe","johndoe","johndoe@example.com","pass",
                "Cardiology","PhD","1234567890",100,"photoUrl", model);

        assertThat(view).isEqualTo("admin-panel");
        verify(userService).createUser(any());
        verify(doctorService).createDoctorProfile(any());
        verify(model).addAttribute(eq("doctors"), any());
    }

    @Test
    void addDoctor_Error() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        doThrow(new RuntimeException("DB error")).when(userService).createUser(any());

        try {
            adminController.addDoctor(
                    "Ion","Ciobanu","ionciobanu","ionciobanu@example.com","pass",
                    "Cardiologie","Facultate","1234567890",100,"photoUrl", model);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(RuntimeException.class).hasMessage("DB error");
        }
    }

    @Test
    void deleteDoctor_HappyPath() {
        DoctorProfileDO doctorProfile = new DoctorProfileDO();
        UserDO user = new UserDO();
        when(doctorProfileRepository.findByUser_Id(1L)).thenReturn(Optional.of(doctorProfile));
        when(userService.deleteUserById(1L)).thenReturn(user);
        when(userService.getAllDoctors()).thenReturn(List.of(user));

        String view = adminController.deleteDoctor(1L, model);

        assertThat(view).isEqualTo("redirect:/admin-panel");
        verify(doctorScheduleRepository).deleteAllByDoctor(doctorProfile);
        verify(doctorProfileRepository).delete(doctorProfile);
        verify(model).addAttribute(eq("doctors"), any());
    }

    @Test
    void deleteDoctor_Error() {
        when(doctorProfileRepository.findByUser_Id(1L)).thenReturn(Optional.empty());

        try {
            adminController.deleteDoctor(1L, model);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(RuntimeException.class).hasMessage("Doctor not found");
        }
    }

    @Test
    void editDoctor_HappyPath() {
        DoctorProfileDO doctorProfile = new DoctorProfileDO();
        when(doctorService.getDoctorByUserId(1L)).thenReturn(doctorProfile);

        String view = adminController.editDoctor(1L, model);

        assertThat(view).isEqualTo("edit-doctor");
        verify(model).addAttribute("doctorProfile", doctorProfile);
    }

    @Test
    void editDoctor_Error() {
        when(doctorService.getDoctorByUserId(1L)).thenThrow(new RuntimeException("DB error"));

        try {
            adminController.editDoctor(1L, model);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(RuntimeException.class).hasMessage("DB error");
        }
    }

    @Test
    void updateDoctor_HappyPath() {
        DoctorProfileDO profile = new DoctorProfileDO();
        profile.setId(1L);
        profile.setUser(new UserDO());
        String view = adminController.updateDoctor(profile, "newPass");
        assertThat(view).isEqualTo("redirect:/admin-panel");
        verify(doctorService).updateDoctor(1L, profile.getUser(), profile, "newPass");
    }

    @Test
    void updateDoctor_Error() {
        DoctorProfileDO profile = new DoctorProfileDO();
        profile.setId(1L);
        profile.setUser(new UserDO());
        doThrow(new RuntimeException("DB error")).when(doctorService).updateDoctor(anyLong(), any(), any(), any());
        try {
            adminController.updateDoctor(profile, "newPass");
        } catch (Exception e) {
            assertThat(e).isInstanceOf(RuntimeException.class).hasMessage("DB error");
        }
    }
}