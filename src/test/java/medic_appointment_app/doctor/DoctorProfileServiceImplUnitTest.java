package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.schedule.DoctorScheduleService;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DoctorProfileServiceImplUnitTest {

    @Mock
    private DoctorProfileRepository doctorRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorScheduleService doctorScheduleService;

    @InjectMocks
    private DoctorProfileServiceImpl doctorService;

    @BeforeAll
    void beforeAll() {
        MockitoAnnotations.openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(doctorRepository, userRepository, doctorScheduleService);
    }

    @Test
    void createDoctorProfile_HappyPath() {
        UserDO user = new UserDO();
        user.setId(1L);
        DoctorProfileDTO dto = DoctorProfileDTO.builder()
                .userId(1L)
                .specialization("Cardiology")
                .academicAchievements("PhD")
                .phoneNumber("0123456789")
                .consultationPrice(100)
                .photoUrl("url")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        DoctorProfileDO savedDoctor = new DoctorProfileDO();
        savedDoctor.setUser(user);
        when(doctorRepository.save(any())).thenReturn(savedDoctor);

        DoctorProfileDO result = doctorService.createDoctorProfile(dto);

        assertThat(result.getUser()).isEqualTo(user);
        verify(doctorRepository).save(any());
    }

    @Test
    void createDoctorProfile_Erro() {
        DoctorProfileDTO dto = DoctorProfileDTO.builder().userId(999L).build();
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        try {
            doctorService.createDoctorProfile(dto);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("User not found with id 999");
        }

        verify(userRepository).findById(999L);
    }

    @Test
    void findById_HappyPath() {
        DoctorProfileDO doctor = new DoctorProfileDO();
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        DoctorProfileDO result = doctorService.findById(1L);

        assertThat(result).isEqualTo(doctor);
        verify(doctorRepository).findById(1L);
    }

    @Test
    void findById_Erro() {
        when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

        try {
            doctorService.findById(999L);
        } catch (EntityNotFoundException e) {
            assertThat(e.getMessage()).isEqualTo("Doctor not found with id: 999");
        }

        verify(doctorRepository).findById(999L);
    }

    @Test
    void getDoctorByUserId_HappyPath() {
        DoctorProfileDO doctor = new DoctorProfileDO();
        when(doctorRepository.findByUser_Id(1L)).thenReturn(Optional.of(doctor));

        DoctorProfileDO result = doctorService.getDoctorByUserId(1L);

        assertThat(result).isEqualTo(doctor);
        verify(doctorRepository).findByUser_Id(1L);
    }

    @Test
    void getDoctorByUserId_Erro() {
        when(doctorRepository.findByUser_Id(999L)).thenReturn(Optional.empty());

        try {
            doctorService.getDoctorByUserId(999L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Doctor not found with id 999");
        }

        verify(doctorRepository).findByUser_Id(999L);
    }

    @Test
    void getAllDoctors_HappyPath() {
        UserDO user = new UserDO();
        user.setId(1L);
        user.setFirstName("Ion");
        DoctorProfileDO doctor = new DoctorProfileDO();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setSpecialization("Cardiology");

        when(doctorRepository.findAll(org.mockito.ArgumentMatchers.any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(doctor));

        List<DoctorProfileDTO> result = doctorService.getAllDoctors();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Ion");
        verify(doctorRepository).findAll(org.mockito.ArgumentMatchers.any(org.springframework.data.domain.Sort.class));
    }
}