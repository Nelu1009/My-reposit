package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.schedule.DoctorScheduleService;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorProfileServiceImpl implements DoctorProfileService {
    private final DoctorProfileRepository doctorRepository;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorScheduleService doctorScheduleService;

    @Override
    public DoctorProfileDO createDoctorProfile(DoctorProfileDTO dto) {
        UserDO user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id " + dto.getUserId()));
        DoctorProfileDO doctor = DoctorProfileDO.builder()
                .user(user)
                .specialization(dto.getSpecialization())
                .academicAchievements(dto.getAcademicAchievements())
                .phoneNumber(dto.getPhoneNumber())
                .consultationPrice(dto.getConsultationPrice())
                .photoUrl(dto.getPhotoUrl())
                .id(dto.getId())
                .build();
        return doctorRepository.save(doctor);
    }

    @Override
    public DoctorProfileDO findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with id: " + id));
    }

    @Override
    public DoctorProfileDO getDoctorByUserId(Long id) {
        return doctorRepository.findByUser_Id(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id " + id));
    }

    @Override
    public List<DoctorProfileDTO> getAllDoctors() {
        return doctorRepository.findAll(Sort.by("id"))
                .stream()
                .map(doctor -> DoctorProfileDTO.builder()
                        .userId(doctor.getUser().getId())
                        .firstName(doctor.getUser().getFirstName())
                        .lastName(doctor.getUser().getLastName())
                        .email(doctor.getUser().getEmail())
                        .specialization(doctor.getSpecialization())
                        .academicAchievements(doctor.getAcademicAchievements())
                        .phoneNumber(doctor.getPhoneNumber())
                        .consultationPrice(doctor.getConsultationPrice())
                        .photoUrl(doctor.getPhotoUrl())
                        .id(doctor.getId())
                        .build())
                .toList();
    }

    @Override
    public DoctorProfileDO updateDoctor(Long id, UserDO userUpdates, DoctorProfileDO profileUpdates, String password) {
        DoctorProfileDO existingProfile = doctorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
        UserDO existingUser = existingProfile.getUser();
        existingUser.setFirstName(userUpdates.getFirstName());
        existingUser.setLastName(userUpdates.getLastName());
        existingUser.setEmail(userUpdates.getEmail());
        existingUser.setUsername(userUpdates.getUsername());
        if (password != null && !password.isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(password));
        }
        existingProfile.setSpecialization(profileUpdates.getSpecialization());
        existingProfile.setAcademicAchievements(profileUpdates.getAcademicAchievements());
        existingProfile.setPhoneNumber(profileUpdates.getPhoneNumber());
        existingProfile.setConsultationPrice(profileUpdates.getConsultationPrice());
        existingProfile.setPhotoUrl(profileUpdates.getPhotoUrl());
        existingProfile.setId(profileUpdates.getId());
        userRepository.save(existingUser);
        return doctorProfileRepository.save(existingProfile);
    }

    @Override
    public DoctorProfileDTO mapToDTO(DoctorProfileDO doctor) {
        DoctorProfileDTO dto = new DoctorProfileDTO();
            dto.setUserId(doctor.getUser().getId());
            dto.setFirstName(doctor.getUser().getFirstName());
            dto.setLastName(doctor.getUser().getLastName());
            dto.setEmail(doctor.getUser().getEmail());
            dto.setSpecialization(doctor.getSpecialization());
            dto.setAcademicAchievements(doctor.getAcademicAchievements());
            dto.setPhoneNumber(doctor.getPhoneNumber());
            dto.setConsultationPrice(doctor.getConsultationPrice());
            dto.setPhotoUrl(doctor.getPhotoUrl());
            dto.setId(doctor.getId());
            return dto;
        }

    @Override
    public DoctorProfileDTO getDoctorForBooking(Long id) {
        DoctorProfileDO doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
        DoctorProfileDTO dto = mapToDTO(doctor);
        if (doctorScheduleService != null) {
            dto.setAvailability(doctorScheduleService.getScheduleByDoctor(doctor.getId()));
        }
        return dto;
    }

    @Override
    public List<Long> getAllDoctorIds() {
        return doctorRepository.findAll()
                .stream()
                .map(doctor-> doctor.getId())
                .toList();
    }
}