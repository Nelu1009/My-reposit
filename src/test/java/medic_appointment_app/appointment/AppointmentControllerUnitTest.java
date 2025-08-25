package medic_appointment_app.appointment;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AppointmentControllerUnitTest {

    @Mock
    private AppointmentService appointmentService;

    @InjectMocks
    private AppointmentController appointmentController;

    @BeforeAll
    void beforeAll() {
        openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(appointmentService);
    }

    @Test
    void create_HappyPath() {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setUserId(1L);
        dto.setScheduleId(1L);
        dto.setReason("Checkup");

        AppointmentDO appointment = AppointmentDO.builder().id(1L).reason("Checkup").build();
        when(appointmentService.createAppointment(dto)).thenReturn(appointment);

        AppointmentDO result = appointmentController.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getReason()).isEqualTo("Checkup");
        verify(appointmentService).createAppointment(dto);
    }

    @Test
    void create_Erro() {
        AppointmentDTO dto = new AppointmentDTO();
        when(appointmentService.createAppointment(dto)).thenThrow(new RuntimeException("Invalid appointment"));

        try {
            appointmentController.create(dto);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Invalid appointment");
        }

        verify(appointmentService).createAppointment(dto);
    }

    @Test
    void list_HappyPath() {
        AppointmentDO a1 = new AppointmentDO();
        AppointmentDO a2 = new AppointmentDO();
        when(appointmentService.getAllAppointments()).thenReturn(List.of(a1, a2));

        List<AppointmentDO> result = appointmentController.list();

        assertThat(result).hasSize(2);
        verify(appointmentService).getAllAppointments();
    }

    @Test
    void list_Erro() {
        when(appointmentService.getAllAppointments()).thenThrow(new RuntimeException("Cannot list appointments"));

        try {
            appointmentController.list();
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Cannot list appointments");
        }

        verify(appointmentService).getAllAppointments();
    }

    @Test
    void getById_HappyPath() {
        AppointmentDO appointment = AppointmentDO.builder().id(1L).build();
        when(appointmentService.getAppointmentById(1L)).thenReturn(appointment);

        AppointmentDO result = appointmentController.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(appointmentService).getAppointmentById(1L);
    }

    @Test
    void getById_Erro() {
        when(appointmentService.getAppointmentById(1L)).thenThrow(new RuntimeException("Appointment not found"));

        try {
            appointmentController.getById(1L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Appointment not found");
        }

        verify(appointmentService).getAppointmentById(1L);
    }

    @Test
    void getAppointmentsByUser_HappyPath() {
        AppointmentDO a1 = new AppointmentDO();
        when(appointmentService.getAppointmentsByUserId(1L)).thenReturn(List.of(a1));

        List<AppointmentDO> result = appointmentController.getAppointmentsByUser(1L);

        assertThat(result).hasSize(1);
        verify(appointmentService).getAppointmentsByUserId(1L);
    }

    @Test
    void getAppointmentsByUser_Erro() {
        when(appointmentService.getAppointmentsByUserId(1L)).thenThrow(new RuntimeException("User appointments not found"));

        try {
            appointmentController.getAppointmentsByUser(1L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("User appointments not found");
        }

        verify(appointmentService).getAppointmentsByUserId(1L);
    }

    @Test
    void addNotes_HappyPath() {
        AppointmentCommentDTO dto = new AppointmentCommentDTO();
        dto.setComment("Good");
        dto.setPrescription("Take meds");

        AppointmentDO appointment = AppointmentDO.builder().id(1L).doctorComment("Good").prescription("Take meds").build();
        when(appointmentService.addCommentAndPrescription(1L, "Good", "Take meds")).thenReturn(appointment);

        AppointmentDO result = appointmentController.addNotes(1L, dto);

        assertThat(result.getDoctorComment()).isEqualTo("Good");
        assertThat(result.getPrescription()).isEqualTo("Take meds");
        verify(appointmentService).addCommentAndPrescription(1L, "Good", "Take meds");
    }

    @Test
    void addNotes_Erro() {
        AppointmentCommentDTO dto = new AppointmentCommentDTO();
        when(appointmentService.addCommentAndPrescription(1L, null, null)).thenThrow(new RuntimeException("Cannot add notes"));

        try {
            appointmentController.addNotes(1L, dto);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Cannot add notes");
        }

        verify(appointmentService).addCommentAndPrescription(1L, null, null);
    }

    @Test
    void getTakenSlots_HappyPath() {
        LocalDateTime now = LocalDateTime.now();
        when(appointmentService.getTakenSlots(1L)).thenReturn(List.of(now));

        var result = appointmentController.getTakenSlots(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(now);
        verify(appointmentService).getTakenSlots(1L);
    }

    @Test
    void getTakenSlots_Erro() {
        when(appointmentService.getTakenSlots(1L)).thenThrow(new RuntimeException("Cannot get taken slots"));

        try {
            appointmentController.getTakenSlots(1L);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Cannot get taken slots");
        }

        verify(appointmentService).getTakenSlots(1L);
    }
}