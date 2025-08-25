package medic_appointment_app.schedule;

import com.clinic.medic_appointment_app.doctor.DoctorProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DoctorScheduleJob {

    private final DoctorScheduleService scheduleService;
    private final DoctorProfileService doctorService;

    @Scheduled(cron = "00 05 00 * * *")//in fiecare zi la ora 00:05 genereaza daca nu este generat deja
    public void generateSchedules() {
        List<Long> doctorIds = doctorService.getAllDoctorIds();
        scheduleService.generateNext5DaysSlotsForAllDoctors(doctorIds);
    }
}
