package medic_appointment_app.appointment;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.schedule.DoctorScheduleDO;
import com.clinic.medic_appointment_app.user.UserDO;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments", uniqueConstraints =
        @UniqueConstraint(columnNames = {"doctor_id", "user_id", "appointment_date_time"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserDO user;

    @ManyToOne
    @JoinColumn(name = "schedule_id", nullable = false)
    private DoctorScheduleDO schedule;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfileDO doctor;

    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;

    @Column(length = 1000)
    private String reason;

    @Column(length = 2000)
    private String doctorComment;

    @Column(length = 2000)
    private String prescription;
}
