package medic_appointment_app.user;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileDTO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import com.clinic.medic_appointment_app.doctor.DoctorProfileService;
import com.clinic.medic_appointment_app.model.Role;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin-panel")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final DoctorProfileService doctorService;
    private final PasswordEncoder passwordEncoder;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;

    @GetMapping
    public String adminPanel(Model model) {
        List<DoctorProfileDTO> doctors = doctorService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        return "admin-panel";
    }

    @PostMapping("/add-doctor")
    public String addDoctor(@RequestParam String firstName,
                            @RequestParam String lastName,
                            @RequestParam String username,
                            @RequestParam String email,
                            @RequestParam String password,
                            @RequestParam String specialization,
                            @RequestParam String academicAchievements,
                            @RequestParam String phoneNumber,
                            @RequestParam Integer consultationPrice,
                            @RequestParam String photoUrl,
                            Model model) {
        UserDO user = UserDO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.DOCTOR)
                .build();
        userService.createUser(user);
        DoctorProfileDTO doctorDTO = DoctorProfileDTO.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .specialization(specialization)
                .academicAchievements(academicAchievements)
                .phoneNumber(phoneNumber)
                .consultationPrice(consultationPrice)
                .photoUrl(photoUrl)
                .build();
        doctorService.createDoctorProfile(doctorDTO);
        System.out.println("admin controller doctor=" +doctorDTO);
        List<DoctorProfileDTO> doctors = doctorService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        return "admin-panel";
    }

    @PostMapping("/delete-doctor")
    @Transactional
    public String deleteDoctor(@RequestParam Long userId, Model model) {
        DoctorProfileDO doctorProfile = doctorProfileRepository.findByUser_Id(userId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        doctorScheduleRepository.deleteAllByDoctor(doctorProfile);
        doctorProfileRepository.delete(doctorProfile);
        UserDO deletedDoctor = userService.deleteUserById(userId);
        List<UserDO> doctors = userService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        return "redirect:/admin-panel";
    }


    @GetMapping("/edit-doctor")
    public String editDoctor(@RequestParam Long userId, Model model) {
        DoctorProfileDO doctorProfile = doctorService.getDoctorByUserId(userId);
        model.addAttribute("doctorProfile", doctorProfile);
        return "edit-doctor";
    }

    @PostMapping("/update-doctor")
    public String updateDoctor(@ModelAttribute("doctorProfile") DoctorProfileDO profile,
                               @RequestParam(required = false) String password) {
        doctorService.updateDoctor(profile.getId(), profile.getUser(), profile, password);
        return "redirect:/admin-panel";
    }
}