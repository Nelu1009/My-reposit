package medic_appointment_app.user;

import com.clinic.medic_appointment_app.model.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private Role role;
}
