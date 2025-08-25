package medic_appointment_app.user;

import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import com.clinic.medic_appointment_app.model.Role;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDO createUser(UserDO user) {
        return userRepository.save(user);
    }

    @Override
    public UserDO save(UserDO user) {
        return userRepository.save(user);
    }

    @Override
    public List<UserDO> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public UserDO getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " +id));
    }

    @Override
    public List<UserDO> getAllDoctors() {
        return userRepository.findByRole(Role.DOCTOR);
    }

    @Override
    public Optional<UserDO> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public UserDO getByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public UserDO deleteUserById(Long id) {
        UserDO user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        doctorProfileRepository.findByUser_Id(id).ifPresent(doctorProfileRepository::delete);
        userRepository.delete(user);
        return user;
    }
}
