package medic_appointment_app.doctor;

import lombok.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor-profiles")
@RequiredArgsConstructor
public class DoctorProfileController {

    private final DoctorProfileService doctorService;

    @PostMapping
    public DoctorProfileDO create(@RequestBody DoctorProfileDTO dto) {
        return doctorService.createDoctorProfile(dto);
    }

    @GetMapping("/{id}")
    public DoctorProfileDO getById(@PathVariable Long id) {
        return doctorService.getDoctorByUserId(id);
    }
}
