package medic_appointment_app.security;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}
