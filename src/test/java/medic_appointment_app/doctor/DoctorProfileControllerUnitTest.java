package medic_appointment_app.doctor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DoctorProfileControllerUnitTest {

    @Mock
    private DoctorProfileService doctorService;

    @InjectMocks
    private DoctorProfileController doctorController;

    @BeforeAll
    void beforeAll() {
        openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(doctorService);
    }

    @Test
    void create_HappyPath() {
        DoctorProfileDTO dto = new DoctorProfileDTO();
        dto.setUserId(1L);

        DoctorProfileDO doctor = DoctorProfileDO.builder().id(1L).build();

        when(doctorService.createDoctorProfile(dto)).thenReturn(doctor);

        DoctorProfileDO result = doctorController.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(doctorService).createDoctorProfile(dto);
    }

    @Test
    void create_Erro() {
        DoctorProfileDTO dto = new DoctorProfileDTO();
        dto.setUserId(1L);

        when(doctorService.createDoctorProfile(dto)).thenThrow(new RuntimeException("Invalid doctor"));

        try {
            doctorController.create(dto);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Invalid doctor");
        }

        verify(doctorService).createDoctorProfile(dto);
    }

    @Test
    void getById_HappyPath() {
        Long userId = 1L;
        DoctorProfileDO doctor = DoctorProfileDO.builder().id(userId).build();

        when(doctorService.getDoctorByUserId(userId)).thenReturn(doctor);

        DoctorProfileDO result = doctorController.getById(userId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        verify(doctorService).getDoctorByUserId(userId);
    }

    @Test
    void getById_Erro() {
        Long userId = 1L;

        when(doctorService.getDoctorByUserId(userId)).thenThrow(new RuntimeException("Doctor not found"));

        try {
            doctorController.getById(userId);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Doctor not found");
        }

        verify(doctorService).getDoctorByUserId(userId);
    }
}