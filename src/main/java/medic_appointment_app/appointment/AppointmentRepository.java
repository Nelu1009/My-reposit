package medic_appointment_app.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<AppointmentDO, Long> {
    @Query("SELECT a FROM AppointmentDO a WHERE a.doctor.id = :doctor_id")
    List<AppointmentDO> findByDoctorId(@Param("doctor_id") Long doctorId);
    List<AppointmentDO> findByUserId(Long userId);
}
