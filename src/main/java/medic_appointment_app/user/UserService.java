package medic_appointment_app.user;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserDO createUser(UserDO user);
    UserDO save(UserDO user);
    List<UserDO> getAllUsers();
    UserDO getUserById(Long id);
    List<UserDO> getAllDoctors();
    Optional<UserDO> findByEmail(String email);
    UserDO deleteUserById(Long id);
    UserDO getByUsername(String username);
}
