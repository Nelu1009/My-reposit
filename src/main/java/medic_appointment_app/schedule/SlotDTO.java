package medic_appointment_app.schedule;

import java.time.LocalTime;

public record SlotDTO(LocalTime time, boolean taken) {}
