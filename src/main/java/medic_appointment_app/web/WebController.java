package medic_appointment_app.web;

import com.clinic.medic_appointment_app.appointment.AppointmentDO;
import com.clinic.medic_appointment_app.appointment.AppointmentDTO;
import com.clinic.medic_appointment_app.appointment.AppointmentService;
import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileDTO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import com.clinic.medic_appointment_app.doctor.DoctorProfileService;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleService;
import com.clinic.medic_appointment_app.schedule.SlotDTO;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class WebController {
    private final UserService userService;
    private final DoctorProfileService doctorProfileService;
    private final DoctorScheduleService doctorScheduleService;
    private final AppointmentService appointmentService;
    private final DoctorProfileRepository doctorProfileRepository;

    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        String email = principal.getName();
        UserDO user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", user.getRole());
        return "home";
    }

    @GetMapping("/doctors")
    public String doctors(Model model) {
        List<DoctorProfileDTO> doctors = doctorProfileService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        return "doctors";
    }

    @GetMapping("/appointments/view/{doctorId}")
    public String viewDoctorSchedule(@PathVariable Long doctorId, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/register?error=true";
        }
        DoctorProfileDTO doctor = doctorProfileService.getDoctorForBooking(doctorId);
        model.addAttribute("doctor", doctor);
        List<DoctorScheduleDO> schedules = doctorScheduleService.getScheduleByDoctor(doctorId);
        Map<LocalDate, List<SlotDTO>> slotsByDate = schedules.stream()
                .collect(Collectors.groupingBy(
                        DoctorScheduleDO::getDate,
                        LinkedHashMap::new,
                        Collectors.mapping(
                                s -> new SlotDTO(s.getStartTime(), s.isBooked()),
                                Collectors.collectingAndThen(Collectors.toList(), list ->
                                        list.stream()
                                                .sorted(Comparator.comparing(SlotDTO::time))
                                                .toList()
                                )
                        )
                ));
        model.addAttribute("slotsByDate", slotsByDate);
        return "appointments-book";
    }

    @PostMapping("/appointments/book")
    public String bookAppointment(@RequestParam Long doctorId,
                                  @RequestParam String date,
                                  @RequestParam String time,
                                  @RequestParam String reason,
                                  Principal principal) {
        String userEmail = principal.getName();
        UserDO user = userService.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        LocalTime slotTime = LocalTime.parse(time);
        LocalDate slotDate = LocalDate.parse(date);
        DoctorScheduleDO slot = doctorScheduleService.getAvailableSlots(doctorId, slotDate).stream()
                .filter(s -> s.getStartTime().equals(slotTime) && !s.isBooked())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Slot indisponibil"));
        AppointmentDTO dto = AppointmentDTO.builder()
                .userId(user.getId())
                .scheduleId(slot.getId())
                .reason(reason)
                .build();
        appointmentService.createAppointment(dto);
        return "redirect:/user/appointments";
    }

    @GetMapping("/user/profile")
    public String userProfile(Model model, Principal principal) {
        String email = principal.getName();
        UserDO user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        if ("DOCTOR".equals(user.getRole())) {
            DoctorProfileDO doctorProfile = doctorProfileService.getDoctorByUserId(user.getId());
            model.addAttribute("doctorProfile", doctorProfile);
        }
        return "user-profile";
    }

    @GetMapping("/user/appointments")
    public String userAppointments(Model model, Principal principal) {
        String email = principal.getName();
        UserDO user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<AppointmentDO> appointments;
        if ("DOCTOR".equals(user.getRole())) {
            Optional<DoctorProfileDO> doctor = doctorProfileRepository.findById(user.getId());
            //aici e eroarea la care m am chinuit 3 zile s o repar dar totusi
            //nu am putut, daca sunt logat cu DOCTOR nu vad programarile mele respectiv nu pot lasa comentarii si retete
            // dupa ce appointment ul sa finalizat
            appointments = appointmentService.getAppointmentsByDoctorId(doctor.get().getId());
            model.addAttribute("doctor", doctor);
        } else {
            appointments = appointmentService.getAppointmentsByUserId(user.getId());
        }
        model.addAttribute("appointments", appointments);
        model.addAttribute("user", user);
        return "user-appointments";
    }

    @GetMapping("/appointments/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/user/appointments";
    }

    @GetMapping("/about-clinic")
    public String aboutClinic() {
        return "about-clinic";
    }
}