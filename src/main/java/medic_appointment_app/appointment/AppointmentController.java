package medic_appointment_app.appointment;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    @PostMapping
    public AppointmentDO create(@RequestBody AppointmentDTO dto) {
        return appointmentService.createAppointment(dto);
    }

    @GetMapping
    public List<AppointmentDO> list() {
        return appointmentService.getAllAppointments();
    }

    @GetMapping("/{id}")
    public AppointmentDO getById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    @GetMapping("/by-doctor/{doctorId}")
    public List<AppointmentDO> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        return appointmentService.getAppointmentsByDoctorId(doctorId);
    }

    @GetMapping("/by-user/{userId}")
    public List<AppointmentDO> getAppointmentsByUser(@PathVariable Long userId) {
        return appointmentService.getAppointmentsByUserId(userId);
    }

    @PutMapping("/{id}/notes")
    public AppointmentDO addNotes(@PathVariable Long id, @RequestBody AppointmentCommentDTO dto) {
        return appointmentService.addCommentAndPrescription(id, dto.getComment(), dto.getPrescription());
    }

    @GetMapping("/taken-slots/{doctorId}")
    public List<LocalDateTime> getTakenSlots(@PathVariable Long doctorId) {
        return appointmentService.getTakenSlots(doctorId);
    }
}