package medic_appointment_app.doctor;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfileDO, Long> {
    List<DoctorProfileDO> findAll(Sort sort);
    Optional<DoctorProfileDO> findById(Long id);
    Optional<DoctorProfileDO> findByUser_Id(Long userId);
    @Query("SELECT d FROM DoctorProfileDO d WHERE d.user.id = :userId")
    Optional<DoctorProfileDO> findDoctorByUserId(@Param("userId") Long userId);
    @Query("SELECT d FROM DoctorProfileDO d JOIN FETCH d.user WHERE d.id = :id")
    Optional<DoctorProfileDO> findByIdWithUser(@Param("id") Long id);
    boolean existsByUser_Id(Long userId);
}
