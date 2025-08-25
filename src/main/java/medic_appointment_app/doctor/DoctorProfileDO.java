package medic_appointment_app.doctor;

import com.clinic.medic_appointment_app.user.UserDO;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doctor_profiles", uniqueConstraints = {
                        @UniqueConstraint(columnNames = {"phone_number"})
                })

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorProfileDO {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true, referencedColumnName = "id")
    private UserDO user;

    @Column(nullable = false)
    private String specialization;

    @Column(length = 1000)
    private String academicAchievements;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private Integer consultationPrice;

    @Column(nullable = false)
    private String photoUrl;
}
