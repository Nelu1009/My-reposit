package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.schedule.DoctorScheduleDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorProfileDTO {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String specialization;
    private String academicAchievements;
    private String phoneNumber;
    private Integer consultationPrice;
    private String photoUrl;
    private Long id;
    private List<DoctorScheduleDO> availability;
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
