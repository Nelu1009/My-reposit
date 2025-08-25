package medic_appointment_app.user;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDTO;
import com.clinic.medic_appointment_app.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserDO, Long> {
    List<UserDO> findByRole(Role role);
    Optional<UserDO> findByEmail(String email);
    UserDO deleteUserDOById(Long id);
    List<DoctorProfileDTO> getByRole(Role role);
    UserDO findByUsername(String username);
}