package medic_appointment_app.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface DoctorScheduleService {
    List<DoctorScheduleDO> generateNext5DaysSlotsForAllDoctors(List<Long> doctorIds);
    Optional<DoctorScheduleDO> getSlotById(Long id);
    List<DoctorScheduleDO> getAvailableSlots(Long doctorId, LocalDate date);
    List<LocalTime> getTakenTimes(Long doctorId, LocalDate date);
    List<DoctorScheduleDO> getScheduleByDoctor(Long doctorId);
    Optional<DoctorScheduleDO> getScheduleByDoctorAndStartTime(Long doctorId, LocalTime startTime);
    DoctorScheduleDO saveSchedule(DoctorScheduleDO schedule);
}