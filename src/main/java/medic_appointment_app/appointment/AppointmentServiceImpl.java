package medic_appointment_app.appointment;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleService;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorScheduleService doctorScheduleService;

    @Override
    public AppointmentDO createAppointment(AppointmentDTO dto) {
        UserDO patientUser = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        DoctorScheduleDO schedule = doctorScheduleService.getSlotById(dto.getScheduleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected slot is not available"));
        if (!schedule.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected slot is already booked.");
        }
        schedule.setBooked(true);
        schedule.setAvailable(false);
        doctorScheduleService.saveSchedule(schedule);
        DoctorProfileDO doctor = schedule.getDoctor();
        AppointmentDO appointment = AppointmentDO.builder()
                .user(patientUser)
                .schedule(schedule)
                .doctor(doctor)
                .reason(dto.getReason())
                .appointmentDateTime(LocalDateTime.of(schedule.getDate(), schedule.getStartTime()))
                .build();
        return appointmentRepository.save(appointment);
    }

    @Override
    public List<AppointmentDO> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public AppointmentDO getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    @Override
    public List<AppointmentDO> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    @Override
    public List<AppointmentDO> getAppointmentsByUserId(Long userId) {
        return appointmentRepository.findByUserId(userId);
    }

    @Override
    public AppointmentDO addCommentAndPrescription(Long appointmentId, String comment, String prescription) {
        AppointmentDO appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        appointment.setDoctorComment(comment);
        appointment.setPrescription(prescription);
        return appointmentRepository.save(appointment);
    }

    @Override
    public AppointmentDO deleteAppointment(Long appointmentId) {
        AppointmentDO appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        DoctorScheduleDO schedule = appointment.getSchedule();
        schedule.setBooked(false);
        schedule.setAvailable(true);
        doctorScheduleService.saveSchedule(schedule);
        appointmentRepository.delete(appointment);
        return appointment;
    }

    @Override
    public List<LocalDateTime> getTakenSlots(Long doctorId) {
        LocalDate today = LocalDate.now();
        return doctorScheduleService.getTakenTimes(doctorId, today).stream()
                .map(time -> LocalDateTime.of(today, time))
                .toList();
    }
}
