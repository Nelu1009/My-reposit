package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.user.UserDO;

import java.util.List;

public interface DoctorProfileService {
    DoctorProfileDO createDoctorProfile(DoctorProfileDTO dto);
    DoctorProfileDO findById(Long id);
    DoctorProfileDO getDoctorByUserId(Long id);
    List<DoctorProfileDTO> getAllDoctors();
    DoctorProfileDO updateDoctor(Long id, UserDO userUpdates, DoctorProfileDO profileUpdates, String password);
    DoctorProfileDTO mapToDTO(DoctorProfileDO doctor);
    DoctorProfileDTO getDoctorForBooking(Long id);
    List<Long> getAllDoctorIds();
}
