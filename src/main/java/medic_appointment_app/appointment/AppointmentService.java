package medic_appointment_app.appointment;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {
    AppointmentDO createAppointment(AppointmentDTO dto);
    List<AppointmentDO> getAllAppointments();
    AppointmentDO getAppointmentById(Long id);
    List<AppointmentDO> getAppointmentsByDoctorId(Long doctorUserId);
    List<AppointmentDO> getAppointmentsByUserId(Long userId);
    AppointmentDO addCommentAndPrescription(Long appointmentId, String comment, String prescription);
    AppointmentDO deleteAppointment(Long appointmentId);
    List<LocalDateTime> getTakenSlots(Long doctorId);
}
