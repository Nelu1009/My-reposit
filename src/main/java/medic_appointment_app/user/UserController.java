package medic_appointment_app.user;

import com.clinic.medic_appointment_app.model.Role;
import com.clinic.medic_appointment_app.model.RoleRequest;
import com.clinic.medic_appointment_app.model.RoleRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final RoleRequestRepository roleRequestRepository;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserDO create(@RequestBody UserDO user) {
        return userService.createUser(user);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDO> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDO getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/doctors")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public List<UserDO> getDoctors() {
        return userService.getAllDoctors();
    }

    //tot ce e legat de role request nu mai folosesc in proiect, dar le am folosit
    //inainte si am zis sa le las in caz de voi avea nevoie pe viitor
    @PostMapping("/request-role")
    @PreAuthorize("hasAnyRole('PATIENT')")
    public String requestRole(@RequestBody Role role, Principal principal) {
        var user = userService.findByEmail(principal.getName())
                .orElseThrow(()-> new RuntimeException("User not found"));
        RoleRequest request = RoleRequest.builder()
                .user(user)
                .requestedRole(role)
                .status("Pending")
                .build();
        roleRequestRepository.save(request);
        return "Role request submitted for " +role;
    }

    @GetMapping("/role-requests")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleRequest> getAllRoleRequests() {
        return roleRequestRepository.findAll();
    }

    @PutMapping("role-requests/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public String approveRoleRequest(@PathVariable Long id) {
        RoleRequest request = roleRequestRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Request not found"));
        request.setStatus("APPROVED");
        roleRequestRepository.save(request);
        var user = request.getUser();
        user.setRole(request.getRequestedRole());
        userService.save(user);
        return "Role updated to " + request.getRequestedRole();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDO deleteUserById(Long id) {
        return userRepository.deleteUserDOById(id);
    }
}