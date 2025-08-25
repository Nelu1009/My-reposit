package medic_appointment_app.appointment;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {

    private Long userId;
    private String reason;
    private Long scheduleId;
}
