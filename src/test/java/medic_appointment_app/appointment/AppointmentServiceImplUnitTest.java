package medic_appointment_app.appointment;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleService;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AppointmentServiceImplUnitTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorScheduleService doctorScheduleService;

    @InjectMocks
    private AppointmentServiceImpl service;

    @BeforeAll
    void beforeAll() {
        openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(appointmentRepository, userRepository, doctorScheduleService);
    }

    @Test
    void createAppointment_HappyPath() {
        UserDO user = new UserDO();
        user.setId(1L);

        DoctorProfileDO doctor = new DoctorProfileDO();
        doctor.setId(2L);

        DoctorScheduleDO schedule = DoctorScheduleDO.builder()
                .id(3L)
                .doctor(doctor)
                .date(LocalDate.now())
                .startTime(LocalTime.of(9, 0))
                .available(true)
                .booked(false)
                .build();

        AppointmentDTO dto = new AppointmentDTO();
        dto.setUserId(1L);
        dto.setScheduleId(3L);
        dto.setReason("Checkup");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(doctorScheduleService.getSlotById(3L)).thenReturn(Optional.of(schedule));
        when(doctorScheduleService.saveSchedule(schedule)).thenReturn(schedule);
        when(appointmentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentDO result = service.createAppointment(dto);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getDoctor()).isEqualTo(doctor);
        assertThat(result.getSchedule().isBooked()).isTrue();
        verify(appointmentRepository).save(any(AppointmentDO.class));
    }

    @Test
    void createAppointment_Erro_UserNotFound() {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setUserId(1L);
        dto.setScheduleId(3L);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createAppointment(dto));
        assertThat(ex.getMessage()).isEqualTo("User not found");

        verify(userRepository).findById(1L);
    }

    @Test
    void getAllAppointments_HappyPath() {
        AppointmentDO app1 = new AppointmentDO();
        AppointmentDO app2 = new AppointmentDO();
        when(appointmentRepository.findAll()).thenReturn(List.of(app1, app2));

        List<AppointmentDO> result = service.getAllAppointments();

        assertThat(result).hasSize(2);
        verify(appointmentRepository).findAll();
    }

    @Test
    void getAllAppointments_Erro() {
        when(appointmentRepository.findAll()).thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getAllAppointments());
        assertThat(ex.getMessage()).isEqualTo("DB error");
    }

    @Test
    void getAppointmentById_HappyPath() {
        AppointmentDO app = new AppointmentDO();
        app.setId(1L);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(app));

        AppointmentDO result = service.getAppointmentById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        verify(appointmentRepository).findById(1L);
    }

    @Test
    void getAppointmentById_Erro() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getAppointmentById(1L));
        assertThat(ex.getMessage()).isEqualTo("Appointment not found");
    }

    @Test
    void getAppointmentsByUserId_HappyPath() {
        AppointmentDO app = new AppointmentDO();
        when(appointmentRepository.findByUserId(1L)).thenReturn(List.of(app));

        List<AppointmentDO> result = service.getAppointmentsByUserId(1L);

        assertThat(result).hasSize(1);
        verify(appointmentRepository).findByUserId(1L);
    }

    @Test
    void getAppointmentsByUserId_Erro() {
        when(appointmentRepository.findByUserId(1L)).thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getAppointmentsByUserId(1L));
        assertThat(ex.getMessage()).isEqualTo("DB error");
    }

    @Test
    void addCommentAndPrescription_HappyPath() {
        AppointmentDO app = new AppointmentDO();
        app.setId(1L);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(app));
        when(appointmentRepository.save(app)).thenReturn(app);

        AppointmentDO result = service.addCommentAndPrescription(1L, "Good", "Take meds");

        assertThat(result.getDoctorComment()).isEqualTo("Good");
        assertThat(result.getPrescription()).isEqualTo("Take meds");
        verify(appointmentRepository).save(app);
    }

    @Test
    void addCommentAndPrescription_Erro() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.addCommentAndPrescription(1L, "Good", "Take meds"));
        assertThat(ex.getMessage()).isEqualTo("Appointment not found");
    }

    @Test
    void deleteAppointment_HappyPath() {
        DoctorScheduleDO schedule = new DoctorScheduleDO();
        AppointmentDO app = new AppointmentDO();
        app.setId(1L);
        app.setSchedule(schedule);

        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(app));
        when(doctorScheduleService.saveSchedule(schedule)).thenReturn(schedule);

        AppointmentDO result = service.deleteAppointment(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(schedule.isBooked()).isFalse();
        assertThat(schedule.isAvailable()).isTrue();
        verify(appointmentRepository).delete(app);
        verify(doctorScheduleService).saveSchedule(schedule);
    }

    @Test
    void deleteAppointment_Erro() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.deleteAppointment(1L));
        assertThat(ex.getMessage()).isEqualTo("Appointment not found");
    }

    @Test
    void getTakenSlots_HappyPath() {
        LocalTime time = LocalTime.of(10, 0);
        when(doctorScheduleService.getTakenTimes(anyLong(), any(LocalDate.class)))
                .thenReturn(List.of(time));

        List<LocalDateTime> result = service.getTakenSlots(2L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).toLocalTime()).isEqualTo(time);
        verify(doctorScheduleService).getTakenTimes(eq(2L), any(LocalDate.class));
    }

    @Test
    void getTakenSlots_Erro() {
        when(doctorScheduleService.getTakenTimes(anyLong(), any(LocalDate.class)))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getTakenSlots(2L));
        assertThat(ex.getMessage()).isEqualTo("DB error");
    }
}
