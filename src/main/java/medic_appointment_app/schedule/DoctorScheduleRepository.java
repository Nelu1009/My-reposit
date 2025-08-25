package medic_appointment_app.schedule;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorScheduleDO, Long> {
    List<DoctorScheduleDO> findByDoctor_IdAndDate(Long doctorId, LocalDate date);
    List<DoctorScheduleDO> findByDoctor_IdAndDateAfter(Long doctorId, LocalDate date);
    List<DoctorScheduleDO> findByDoctor_IdAndDateAndBookedFalse(Long doctorId, LocalDate date);
    Optional<DoctorScheduleDO> findByDoctor_IdAndStartTime(Long doctorId, LocalTime startTime);
    void deleteByDateBefore(LocalDate date);
    void deleteAllByDoctor(DoctorProfileDO doctor);
}
